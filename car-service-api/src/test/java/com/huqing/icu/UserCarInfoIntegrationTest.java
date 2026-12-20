package com.huqing.icu;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 用户车辆接口 集成测试：增删改查、唯一性、默认车辆互斥、分页、跨用户越权。
 */
class UserCarInfoIntegrationTest extends AbstractApiIntegrationTest {

    private JsonNode queryList(LoginInfo user, int pageIndex) throws Exception {
        return assertOk(postJson("/api/user_car_info/query_list", user.token(), map("pageIndex", pageIndex)));
    }

    private JsonNode queryDefault(LoginInfo user) throws Exception {
        return assertOk(getJson("/api/user_car_info/query_default", user.token()));
    }

    private int isDefaultOf(long carId) {
        Integer v = jdbcTemplate.queryForObject("SELECT is_default FROM user_car_info WHERE id = ?", Integer.class, carId);
        return v == null ? -1 : v;
    }

    @Test
    @DisplayName("新增车辆：全部字段落库，query_list 与 query_default 返回字段完整")
    void save_newCar_fields() throws Exception {
        LoginInfo user = loginAs("test_qa_car_u1", null);
        long carId = createCarOk(user, "test_qa_车A", "粤A12345", "2024-05-06", 1);

        var row = jdbcTemplate.queryForMap("SELECT * FROM user_car_info WHERE id = ?", carId);
        assertEquals(user.userId(), ((Number) row.get("user_id")).longValue());
        assertEquals("test_qa_车A", row.get("name"));
        assertEquals("粤A12345", row.get("license_plate_number"));
        assertEquals("2024-05-06", row.get("consume_date"));
        assertEquals(1, asIntValue(row.get("is_default")));
        assertEquals(0, asIntValue(row.get("is_deleted")));
        assertNotNull(row.get("create_time"));
        assertNotNull(row.get("update_time"));

        JsonNode list = queryList(user, 1);
        assertEquals(1, list.path("totalSize").asInt());
        assertEquals(1, list.path("totalPage").asInt());
        JsonNode item = list.path("list").get(0);
        assertEquals(carId, item.path("id").asLong());
        assertEquals("test_qa_车A", item.path("name").asText());
        assertEquals("粤A12345", item.path("licensePlateNumber").asText());
        assertEquals("2024-05-06", item.path("consumeDate").asText());
        assertEquals(1, item.path("isDefault").asInt());
        assertEquals(user.userId(), item.path("userId").asLong());

        JsonNode def = queryDefault(user);
        assertEquals(1, def.path("totalCount").asInt());
        assertEquals(carId, def.path("defaultCar").path("id").asLong());
        assertEquals("test_qa_车A", def.path("defaultCar").path("name").asText());
    }

    @Test
    @DisplayName("默认车辆互斥：新增/修改设为默认时旧默认被取消；取消默认会形成无默认车状态")
    void save_defaultMutualExclusion() throws Exception {
        LoginInfo user = loginAs("test_qa_car_u2", null);
        long car1 = createCarOk(user, "test_qa_车1", "粤A00001", null, 1);
        long car2 = createCarOk(user, "test_qa_车2", "粤A00002", null, 1);
        assertEquals(0, isDefaultOf(car1), "新增第二辆默认车后旧默认应被取消");
        assertEquals(1, isDefaultOf(car2));

        // 修改 car1 设为默认
        assertOk(postJson("/api/user_car_info/save", user.token(), carBody(car1, "test_qa_车1", "粤A00001", null, 1)));
        assertEquals(1, isDefaultOf(car1));
        assertEquals(0, isDefaultOf(car2));

        // 修改 car1 显式 isDefault=0：无任何默认车，query_default 返回 defaultCar=null
        assertOk(postJson("/api/user_car_info/save", user.token(), carBody(car1, "test_qa_车1", "粤A00001", null, 0)));
        JsonNode def = queryDefault(user);
        assertTrue(def.path("defaultCar").isNull() || def.path("defaultCar").isMissingNode(),
                "所有车都非默认时 defaultCar 应为 null，实际=" + def);
        assertEquals(2, def.path("totalCount").asInt(), "totalCount 应仍为车辆总数 2");
    }

