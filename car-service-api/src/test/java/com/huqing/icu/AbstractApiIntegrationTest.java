package com.huqing.icu;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.huqing.icu.client.WeChatApiClient;
import com.huqing.icu.model.dto.WeChatSessionDto;
import com.huqing.icu.model.req.WeChatLoginReq;
import com.huqing.icu.model.vo.UserLoginVo;
import com.huqing.icu.service.IUserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.TestInstance;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * 后端接口集成测试基类：真实 Spring Boot + 真实 MySQL/Redis + MockMvc；仅用 @MockBean 替换微信 jscode2session 客户端。
 * 所有测试数据统一使用 test_qa_ 前缀，每个用例结束后清理，绝不触碰基线数据（id=1 用户与旧车辆）。
 */
@SpringBootTest(classes = CarServiceApiApplication.class)
@AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
abstract class AbstractApiIntegrationTest {

    /**
     * 测试 openid 统一前缀，清理时按此前缀删除测试用户及其车辆/消费记录
     */
    protected static final String TEST_OPENID_PREFIX = "test_qa_";

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected JdbcTemplate jdbcTemplate;

    @Autowired
    protected RedisTemplate<String, Object> redisTemplate;

    @Autowired
    protected IUserService userService;

    @MockBean
    protected WeChatApiClient weChatApiClient;

    /**
     * 记录本用例内创建的所有 token，便于清理 Redis
     */
    protected final Set<String> createdTokens = ConcurrentHashMap.newKeySet();

    /* ---------------- 清理 ---------------- */

    @AfterEach
    void cleanTestData() {
        Mockito.reset(weChatApiClient);
        List<Long> userIds = jdbcTemplate.queryForList(
                "SELECT id FROM `user` WHERE openid LIKE ?", Long.class, TEST_OPENID_PREFIX + "%");
        if (!userIds.isEmpty()) {
            String in = userIds.stream().map(String::valueOf).collect(Collectors.joining(","));
            jdbcTemplate.update("DELETE FROM car_expense_record WHERE user_id IN (" + in + ")");
            jdbcTemplate.update("DELETE FROM user_car_info WHERE user_id IN (" + in + ")");
            jdbcTemplate.update("DELETE FROM `user` WHERE id IN (" + in + ")");
        }
        for (String token : createdTokens) {
            redisTemplate.delete("app:user:token:" + token);
        }
        createdTokens.clear();
        // 清理用例临时插入的字典数据（dict_code 统一 test_qa_ 前缀）
        jdbcTemplate.update("DELETE FROM biz_dict_item WHERE dict_code LIKE ?", TEST_OPENID_PREFIX + "%");
        jdbcTemplate.update("DELETE FROM biz_dict WHERE dict_code LIKE ?", TEST_OPENID_PREFIX + "%");
        // 兜底：清理还指向本次测试用户的残留 token
        if (!userIds.isEmpty()) {
            Set<String> keys = redisTemplate.keys("app:user:token:*");
            if (keys != null) {
                for (String key : keys) {
                    Object value = redisTemplate.opsForValue().get(key);
                    if (value == null) {
                        continue;
                    }
                    try {
                        long uid = Long.parseLong(String.valueOf(value).replace("\"", "").trim());
                        if (userIds.contains(uid)) {
                            redisTemplate.delete(key);
                        }
                    } catch (NumberFormatException ignored) {
                        // 非数字 value 不属于本工程 token
                    }
                }
            }
        }
    }

    /* ---------------- 请求与断言辅助 ---------------- */

