package com.huqing.icu;

import com.fasterxml.jackson.databind.JsonNode;
import com.huqing.icu.model.vo.UserLoginVo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 用户登录/资料 + 鉴权拦截器 集成测试（真实 MySQL/Redis，Mock 微信 code2Session）。
 */
class AuthUserIntegrationTest extends AbstractApiIntegrationTest {

    /* ==================== 登录 ==================== */

    @Test
    @DisplayName("新用户首次登录：自动注册、返回 isNewUser=true 字段名与小程序读取一致、token 写入 Redis 且可用")
    void login_newUser_autoRegister_andContract() throws Exception {
        String openid = "test_qa_open_new_1";
        when(weChatApiClient.code2Session("test_qa_code_new")).thenReturn(session(openid, null));

        MvcResult result = postJson("/api/user/login", null, map("code", "test_qa_code_new"));
        JsonNode root = readBody(result);
        assertEquals(200, root.path("code").asInt(), "登录应成功，响应=" + root);
        assertTrue(root.has("data"), "R<T> 响应应包含 data");

        JsonNode data = root.path("data");
        String token = data.path("token").asText();
        createdTokens.add(token);
        assertTrue(token.matches("[0-9a-f]{32}"), "token 应为 32 位 uuid，实际=" + token);
        assertTrue(data.has("isNewUser"),
                "响应 data 必须包含 isNewUser 字段（小程序 auth.js 读取 data.isNewUser），实际字段=" + data.fieldNames());
        assertTrue(data.path("isNewUser").asBoolean(), "首次登录 isNewUser 应为 true");
        assertFalse(data.has("sessionKey"), "session_key 不应下发客户端");
        assertFalse(data.has("openid"), "openid 不应下发客户端");
        long userId = data.path("userId").asLong();
        assertTrue(userId > 0);
        assertEquals("微信用户", data.path("nickname").asText());
        assertEquals("", data.path("avatarUrl").asText());

        // 数据库自动注册结果
        var row = jdbcTemplate.queryForMap("SELECT * FROM `user` WHERE openid = ?", openid);
        assertEquals("微信用户", row.get("nickname"));
        assertEquals("", row.get("avatar_url"));
        assertEquals(1, asIntValue(row.get("status")));
        assertEquals(0, asIntValue(row.get("is_deleted")));
        assertEquals("", row.get("unionid"));

        // token 真实写入 Redis，TTL 约 7 天
        String key = "app:user:token:" + token;
        Object redisVal = redisTemplate.opsForValue().get(key);
        assertNotNull(redisVal, "token 未写入 Redis，key=" + key);
        assertEquals(String.valueOf(userId), String.valueOf(redisVal).replace("\"", ""),
                "Redis token 值应为 userId，实际=" + redisVal);
        long ttl = readTtlSeconds(token);
        assertTrue(ttl > 6L * 24 * 3600 && ttl <= 7L * 24 * 3600, "token TTL 应约 7 天，实际=" + ttl);

        // 用该 token 调用需要登录的接口
        JsonNode info = assertOk(getJson("/api/user/info", token));
        assertEquals(userId, info.path("userId").asLong());
        assertEquals("微信用户", info.path("nickname").asText());
        assertEquals("", info.path("avatarUrl").asText());
        assertFalse(info.has("openid"), "/api/user/info 不应返回 openid");
    }

    @Test
    @DisplayName("已存在用户再次登录：不重复注册、isNewUser=false、新旧 token 均有效")
    void login_existingUser_noDuplicate_andIsNewUserFalse() throws Exception {
        String openid = "test_qa_open_exist_1";
        LoginInfo first = loginAs(openid, null);
        assertTrue(first.data().path("isNewUser").asBoolean());

        LoginInfo second = loginAs(openid, null);
        assertFalse(second.data().path("isNewUser").asBoolean(), "已存在用户再次登录 isNewUser 应为 false");
        assertEquals(first.userId(), second.userId(), "同一 openid 应返回同一 userId");
        assertNotEquals(first.token(), second.token(), "每次登录应生成新 token");
        assertEquals(1, userCountByOpenid(openid), "不应重复注册");

        assertOk(getJson("/api/user/info", first.token()));
        assertOk(getJson("/api/user/info", second.token()));
    }