    @Test
    @DisplayName("车辆名称唯一性：同用户下重名被拒 5110006；修改时排除自身；首尾空格 trim 后判重")
    void save_nameUnique_excludeSelf() throws Exception {
        LoginInfo user = loginAs("test_qa_car_u3", null);
        long car1 = createCarOk(user, "test_qa_车1", null, null, null);

        assertBizError(postJson("/api/user_car_info/save", user.token(), carBody(null, "test_qa_车1", null, null, null)),
                5110006, "车辆名称已存在");
        assertBizError(postJson("/api/user_car_info/save", user.token(), carBody(null, "  test_qa_车1  ", null, null, null)),
                5110006, "车辆名称已存在");

        // 修改自身保持同名：允许
        assertOk(postJson("/api/user_car_info/save", user.token(), carBody(car1, "test_qa_车1", "粤A11111", null, 0)));

        // 改成另一辆已存在名称：拒绝
        createCarOk(user, "test_qa_车2", null, null, null);
        assertBizError(postJson("/api/user_car_info/save", user.token(), carBody(car1, "test_qa_车2", null, null, null)),
                5110006, "车辆名称已存在");

        // 不同用户可使用相同名称
        LoginInfo other = loginAs("test_qa_car_u3_other", null);
        createCarOk(other, "test_qa_车1", null, null, null);
    }

    @Test
    @DisplayName("车牌号唯一性：同用户已填车牌不可重复；空车牌可多辆；修改时排除自身")
    void save_plateUnique_andBlankAllowed() throws Exception {
        LoginInfo user = loginAs("test_qa_car_u4", null);
        long car1 = createCarOk(user, "test_qa_p1", "粤B00001", null, null);

        assertBizError(postJson("/api/user_car_info/save", user.token(), carBody(null, "test_qa_p2", "粤B00001", null, null)),
                5110006, "车牌号已存在");

        // 修改自身保留原车牌：允许
        assertOk(postJson("/api/user_car_info/save", user.token(), carBody(car1, "test_qa_p1", "粤B00001", "2020-01-01", null)));

        // 空车牌不参与唯一性校验，可多辆
        createCarOk(user, "test_qa_p3", "", null, null);
        createCarOk(user, "test_qa_p4", "", null, null);
        assertEquals(3, countRows("SELECT COUNT(1) FROM user_car_info WHERE user_id = ? AND is_deleted = 0", user.userId()));
    }

    @Test
    @DisplayName("车辆新增/修改参数校验：名称必填与长度、车牌/日期长度、isDefault 范围")
    void save_validation() throws Exception {
        LoginInfo user = loginAs("test_qa_car_u5", null);
        String token = user.token();

        assertBizError(postJson("/api/user_car_info/save", token, map("name", "")), 5000003, "车辆名称不能为空");
        assertBizError(postJson("/api/user_car_info/save", token, map("name", "   ")), 5000003, "车辆名称不能为空");
        assertBizError(postJson("/api/user_car_info/save", token, map("other", "x")), 5000003, "车辆名称不能为空");
        assertBizError(postJson("/api/user_car_info/save", token, map("name", "a".repeat(31))), 5000003, "车辆名称长度不能超过30");
        assertBizError(postJson("/api/user_car_info/save", token, carBody(null, "test_qa_ok", "p".repeat(31), null, null)),
                5000003, "车牌号长度不能超过30");
        assertBizError(postJson("/api/user_car_info/save", token, carBody(null, "test_qa_ok", null, "d".repeat(21), null)),
                5000003, "购车日期");
        assertBizError(postJson("/api/user_car_info/save", token, carBody(null, "test_qa_ok", null, null, 2)),
                5000003, "是否设为默认车辆只能为0或1");
        assertBizError(postJson("/api/user_car_info/save", token, carBody(null, "test_qa_ok", null, null, -1)),
                5000003, "是否设为默认车辆只能为0或1");

        // D-10 修复后：consumeDate 选填，但填写时必须为 YYYY-MM-DD 且真实存在
        assertBizError(postJson("/api/user_car_info/save", token,
                carBody(null, "test_qa_date_bad", null, "not-a-date", null)), 5000003, "购车日期格式不正确");
        assertBizError(postJson("/api/user_car_info/save", token,
                carBody(null, "test_qa_date_bad2", null, "2026-2-3", null)), 5000003, "购车日期格式不正确");
        assertBizError(postJson("/api/user_car_info/save", token,
                carBody(null, "test_qa_date_bad3", null, "2026/01/01", null)), 5000003, "购车日期格式不正确");
        // 格式符合但日期不存在（2 月 30 日 / 13 月 40 日）：service 层 LocalDate.parse 拒绝
        assertBizError(postJson("/api/user_car_info/save", token,
                carBody(null, "test_qa_date_bad4", null, "2026-02-30", null)), 5170002, "购车日期格式不正确");
        assertBizError(postJson("/api/user_car_info/save", token,
                carBody(null, "test_qa_date_bad5", null, "2026-13-40", null)), 5170002, "购车日期格式不正确");
        assertEquals(0, countRows("SELECT COUNT(1) FROM user_car_info WHERE user_id = ? AND name LIKE 'test_qa_date_bad%'",
                user.userId()), "非法日期车辆不应落库");

        // 空串仍允许（选填不填）；合法真实日期可保存
        long emptyDateId = createCarOk(user, "test_qa_date_empty", null, "", null);
        assertEquals("", jdbcTemplate.queryForObject(
                "SELECT consume_date FROM user_car_info WHERE id = ?", String.class, emptyDateId));
        long validDateId = createCarOk(user, "test_qa_date_ok", null, "2026-02-28", null);
        assertEquals("2026-02-28", jdbcTemplate.queryForObject(
                "SELECT consume_date FROM user_car_info WHERE id = ?", String.class, validDateId));
    }