    protected static Map<String, Object> map(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i + 1 < kv.length; i += 2) {
            m.put(String.valueOf(kv[i]), kv[i + 1]);
        }
        return m;
    }

    protected static Map<String, Object> putIfNotNull(Map<String, Object> target, String key, Object value) {
        if (value != null) {
            target.put(key, value);
        }
        return target;
    }

    protected MvcResult postJson(String path, String token, Object body) throws Exception {
        MockHttpServletRequestBuilder builder = MockMvcRequestBuilders.post(path).contentType(MediaType.APPLICATION_JSON);
        if (token != null) {
            builder.header("token", token);
        }
        if (body instanceof String raw) {
            builder.content(raw);
        } else {
            builder.content(objectMapper.writeValueAsBytes(body));
        }
        return mockMvc.perform(builder).andReturn();
    }

    protected MvcResult getJson(String path, String token) throws Exception {
        MockHttpServletRequestBuilder builder = MockMvcRequestBuilders.get(path);
        if (token != null) {
            builder.header("token", token);
        }
        return mockMvc.perform(builder).andReturn();
    }

    protected JsonNode readBody(MvcResult result) throws Exception {
        String content = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(content);
    }

    /**
     * 断言 R<T> 成功，返回 data 节点
     */
    protected JsonNode assertOk(MvcResult result) throws Exception {
        JsonNode root = readBody(result);
        assertEquals(200, root.path("code").asInt(),
                "期望业务成功 code=200，实际响应=" + root + "，HTTP=" + result.getResponse().getStatus());
        return root.path("data");
    }

    /**
     * 断言业务异常响应 {state:{code,msg}}，并校验统一异常契约（D-08）：
     * HTTP 200 + Content-Type application/json + 响应体不含 fastjson @type 等内部字段
     */
    protected JsonNode assertBizError(MvcResult result, int expectedCode, String msgPart) throws Exception {
        assertEquals(200, result.getResponse().getStatus(),
                "统一异常响应应返回 HTTP 200，实际 HTTP=" + result.getResponse().getStatus()
                        + "，body=" + result.getResponse().getContentAsString(StandardCharsets.UTF_8));
        String contentType = result.getResponse().getContentType();
        assertNotNull(contentType, "错误响应应带 Content-Type");
        assertTrue(contentType.contains("application/json"),
                "错误响应 Content-Type 应为 application/json，实际=" + contentType);
        String raw = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertFalse(raw.contains("@type"), "错误响应不应包含 fastjson @type 字段，实际=" + raw);
        JsonNode root = objectMapper.readTree(raw);
        JsonNode state = root.path("state");
        assertTrue(state.isObject(), "期望错误响应包含 state 对象，实际响应=" + root);
        assertEquals(expectedCode, state.path("code").asInt(), "业务错误码不符，实际响应=" + root);
        String msg = state.path("msg").asText();
        if (msgPart != null) {
            assertTrue(msg.contains(msgPart), "错误信息应包含 [" + msgPart + "]，实际=" + msg + "，完整响应=" + root);
        }
        return state;
    }

    protected static Throwable rootCause(Throwable t) {
        Throwable cur = t;
        while (cur.getCause() != null && cur.getCause() != cur) {
            cur = cur.getCause();
        }
        return cur;
    }

    /**
     * MySQL JDBC 默认把 tinyint(1) 映射为 Boolean，这里统一转 int
     */
    protected static int asIntValue(Object v) {
        if (v instanceof Boolean b) {
            return b ? 1 : 0;
        }
        if (v instanceof Number n) {
            return n.intValue();
        }
        throw new IllegalArgumentException("无法转换为 int 的值: " + v);
    }

    protected static void assertDecimalEquals(String expected, JsonNode actual) {
        assertNotNull(actual, "金额节点不应为空");
        assertTrue(!actual.isMissingNode() && !actual.isNull(), "金额字段缺失：" + actual);
        BigDecimal actualValue = actual.decimalValue();
        assertEquals(0, new BigDecimal(expected).compareTo(actualValue),
                "金额期望 " + expected + "，实际 " + actualValue);
    }

    /* ---------------- 登录辅助 ---------------- */

    protected static WeChatSessionDto session(String openid, String unionid) {
        WeChatSessionDto dto = new WeChatSessionDto();
        dto.setOpenid(openid);
        dto.setUnionid(unionid);
        dto.setSessionKey("test_qa_session_key");
        return dto;
    }

    protected record LoginInfo(String token, long userId, JsonNode data) {
    }

    /**
     * 通过 Mock 微信客户端完成一次 POST /api/user/login，返回 token 与 userId
     */
    protected LoginInfo loginAs(String openid, String unionid) throws Exception {
        when(weChatApiClient.code2Session(anyString())).thenReturn(session(openid, unionid));
        MvcResult result = postJson("/api/user/login", null, map("code", "test_qa_code"));
        JsonNode root = readBody(result);
        assertEquals(200, root.path("code").asInt(), "登录失败，响应=" + root);
        JsonNode data = root.path("data");
        String token = data.path("token").asText();
        assertTrue(token.matches("[0-9a-f]{32}"), "token 应为 32 位无短横线 uuid，实际=" + token);
        createdTokens.add(token);
        return new LoginInfo(token, data.path("userId").asLong(), data);
    }

    /* ---------------- 车辆/消费记录辅助 ---------------- */

    protected Map<String, Object> carBody(Long id, String name, String plate, String consumeDate, Integer isDefault) {
        Map<String, Object> body = new LinkedHashMap<>();
        putIfNotNull(body, "id", id);
        putIfNotNull(body, "name", name);
        putIfNotNull(body, "licensePlateNumber", plate);
        putIfNotNull(body, "consumeDate", consumeDate);
        putIfNotNull(body, "isDefault", isDefault);
        return body;
    }

    protected long createCarOk(LoginInfo user, String name, String plate, String consumeDate, Integer isDefault) throws Exception {
        MvcResult result = postJson("/api/user_car_info/save", user.token(),
                carBody(null, name, plate, consumeDate, isDefault));
        assertOk(result);
        Long id = jdbcTemplate.queryForObject(
                "SELECT id FROM user_car_info WHERE user_id = ? AND name = ? AND is_deleted = 0 ORDER BY id DESC LIMIT 1",
                Long.class, user.userId(), name);
        assertNotNull(id, "车辆保存成功但数据库未找到记录 name=" + name);
        return id;
    }

    protected Map<String, Object> expenseBody(Long id, Long carId, String date, Object amount, String type) {
        Map<String, Object> body = new LinkedHashMap<>();
        putIfNotNull(body, "id", id);
        putIfNotNull(body, "carId", carId);
        putIfNotNull(body, "date", date);
        putIfNotNull(body, "amount", amount);
        putIfNotNull(body, "type", type);
        return body;
    }

    protected long createExpenseOk(LoginInfo user, Map<String, Object> body) throws Exception {
        MvcResult result = postJson("/api/car_expense_record/save", user.token(), body);
        assertOk(result);
        Long id = jdbcTemplate.queryForObject(
                "SELECT id FROM car_expense_record WHERE user_id = ? AND is_deleted = 0 ORDER BY id DESC LIMIT 1",
                Long.class, user.userId());
        assertNotNull(id, "消费记录保存成功但数据库未找到记录");
        return id;
    }

    /**
     * 保存一条合法消费记录：charge 自动补合法 chargeType，fuel 自动补合法 fuelType
     * （D-04 后后端要求 type 与 chargeType/fuelType 语义一致）
     */
    protected long createExpenseOk(LoginInfo user, Long carId, String date, String amount, String type) throws Exception {
        Map<String, Object> body = expenseBody(null, carId, date, new BigDecimal(amount), type);
        if ("charge".equals(type)) {
            body.put("chargeType", "quick_charge");
        } else if ("fuel".equals(type)) {
            body.put("fuelType", "95#");
        }
        return createExpenseOk(user, body);
    }

    protected int countRows(String sql, Object... args) {
        Integer n = jdbcTemplate.queryForObject(sql, Integer.class, args);
        return n == null ? 0 : n;
    }

    protected int userCountByOpenid(String openid) {
        return countRows("SELECT COUNT(1) FROM `user` WHERE openid = ?", openid);
    }

    /**
     * 直接调用 IUserService 登录（用于并发等不走 MockMvc 的场景）
     */
    protected UserLoginVo serviceLogin(String code) {
        WeChatLoginReq req = new WeChatLoginReq();
        req.setCode(code);
        UserLoginVo vo = userService.login(req);
        if (vo != null && vo.getToken() != null) {
            createdTokens.add(vo.getToken());
        }
        return vo;
    }

    /**
     * 兜底清理：若用例中途失败，子类可通过 @AfterAll 再次修正基线计数检查
     */
    protected void assertBaselineUntouched(int userCount, int carCount) {
        // 基线：user 表 1 条(id=1)，user_car_info 表 1 条(id=1, is_deleted=1)，car_expense_record 0 条
        Integer u = jdbcTemplate.queryForObject("SELECT COUNT(1) FROM `user`", Integer.class);
        Integer c = jdbcTemplate.queryForObject("SELECT COUNT(1) FROM user_car_info", Integer.class);
        Integer e = jdbcTemplate.queryForObject("SELECT COUNT(1) FROM car_expense_record", Integer.class);
        if (u != null && u != userCount) {
            fail("基线 user 表行数被改变：期望 " + userCount + "，实际 " + u);
        }
        if (c != null && c != carCount) {
            fail("基线 user_car_info 表行数被改变：期望 " + carCount + "，实际 " + c);
        }
        if (e != null && e != 0) {
            fail("car_expense_record 表未清理干净，剩余 " + e + " 条");
        }
    }

    protected long readTtlSeconds(String token) {
        Long ttl = redisTemplate.getExpire("app:user:token:" + token, TimeUnit.SECONDS);
        return ttl == null ? -1 : ttl;
    }
}