    @Test
    @DisplayName("已存在用户 unionid 为空时，登录返回 unionid 应补全")
    void login_backfillUnionid() throws Exception {
        String openid = "test_qa_open_union_1";
        loginAs(openid, null);
        assertEquals("", jdbcTemplate.queryForObject("SELECT unionid FROM `user` WHERE openid = ?", String.class, openid));

        LoginInfo second = loginAs(openid, "test_qa_union_x");
        assertFalse(second.data().path("isNewUser").asBoolean());
        assertEquals("test_qa_union_x",
                jdbcTemplate.queryForObject("SELECT unionid FROM `user` WHERE openid = ?", String.class, openid));

        // 已有 unionid 时不覆盖
        loginAs(openid, "test_qa_union_other");
        assertEquals("test_qa_union_x",
                jdbcTemplate.queryForObject("SELECT unionid FROM `user` WHERE openid = ?", String.class, openid),
                "已保存 unionid 不应被后续登录覆盖");
    }

    @Test
    @DisplayName("账号被禁用（status=0）时登录被拒绝：5170004 账号已被禁用")
    void login_disabledUser_rejected() throws Exception {
        String openid = "test_qa_open_disabled_1";
        loginAs(openid, null);
        jdbcTemplate.update("UPDATE `user` SET status = 0 WHERE openid = ?", openid);

        MvcResult result = postJson("/api/user/login", null, map("code", "test_qa_code"));
        assertBizError(result, 5170004, "账号已被禁用");
    }

    @Test
    @DisplayName("登录参数校验：空/空白/缺失/超长 code、非 JSON、错误媒体类型、GET 方法")
    void login_parameterValidation() throws Exception {
        assertBizError(postJson("/api/user/login", null, map("code", "")), 5000003, "微信登录凭证不能为空");
        assertBizError(postJson("/api/user/login", null, map("code", "   ")), 5000003, "微信登录凭证不能为空");
        assertBizError(postJson("/api/user/login", null, map("other", "x")), 5000003, "微信登录凭证不能为空");
        String tooLong = "a".repeat(129);
        assertBizError(postJson("/api/user/login", null, map("code", tooLong)), 5000003, "微信登录凭证长度不能超过128");

        // 非 JSON 媒体类型：GlobalExceptionHandler(HttpMediaTypeNotSupportedException) 返回统一 state 格式
        MvcResult textPlain = mockMvc.perform(MockMvcRequestBuilders.post("/api/user/login")
                .contentType(MediaType.TEXT_PLAIN).content("hello")).andReturn();
        assertBizError(textPlain, 5000003, "请求方法不正确");

        // 非法 JSON 体：统一 HTTP 200 + application/json + state 5170002（D-08）
        MvcResult badJson = mockMvc.perform(MockMvcRequestBuilders.post("/api/user/login")
                .contentType(MediaType.APPLICATION_JSON).content("{bad")).andReturn();
        assertBizError(badJson, 5170002, "请求参数格式不正确");

        // 空请求体（Content-Type 为 JSON 但无 body）：同样统一 state 5170002
        MvcResult emptyBody = mockMvc.perform(MockMvcRequestBuilders.post("/api/user/login")
                .contentType(MediaType.APPLICATION_JSON)).andReturn();
        assertBizError(emptyBody, 5170002, null);

        // GET 方法调 POST 接口：统一 HTTP 200 + state 5170002 请求方法不正确（不再返回 405 默认 JSON）
        MvcResult getResult = getJson("/api/user/login", null);
        assertBizError(getResult, 5170002, "请求方法不正确");

        // 校验失败场景不应调用微信接口
        verify(weChatApiClient, never()).code2Session(anyString());
    }

    @Test
    @DisplayName("同一 openid 并发首次登录：不出现唯一索引冲突报错，用户只注册一次，返回同一 userId")
    void login_concurrentFirstLogin() throws Exception {
        String openid = "test_qa_open_concurrent_1";
        when(weChatApiClient.code2Session(anyString())).thenReturn(session(openid, null));

        int threads = 4;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch go = new CountDownLatch(1);
        List<Future<UserLoginVo>> futures = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            futures.add(pool.submit(() -> {
                ready.countDown();
                go.await(5, TimeUnit.SECONDS);
                return serviceLogin("test_qa_code_concurrent");
            }));
        }
        assertTrue(ready.await(5, TimeUnit.SECONDS));
        go.countDown();