    @Test
    @DisplayName("设置默认车辆：切换正常、重复设置幂等、不存在车辆报 5110005")
    void setDefault_idempotentAndSwitch() throws Exception {
        LoginInfo user = loginAs("test_qa_car_u6", null);
        long car1 = createCarOk(user, "test_qa_d1", null, null, 1);
        long car2 = createCarOk(user, "test_qa_d2", null, null, 0);

        assertOk(postJson("/api/user_car_info/set_default", user.token(), map("id", car2)));
        assertEquals(0, isDefaultOf(car1));
        assertEquals(1, isDefaultOf(car2));

        // 重复设置同一辆：幂等成功
        JsonNode data = assertOk(postJson("/api/user_car_info/set_default", user.token(), map("id", car2)));
        assertEquals(1, data.asInt());
        assertEquals(1, isDefaultOf(car2));
        assertEquals(0, isDefaultOf(car1));

        assertBizError(postJson("/api/user_car_info/set_default", user.token(), map("id", 99999999L)),
                5110005, "车辆不存在");
        assertBizError(postJson("/api/user_car_info/set_default", user.token(), map()), 5000003, "车辆ID不能为空");
    }

    @Test
    @DisplayName("删除车辆：逻辑删除 is_deleted=1；删除默认车后 defaultCar=null；重复删除报 5110005")
    void delete_softDelete_andDefaultNull() throws Exception {
        LoginInfo user = loginAs("test_qa_car_u7", null);
        long car1 = createCarOk(user, "test_qa_del1", null, null, 1);
        long car2 = createCarOk(user, "test_qa_del2", null, null, 0);

        assertOk(postJson("/api/user_car_info/delete", user.token(), map("id", car1)));
        assertEquals(1, countRows("SELECT is_deleted FROM user_car_info WHERE id = ?", car1), "删除应为逻辑删除 is_deleted=1");
        assertEquals(1, countRows("SELECT COUNT(1) FROM user_car_info WHERE id = ?", car1), "逻辑删除后数据行仍保留");

        JsonNode def = queryDefault(user);
        assertTrue(def.path("defaultCar").isNull() || def.path("defaultCar").isMissingNode(),
                "删除默认车且无其它默认车时 defaultCar 应为 null，实际=" + def);
        assertEquals(1, def.path("totalCount").asInt());

        JsonNode list = queryList(user, 1);
        assertEquals(1, list.path("totalSize").asInt());
        assertEquals(car2, list.path("list").get(0).path("id").asLong());

        assertBizError(postJson("/api/user_car_info/delete", user.token(), map("id", car1)), 5110005, "车辆不存在");
    }

    @Test
    @DisplayName("车辆列表分页：每页固定20条、按 id 倒序、pageIndex 为空/0/负数/越界行为与 totalPage/totalSize")
    void queryList_pagination() throws Exception {
        LoginInfo user = loginAs("test_qa_car_u8", null);
        long lastId = 0;
        for (int i = 0; i < 22; i++) {
            lastId = createCarOk(user, String.format("test_qa_页%02d", i), null, null, null);
        }

        // 第 1 页
        JsonNode page1 = queryList(user, 1);
        assertEquals(20, page1.path("list").size(), "每页固定 20 条");
        assertEquals(2, page1.path("totalPage").asInt(), "22 条应分 2 页");
        assertEquals(22, page1.path("totalSize").asInt());
        JsonNode first = page1.path("list").get(0);
        assertEquals(lastId, first.path("id").asLong(), "应按 id 倒序，首条为最新创建");
        long prev = Long.MAX_VALUE;
        for (JsonNode n : page1.path("list")) {
            assertTrue(n.path("id").asLong() < prev, "列表应按 id 倒序");
            prev = n.path("id").asLong();
        }

        // 第 2 页
        JsonNode page2 = queryList(user, 2);
        assertEquals(2, page2.path("list").size());
        assertEquals(2, page2.path("totalPage").asInt());
        assertEquals(22, page2.path("totalSize").asInt());

        // pageIndex 为空 / 0 / 负数 均按第 1 页返回
        JsonNode nullPage = assertOk(postJson("/api/user_car_info/query_list", user.token(), map()));
        assertEquals(20, nullPage.path("list").size(), "pageIndex 为空应按第 1 页");
        assertEquals(2, nullPage.path("totalPage").asInt());
        JsonNode zeroPage = queryList(user, 0);
        assertEquals(20, zeroPage.path("list").size(), "pageIndex=0 应按第 1 页");
        assertEquals(first.path("id").asLong(), zeroPage.path("list").get(0).path("id").asLong());
        JsonNode negPage = queryList(user, -5);
        assertEquals(20, negPage.path("list").size(), "pageIndex 负数应按第 1 页");
        assertEquals(first.path("id").asLong(), negPage.path("list").get(0).path("id").asLong());

        // 超出页：返回空列表但 totalPage/totalSize 仍正确
        JsonNode outPage = queryList(user, 99);
        assertEquals(0, outPage.path("list").size());
        assertEquals(2, outPage.path("totalPage").asInt());
        assertEquals(22, outPage.path("totalSize").asInt());

        // pageSize 参数被忽略（后端固定 20）
        JsonNode ignoreSize = assertOk(postJson("/api/user_car_info/query_list", user.token(),
                map("pageIndex", 1, "pageSize", 5)));
        assertEquals(20, ignoreSize.path("list").size(), "后端固定每页 20 条，应忽略 pageSize");
    }

    @Test
    @DisplayName("query_default：无车辆用户返回 defaultCar=null、totalCount=0")
    void queryDefault_noCars() throws Exception {
        LoginInfo user = loginAs("test_qa_car_u9", null);
        JsonNode def = queryDefault(user);
        assertTrue(def.path("defaultCar").isNull() || def.path("defaultCar").isMissingNode());
        assertEquals(0, def.path("totalCount").asInt());
    }

    @Test
    @DisplayName("跨用户越权：不能修改/删除/设为默认他人车辆，列表与默认车只返回自己的")
    void crossUser_isolation() throws Exception {
        LoginInfo a = loginAs("test_qa_car_ua", null);
        LoginInfo b = loginAs("test_qa_car_ub", null);
        long carA = createCarOk(a, "test_qa_A车", "粤A99999", null, 1);
        long carB = createCarOk(b, "test_qa_B车", "粤B99999", null, 1);

        // B 的列表不包含 A 的车
        JsonNode listB = queryList(b, 1);
        assertEquals(1, listB.path("totalSize").asInt());
        assertEquals(carB, listB.path("list").get(0).path("id").asLong());
        assertEquals("test_qa_B车", listB.path("list").get(0).path("name").asText());

        // B 越权操作 A 的车全部失败
        assertBizError(postJson("/api/user_car_info/save", b.token(),
                carBody(carA, "test_qa_篡改", "粤A99999", null, 0)), 5110005, "车辆不存在");
        assertBizError(postJson("/api/user_car_info/delete", b.token(), map("id", carA)), 5110005, "车辆不存在");
        assertBizError(postJson("/api/user_car_info/set_default", b.token(), map("id", carA)), 5110005, "车辆不存在");

        // A 的车未被修改
        assertEquals("test_qa_A车", jdbcTemplate.queryForObject("SELECT name FROM user_car_info WHERE id = ?", String.class, carA));
        assertEquals(1, isDefaultOf(carA));
        assertEquals(0, countRows("SELECT is_deleted FROM user_car_info WHERE id = ?", carA));
    }
}