        Set<Long> userIds = new HashSet<>();
        int newUserCount = 0;
        for (Future<UserLoginVo> f : futures) {
            UserLoginVo vo = f.get(15, TimeUnit.SECONDS);
            assertNotNull(vo, "并发登录不应返回 null");
            userIds.add(vo.getUserId());
            if (Boolean.TRUE.equals(vo.getIsNewUser())) {
                newUserCount++;
            }
        }
        pool.shutdownNow();

        assertEquals(1, userIds.size(), "并发登录同一 openid 应只对应 1 个 userId，实际=" + userIds);
        assertTrue(newUserCount <= 1, "isNewUser=true 最多出现 1 次，实际=" + newUserCount);
        assertEquals(1, userCountByOpenid(openid), "数据库只应有 1 条用户记录");
    }

    /* ==================== 鉴权拦截器 ==================== */

    @Test
    @DisplayName("鉴权拦截：缺 token、伪造 token 返回 5020002；token 头与 Authorization: Bearer 两种方式均可通过")
    void auth_tokenResolution() throws Exception {
        LoginInfo user = loginAs("test_qa_open_auth_1", null);

        assertBizError(getJson("/api/user/info", null), 5020002, "请先登录");
        assertBizError(getJson("/api/user/info", "fake_token_1234567890abcdef"), 5020002, "登录已失效");
        assertBizError(getJson("/api/user_car_info/query_default", null), 5020002, null);
        assertBizError(postJson("/api/car_expense_record/query_summary", null, map()), 5020002, null);

        // token 请求头（前后带空格也能被 trim 解析）
        MvcResult trimmed = mockMvc.perform(MockMvcRequestBuilders.get("/api/user/info")
                .header("token", "  " + user.token() + "  ")).andReturn();
        assertOk(trimmed);

        // Authorization: Bearer xxx
        MvcResult bearer = mockMvc.perform(MockMvcRequestBuilders.get("/api/user/info")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + user.token())).andReturn();
        assertOk(bearer);

        // 小写 bearer 不被识别（实现区分大小写，记录为行为约定）
        MvcResult lowerBearer = mockMvc.perform(MockMvcRequestBuilders.get("/api/user/info")
                .header(HttpHeaders.AUTHORIZATION, "bearer " + user.token())).andReturn();
        assertBizError(lowerBearer, 5020002, null);

        // 无效 token 但格式为 Bearer
        MvcResult badBearer = mockMvc.perform(MockMvcRequestBuilders.get("/api/user/info")
                .header(HttpHeaders.AUTHORIZATION, "Bearer no_such_token")).andReturn();
        assertBizError(badBearer, 5020002, "登录已失效");
    }

    @Test
    @DisplayName("鉴权拦截：无 Origin 的 OPTIONS 直接放行 200；带 Origin 的预检返回 200 + CORS 响应头（D-09 已修复）")
    void optionsPreflightBehavior() throws Exception {
        MvcResult noOrigin = mockMvc.perform(MockMvcRequestBuilders.options("/api/user/info")).andReturn();
        assertEquals(200, noOrigin.getResponse().getStatus(),
                "无 Origin 的 OPTIONS 应由 Spring MVC 默认处理并放行返回 200");

        MvcResult withOrigin = mockMvc.perform(MockMvcRequestBuilders.options("/api/user/info")
                .header("Origin", "http://example.com")
                .header("Access-Control-Request-Method", "GET")
                .header("Access-Control-Request-Headers", "token, content-type")).andReturn();
        assertEquals(200, withOrigin.getResponse().getStatus(),
                "带 Origin 的预检应被 CORS 配置放行（CommonBeanConfig 已导入 CorsConfig）");
        assertEquals("http://example.com", withOrigin.getResponse().getHeader("Access-Control-Allow-Origin"),
                "应回显允许的 Origin");
        assertEquals("true", withOrigin.getResponse().getHeader("Access-Control-Allow-Credentials"),
                "allowCredentials=true 应返回对应响应头");
        String allowMethods = withOrigin.getResponse().getHeader("Access-Control-Allow-Methods");
        assertNotNull(allowMethods, "应返回 Access-Control-Allow-Methods");
        assertTrue(allowMethods.contains("GET") && allowMethods.contains("POST"),
                "允许的方法应包含 GET/POST，实际=" + allowMethods);
        assertNotNull(withOrigin.getResponse().getHeader("Access-Control-Allow-Headers"),
                "应返回 Access-Control-Allow-Headers");
    }

    @Test
    @DisplayName("鉴权拦截：登录接口与 /api/biz_dict_item/** 放行；字典不存在返回 5110005（非 5020002），临时插入字典可返回列表")
    void auth_exemptPaths() throws Exception {
        // 登录接口放行（参数校验错误而非 5020002）
        assertBizError(postJson("/api/user/login", null, map("code", "")), 5000003, "微信登录凭证不能为空");

        // 字典接口不经过登录校验：库中无该字典 → 5110005 字典不存在（若被登录拦截会是 5020002）
        assertBizError(getJson("/api/biz_dict_item/query_by_dict_code?dictCode=test_qa_dict_missing", null),
                5110005, "字典不存在");
        assertBizError(getJson("/api/biz_dict_item/query_by_dict_code", null), 5110005, "字典不存在");

        // 临时插入 test_qa_ 字典与字典项（不登录、无 token），验证字典接口真实可用且按 sort 升序返回
        String dictCode = "test_qa_dict_exempt";
        jdbcTemplate.update("INSERT INTO biz_dict(dict_code, dict_name, sort, status, is_deleted) VALUES(?,?,?,?,0)",
                dictCode, "test_qa_测试字典", 1, 1);
        jdbcTemplate.update("INSERT INTO biz_dict_item(dict_code, item_code, item_name, sort, status, is_deleted) VALUES(?,?,?,?,?,0)",
                dictCode, "item_a", "甲项", 2, 1);
        jdbcTemplate.update("INSERT INTO biz_dict_item(dict_code, item_code, item_name, sort, status, is_deleted) VALUES(?,?,?,?,?,0)",
                dictCode, "item_b", "乙项", 1, 1);

        JsonNode list = assertOk(getJson("/api/biz_dict_item/query_by_dict_code?dictCode=" + dictCode, null));
        assertTrue(list.isArray(), "字典项应返回数组");
        assertEquals(2, list.size());
        assertEquals("item_b", list.get(0).path("itemCode").asText(), "应按 sort 升序，sort=1 的 item_b 在前");
        assertEquals(dictCode, list.get(0).path("dictCode").asText(), "dictCode 应为字符串编码");
        assertEquals("乙项", list.get(0).path("itemName").asText());
        assertEquals("item_a", list.get(1).path("itemCode").asText());

        // 已存在字典但无字典项：返回空数组
        String emptyDict = "test_qa_dict_empty";
        jdbcTemplate.update("INSERT INTO biz_dict(dict_code, dict_name, sort, status, is_deleted) VALUES(?,?,?,?,0)",
                emptyDict, "test_qa_空字典", 1, 1);
        JsonNode empty = assertOk(getJson("/api/biz_dict_item/query_by_dict_code?dictCode=" + emptyDict, null));
        assertTrue(empty.isArray());
        assertEquals(0, empty.size());

        // 字典接口仅支持 GET：POST 统一返回 state 5170002 请求方法不正确
        assertBizError(postJson("/api/biz_dict_item/query_by_dict_code?dictCode=" + dictCode, null, map()),
                5170002, "请求方法不正确");
    }

    @Test
    @DisplayName("鉴权拦截：请求通过后按 7 天滑动续期（TTL 被重置）")
    void auth_slidingRenew() throws Exception {
        LoginInfo user = loginAs("test_qa_open_renew_1", null);
        String key = "app:user:token:" + user.token();
        Boolean expired = redisTemplate.expire(key, 60, TimeUnit.SECONDS);
        assertEquals(Boolean.TRUE, expired);
        long before = readTtlSeconds(user.token());
        assertTrue(before <= 60 && before > 0, "缩短 TTL 后应<=60，实际=" + before);

        assertOk(getJson("/api/user/info", user.token()));

        long after = readTtlSeconds(user.token());
        assertTrue(after > 6L * 24 * 3600, "请求通过后 token 应续期到约 7 天，实际 TTL=" + after);
    }

    @Test
    @DisplayName("鉴权：token 对应 Redis 值不是数字时按未登录处理（不抛 500）")
    void auth_corruptedRedisValueTreatedAsNotLogin() throws Exception {
        String fakeToken = "a".repeat(32);
        redisTemplate.opsForValue().set("app:user:token:" + fakeToken, "not_a_number", 60, TimeUnit.SECONDS);
        MvcResult result = getJson("/api/user/info", fakeToken);
        assertBizError(result, 5020002, "登录已失效");
        redisTemplate.delete("app:user:token:" + fakeToken);
    }

    /* ==================== 用户资料 ==================== */

    @Test
    @DisplayName("完善资料：昵称+头像保存成功，/api/user/info 返回最新值")
    void updateProfile_nicknameAndAvatar() throws Exception {
        LoginInfo user = loginAs("test_qa_open_profile_1", null);

        MvcResult result = postJson("/api/user/update_profile", user.token(),
                map("nickname", "  测试昵称QA  ", "avatarUrl", "https://example.com/test_qa_a.png"));
        assertEquals(1, assertOk(result).asInt(), "save 类接口 data 固定返回 1");

        JsonNode info = assertOk(getJson("/api/user/info", user.token()));
        assertEquals("测试昵称QA", info.path("nickname").asText(), "昵称应去除前后空格");
        assertEquals("https://example.com/test_qa_a.png", info.path("avatarUrl").asText());

        var row = jdbcTemplate.queryForMap("SELECT nickname, avatar_url FROM `user` WHERE openid = ?", "test_qa_open_profile_1");
        assertEquals("测试昵称QA", row.get("nickname"));
        assertEquals("https://example.com/test_qa_a.png", row.get("avatar_url"));
    }

    @Test
    @DisplayName("完善资料：仅传头像不传昵称时后端允许保存（对比小程序 profile 页强制校验昵称）")
    void updateProfile_avatarOnly_allowedByBackend() throws Exception {
        LoginInfo user = loginAs("test_qa_open_profile_2", null);

        JsonNode data = assertOk(postJson("/api/user/update_profile", user.token(),
                map("avatarUrl", "https://example.com/test_qa_only_avatar.png")));
        assertEquals(1, data.asInt());

        JsonNode info = assertOk(getJson("/api/user/info", user.token()));
        assertEquals("https://example.com/test_qa_only_avatar.png", info.path("avatarUrl").asText());
        assertEquals("微信用户", info.path("nickname").asText(), "未传昵称应保留原昵称");
    }

    @Test
    @DisplayName("完善资料：昵称头像同时为空报 5170002；超长报 5000003；未登录报 5020002")
    void updateProfile_validationAndAuth() throws Exception {
        LoginInfo user = loginAs("test_qa_open_profile_3", null);

        assertBizError(postJson("/api/user/update_profile", user.token(), map("nickname", "  ", "avatarUrl", "")),
                5170002, "昵称和头像不能同时为空");
        assertBizError(postJson("/api/user/update_profile", user.token(), map()), 5170002, "昵称和头像不能同时为空");
        assertBizError(postJson("/api/user/update_profile", user.token(), map("nickname", "a".repeat(65))),
                5000003, "昵称长度不能超过64");
        assertBizError(postJson("/api/user/update_profile", user.token(), map("avatarUrl", "a".repeat(513))),
                5000003, "头像地址长度不能超过512");
        assertBizError(postJson("/api/user/update_profile", null, map("nickname", "x")), 5020002, "请先登录");

        // 边界值 64 / 512 通过
        assertOk(postJson("/api/user/update_profile", user.token(),
                map("nickname", "n".repeat(64), "avatarUrl", "a".repeat(512))));
    }
}
