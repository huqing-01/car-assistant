package com.huqing.icu;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 汽车消费/账单接口 集成测试：增删改查、参数校验、统计汇总、跨用户越权、carId 归属校验等。
 */
class CarExpenseRecordIntegrationTest extends AbstractApiIntegrationTest {

    private JsonNode queryList(LoginInfo user, int pageIndex) throws Exception {
        return assertOk(postJson("/api/car_expense_record/query_list", user.token(), map("pageIndex", pageIndex)));
    }

    private JsonNode summary(LoginInfo user, String time, Long carId) throws Exception {
        Map<String, Object> body = map();
        putIfNotNull(body, "time", time);
        putIfNotNull(body, "carId", carId);
        return assertOk(postJson("/api/car_expense_record/query_summary", user.token(), body));
    }

    private JsonNode typeStat(LoginInfo user, String time, Long carId) throws Exception {
        Map<String, Object> body = map();
        putIfNotNull(body, "time", time);
        putIfNotNull(body, "carId", carId);
        return assertOk(postJson("/api/car_expense_record/query_type_stat", user.token(), body));
    }

    @Test
    @DisplayName("新增消费记录：字段完整落库，query_list 返回字段与小程序读取一致")
    void save_newRecord_fields() throws Exception {
        LoginInfo user = loginAs("test_qa_exp_u1", null);
        long carId = createCarOk(user, "test_qa_e车1", "粤A10001", null, 1);

        Map<String, Object> body = expenseBody(null, carId, "2026-12-01", new BigDecimal("123.45"), "charge");
        body.put("chargeType", "quick_charge");
        body.put("fuelType", "");
        body.put("unitPrice", new BigDecimal("1.23"));
        body.put("location", "test_qa_充电站");
        body.put("remark", "test_qa_备注");
        long id = createExpenseOk(user, body);

        JsonNode list = queryList(user, 1);
        assertEquals(1, list.path("totalSize").asInt());
        assertEquals(1, list.path("totalPage").asInt());
        JsonNode r = list.path("list").get(0);
        assertEquals(id, r.path("id").asLong());
        assertEquals(user.userId(), r.path("userId").asLong());
        assertEquals(carId, r.path("carId").asLong());
        assertEquals("2026-12-01", r.path("date").asText());
        assertDecimalEquals("123.45", r.path("amount"));
        assertEquals("charge", r.path("type").asText());
        assertEquals("quick_charge", r.path("chargeType").asText());
        assertEquals("", r.path("fuelType").asText());
        assertDecimalEquals("1.23", r.path("unitPrice"));
        assertEquals("test_qa_充电站", r.path("location").asText());
        assertEquals("test_qa_备注", r.path("remark").asText());
        assertEquals(0, r.path("isDeleted").asInt());
    }

    @Test
    @DisplayName("单价选填不传默认 0.00；加油类型记录字段正确")
    void save_unitPriceDefaultAndFuelRecord() throws Exception {
        LoginInfo user = loginAs("test_qa_exp_u2", null);
        long carId = createCarOk(user, "test_qa_e车2", null, null, 1);

        Map<String, Object> body = expenseBody(null, carId, "2026-12-15", new BigDecimal("200"), "fuel");
        body.put("fuelType", "95#");
        body.put("location", "test_qa_加油站");
        createExpenseOk(user, body);

        JsonNode list = queryList(user, 1);
        JsonNode r = list.path("list").get(0);
        assertDecimalEquals("0.00", r.path("unitPrice"));
        assertEquals("fuel", r.path("type").asText());
        assertEquals("95#", r.path("fuelType").asText());
        assertDecimalEquals("200.00", r.path("amount"));

        // 枚举未覆盖但合法的 fuelType 报错
        Map<String, Object> bad = expenseBody(null, carId, "2026-12-15", new BigDecimal("1"), "fuel");
        bad.put("fuelType", "89#");
        assertBizError(postJson("/api/car_expense_record/save", user.token(), bad), 5170002, "汽油类型不正确");
    }

    @Test
    @DisplayName("修改消费记录：只能改自己的；字段被覆盖且可选字段清空；不存在 id 报 5110005")
    void update_onlyOwn_andFields() throws Exception {
        LoginInfo user = loginAs("test_qa_exp_u3", null);
        long carId = createCarOk(user, "test_qa_e车3", null, null, 1);
        Map<String, Object> body = expenseBody(null, carId, "2026-12-01", new BigDecimal("100"), "charge");
        body.put("chargeType", "quick_charge");
        long id = createExpenseOk(user, body);

        Map<String, Object> update = expenseBody(id, carId, "2026-11-11", new BigDecimal("99.99"), "parking");
        update.put("location", "test_qa_新地点");
        assertEquals(1, assertOk(postJson("/api/car_expense_record/save", user.token(), update)).asInt());

        JsonNode r = queryList(user, 1).path("list").get(0);
        assertEquals(id, r.path("id").asLong());
        assertEquals("2026-11-11", r.path("date").asText());
        assertDecimalEquals("99.99", r.path("amount"));
        assertEquals("parking", r.path("type").asText());
        assertEquals("", r.path("chargeType").asText(), "未传 chargeType 时应被清空");
        assertEquals("test_qa_新地点", r.path("location").asText());

        Map<String, Object> notExist = expenseBody(99999999L, carId, "2026-11-11", new BigDecimal("1"), "other");
        assertBizError(postJson("/api/car_expense_record/save", user.token(), notExist), 5110005, "消费记录不存在");
    }

    @Test
    @DisplayName("删除消费记录：逻辑删除；他人记录不可删除；重复删除报 5110005")
    void delete_andOwnership() throws Exception {
        LoginInfo a = loginAs("test_qa_exp_ua", null);
        LoginInfo b = loginAs("test_qa_exp_ub", null);
        long carA = createCarOk(a, "test_qa_e车A", null, null, 1);
        long id = createExpenseOk(a, carA, "2026-12-01", "50.00", "wash");

        // B 不能删 A 的记录
        assertBizError(postJson("/api/car_expense_record/delete", b.token(), map("id", id)), 5110005, "消费记录不存在");
        assertEquals(1, countRows("SELECT COUNT(1) FROM car_expense_record WHERE id = ? AND is_deleted = 0", id));

        // A 删除成功：逻辑删除
        assertEquals(1, assertOk(postJson("/api/car_expense_record/delete", a.token(), map("id", id))).asInt());
        assertEquals(1, countRows("SELECT is_deleted FROM car_expense_record WHERE id = ?", id), "应为逻辑删除 is_deleted=1");
        assertEquals(0, queryList(a, 1).path("totalSize").asInt());
        assertBizError(postJson("/api/car_expense_record/delete", a.token(), map("id", id)), 5110005, "消费记录不存在");
        assertBizError(postJson("/api/car_expense_record/delete", a.token(), map()), 5000003, "消费记录ID不能为空");
    }

    @Test
    @DisplayName("消费记录金额校验：缺失/0/负数/超精度与位数/负单价/单价位数（D-10 修复后统一 5000003 友好提示）")
    void validation_amount() throws Exception {
        LoginInfo user = loginAs("test_qa_exp_u4", null);
        long carId = createCarOk(user, "test_qa_e车4", null, null, 1);
        String token = user.token();

        assertBizError(postJson("/api/car_expense_record/save", token,
                expenseBody(null, carId, "2026-12-01", null, "other")), 5000003, "消费金额不能为空");
        // amount=0 不再允许：@DecimalMin("0.01")
        assertBizError(postJson("/api/car_expense_record/save", token,
                expenseBody(null, carId, "2026-12-01", "0", "other")), 5000003, "消费金额必须大于0");
        assertBizError(postJson("/api/car_expense_record/save", token,
                expenseBody(null, carId, "2026-12-01", new BigDecimal("-0.01"), "other")), 5000003, "消费金额必须大于0");
        // 超 2 位小数 / 超 8 位整数：不再落到数据库异常，统一 5000003
        assertBizError(postJson("/api/car_expense_record/save", token,
                expenseBody(null, carId, "2026-12-01", new BigDecimal("1.234"), "other")),
                5000003, "消费金额最多8位整数、最多2位小数");
        assertBizError(postJson("/api/car_expense_record/save", token,
                expenseBody(null, carId, "2026-12-01", new BigDecimal("100000000.00"), "other")),
                5000003, "消费金额最多8位整数、最多2位小数");

        Map<String, Object> negPrice = expenseBody(null, carId, "2026-12-01", new BigDecimal("1"), "other");
        negPrice.put("unitPrice", new BigDecimal("-0.01"));
        assertBizError(postJson("/api/car_expense_record/save", token, negPrice), 5000003, "单价不能小于0");

        Map<String, Object> price3 = expenseBody(null, carId, "2026-12-01", new BigDecimal("1"), "other");
        price3.put("unitPrice", new BigDecimal("1.234"));
        assertBizError(postJson("/api/car_expense_record/save", token, price3),
                5000003, "单价最多8位整数、最多2位小数");

        Map<String, Object> priceHuge = expenseBody(null, carId, "2026-12-01", new BigDecimal("1"), "other");
        priceHuge.put("unitPrice", new BigDecimal("100000000"));
        assertBizError(postJson("/api/car_expense_record/save", token, priceHuge),
                5000003, "单价最多8位整数、最多2位小数");

        // 边界值：0.01 与 decimal(10,2) 最大值 99999999.99 可保存，unitPrice=0 可保存
        assertEquals(1, assertOk(postJson("/api/car_expense_record/save", token,
                expenseBody(null, carId, "2026-12-01", new BigDecimal("0.01"), "other"))).asInt());
        assertEquals(1, assertOk(postJson("/api/car_expense_record/save", token,
                expenseBody(null, carId, "2026-12-01", new BigDecimal("99999999.99"), "other"))).asInt());
    }

    @Test
    @DisplayName("消费记录参数校验：日期（空、格式错误、2026-13-40、2026-02-30）")
    void validation_date() throws Exception {
        LoginInfo user = loginAs("test_qa_exp_u5", null);
        long carId = createCarOk(user, "test_qa_e车5", null, null, 1);
        String token = user.token();

        assertBizError(postJson("/api/car_expense_record/save", token,
                expenseBody(null, carId, "", "1", "other")), 5000003, "消费日期不能为空");
        assertBizError(postJson("/api/car_expense_record/save", token,
                expenseBody(null, carId, null, "1", "other")), 5000003, "消费日期不能为空");
        assertBizError(postJson("/api/car_expense_record/save", token,
                expenseBody(null, carId, "2026/12/01", "1", "other")), 5000003, "消费日期格式不正确，应为YYYY-MM-DD");
        assertBizError(postJson("/api/car_expense_record/save", token,
                expenseBody(null, carId, "2026-1-5", "1", "other")), 5000003, "消费日期格式不正确，应为YYYY-MM-DD");
        assertBizError(postJson("/api/car_expense_record/save", token,
                expenseBody(null, carId, "2026-13-40", "1", "other")), 5170002, "消费日期格式不正确，应为YYYY-MM-DD");
        assertBizError(postJson("/api/car_expense_record/save", token,
                expenseBody(null, carId, "2026-02-30", "1", "other")), 5170002, "消费日期格式不正确，应为YYYY-MM-DD");
    }

    @Test
    @DisplayName("消费记录类型校验：type/chargeType/fuelType 枚举 + 语义组合约束（D-04 修复后非法组合 5170002）")
    void validation_typeEnums() throws Exception {
        LoginInfo user = loginAs("test_qa_exp_u6", null);
        long carId = createCarOk(user, "test_qa_e车6", null, null, 1);
        String token = user.token();

        // type 必填且必须为枚举值
        assertBizError(postJson("/api/car_expense_record/save", token,
                expenseBody(null, carId, "2026-12-01", "1", null)), 5000003, "消费类型不能为空");
        assertBizError(postJson("/api/car_expense_record/save", token,
                expenseBody(null, carId, "2026-12-01", "1", "unknown_type")), 5170002, "消费类型不正确");

        // chargeType / fuelType 枚举值非法
        Map<String, Object> badCharge = expenseBody(null, carId, "2026-12-01", "1", "charge");
        badCharge.put("chargeType", "bad_charge");
        assertBizError(postJson("/api/car_expense_record/save", token, badCharge), 5170002, "充电类型不正确");

        Map<String, Object> badFuel = expenseBody(null, carId, "2026-12-01", "1", "fuel");
        badFuel.put("fuelType", "89#");
        assertBizError(postJson("/api/car_expense_record/save", token, badFuel), 5170002, "汽油类型不正确");

        // type=charge：必须带合法 chargeType，且不能带 fuelType
        assertBizError(postJson("/api/car_expense_record/save", token,
                expenseBody(null, carId, "2026-12-01", "10", "charge")),
                5170002, "充电记录必须选择充电类型");
        Map<String, Object> chargeWithFuel = expenseBody(null, carId, "2026-12-01", "10", "charge");
        chargeWithFuel.put("chargeType", "quick_charge");
        chargeWithFuel.put("fuelType", "92#");
        assertBizError(postJson("/api/car_expense_record/save", token, chargeWithFuel),
                5170002, "充电记录不能填写汽油类型");

        // type=fuel：必须带合法 fuelType，且不能带 chargeType
        assertBizError(postJson("/api/car_expense_record/save", token,
                expenseBody(null, carId, "2026-12-01", "10", "fuel")),
                5170002, "加油记录必须选择汽油类型");
        Map<String, Object> fuelWithCharge = expenseBody(null, carId, "2026-12-01", "10", "fuel");
        fuelWithCharge.put("fuelType", "95#");
        fuelWithCharge.put("chargeType", "quick_charge");
        assertBizError(postJson("/api/car_expense_record/save", token, fuelWithCharge),
                5170002, "加油记录不能填写充电类型");

        // 其它 type（parking/other/wash 等）：chargeType、fuelType 均必须为空
        Map<String, Object> parkingWithCharge = expenseBody(null, carId, "2026-12-01", "10", "parking");
        parkingWithCharge.put("chargeType", "quick_charge");
        assertBizError(postJson("/api/car_expense_record/save", token, parkingWithCharge),
                5170002, "该消费类型不能填写充电/汽油类型");
        Map<String, Object> parkingWithFuel = expenseBody(null, carId, "2026-12-01", "10", "parking");
        parkingWithFuel.put("fuelType", "92#");
        assertBizError(postJson("/api/car_expense_record/save", token, parkingWithFuel),
                5170002, "该消费类型不能填写充电/汽油类型");
        Map<String, Object> otherWithCharge = expenseBody(null, carId, "2026-12-01", "10", "other");
        otherWithCharge.put("chargeType", "home_charge");
        assertBizError(postJson("/api/car_expense_record/save", token, otherWithCharge),
                5170002, "该消费类型不能填写充电/汽油类型");

        // 非法组合均不应落库
        assertEquals(0, countRows("SELECT COUNT(1) FROM car_expense_record WHERE user_id = ?", user.userId()),
                "非法组合不应写入消费记录");

        // 合法组合全部成功，且落库字段语义一致
        Map<String, Object> validChargeBody = expenseBody(null, carId, "2026-12-01", "10", "charge");
        validChargeBody.put("chargeType", "quick_charge");
        long chargeId = createExpenseOk(user, validChargeBody);
        Map<String, Object> validCharge = jdbcTemplate.queryForMap(
                "SELECT type, charge_type, fuel_type FROM car_expense_record WHERE id = ?", chargeId);
        assertEquals("charge", validCharge.get("type"));
        assertEquals("quick_charge", validCharge.get("charge_type"));
        assertEquals("", validCharge.get("fuel_type"));

        Map<String, Object> validFuelBody = expenseBody(null, carId, "2026-12-01", "20", "fuel");
        validFuelBody.put("fuelType", "95#");
        long fuelId = createExpenseOk(user, validFuelBody);
        Map<String, Object> validFuel = jdbcTemplate.queryForMap(
                "SELECT type, charge_type, fuel_type FROM car_expense_record WHERE id = ?", fuelId);
        assertEquals("fuel", validFuel.get("type"));
        assertEquals("", validFuel.get("charge_type"));
        assertEquals("95#", validFuel.get("fuel_type"));

        long parkingId = createExpenseOk(user, expenseBody(null, carId, "2026-12-01", "30", "parking"));
        Map<String, Object> validParking = jdbcTemplate.queryForMap(
                "SELECT type, charge_type, fuel_type FROM car_expense_record WHERE id = ?", parkingId);
        assertEquals("parking", validParking.get("type"));
        assertEquals("", validParking.get("charge_type"));
        assertEquals("", validParking.get("fuel_type"));
    }

    @Test
    @DisplayName("消费记录参数校验：location/remark 长度边界、carId 必填、unitPrice 选填")
    void validation_lengthsAndCarId() throws Exception {
        LoginInfo user = loginAs("test_qa_exp_u7", null);
        long carId = createCarOk(user, "test_qa_e车7", null, null, 1);
        String token = user.token();

        Map<String, Object> longLoc = expenseBody(null, carId, "2026-12-01", "1", "other");
        longLoc.put("location", "a".repeat(51));
        assertBizError(postJson("/api/car_expense_record/save", token, longLoc), 5000003, "消费地点长度不能超过50");

        Map<String, Object> longRemark = expenseBody(null, carId, "2026-12-01", "1", "other");
        longRemark.put("remark", "a".repeat(51));
        assertBizError(postJson("/api/car_expense_record/save", token, longRemark), 5000003, "备注长度不能超过50");

        Map<String, Object> noCar = map("date", "2026-12-01", "amount", "1", "type", "other");
        assertBizError(postJson("/api/car_expense_record/save", token, noCar), 5000003, "车辆ID不能为空");

        // 边界 50 长度通过
        Map<String, Object> boundary = expenseBody(null, carId, "2026-12-01", "1", "other");
        boundary.put("location", "a".repeat(50));
        boundary.put("remark", "b".repeat(50));
        assertOk(postJson("/api/car_expense_record/save", token, boundary));
    }

    @Test
    @DisplayName("安全校验（D-01 已修复）：使用他人/不存在/已删除 carId 记账与统计均被拒 5110005 且不落库")
    void security_carIdOwnershipValidated() throws Exception {
        LoginInfo a = loginAs("test_qa_exp_own_a", null);
        LoginInfo b = loginAs("test_qa_exp_own_b", null);
        long carA = createCarOk(a, "test_qa_归属车A", "粤A88888", null, 1);
        long carB = createCarOk(b, "test_qa_归属车B", "粤B88888", null, 1);
        long ownIdB = createExpenseOk(b, carB, "2026-12-01", "12.00", "other");

        // B 使用 A 的 carId 记账：被拒 5110005，不落库
        Map<String, Object> cross = expenseBody(null, carA, "2026-12-01", "66.00", "charge");
        cross.put("chargeType", "quick_charge");
        assertBizError(postJson("/api/car_expense_record/save", b.token(), cross), 5110005, "车辆不存在");
        assertEquals(0, countRows("SELECT COUNT(1) FROM car_expense_record WHERE user_id = ? AND car_id = ?",
                b.userId(), carA), "跨用户 carId 不应写入消费记录");

        // B 使用不存在的 carId 记账：被拒 5110005
        assertBizError(postJson("/api/car_expense_record/save", b.token(),
                expenseBody(null, 99999999L, "2026-12-01", "20.00", "other")), 5110005, "车辆不存在");
        assertEquals(0, countRows("SELECT COUNT(1) FROM car_expense_record WHERE user_id = ? AND car_id = 99999999",
                b.userId()));

        // B 修改自己的记录并试图改挂到 A 的车：被拒 5110005，记录仍挂在自己车下
        assertBizError(postJson("/api/car_expense_record/save", b.token(),
                expenseBody(ownIdB, carA, "2026-12-01", "13.00", "other")), 5110005, "车辆不存在");
        assertEquals(carB, jdbcTemplate.queryForObject(
                "SELECT car_id FROM car_expense_record WHERE id = ?", Long.class, ownIdB), "原记录 carId 不应被篡改");

        // B 统计/类型统计传 A 的 carId 或不存在 carId：均被拒 5110005，不泄露/不返回 0 掩盖越权
        assertBizError(postJson("/api/car_expense_record/query_summary", b.token(), map("carId", carA)),
                5110005, "车辆不存在");
        assertBizError(postJson("/api/car_expense_record/query_type_stat", b.token(), map("carId", carA)),
                5110005, "车辆不存在");
        assertBizError(postJson("/api/car_expense_record/query_summary", b.token(), map("carId", 123456789L)),
                5110005, "车辆不存在");

        // 已逻辑删除的车辆也不能再记账
        long carToDelete = createCarOk(a, "test_qa_待删车", null, null, 0);
        assertOk(postJson("/api/user_car_info/delete", a.token(), map("id", carToDelete)));
        assertBizError(postJson("/api/car_expense_record/save", a.token(),
                expenseBody(null, carToDelete, "2026-12-01", "5.00", "other")), 5110005, "车辆不存在");

        // 各自列表只含自己的记录，A 无记录
        assertEquals(0, queryList(a, 1).path("totalSize").asInt());
        assertEquals(1, queryList(b, 1).path("totalSize").asInt());
        JsonNode ownStat = summary(b, null, carB);
        assertDecimalEquals("12.00", ownStat.path("totalAmount"));
        assertEquals(1, ownStat.path("totalCount").asInt());
    }

    @Test
    @DisplayName("消费记录列表分页：每页固定20条、按 id 倒序、pageIndex 边界、跨用户隔离")
    void queryList_paginationAndIsolation() throws Exception {
        LoginInfo a = loginAs("test_qa_exp_page_a", null);
        LoginInfo b = loginAs("test_qa_exp_page_b", null);
        long carA = createCarOk(a, "test_qa_页车A", null, null, 1);
        long lastId = 0;
        for (int i = 0; i < 21; i++) {
            lastId = createExpenseOk(a, carA, "2026-12-01", "1.00", "other");
        }

        JsonNode page1 = queryList(a, 1);
        assertEquals(20, page1.path("list").size());
        assertEquals(2, page1.path("totalPage").asInt());
        assertEquals(21, page1.path("totalSize").asInt());
        assertEquals(lastId, page1.path("list").get(0).path("id").asLong(), "应按 id 倒序");
        long prev = Long.MAX_VALUE;
        for (JsonNode n : page1.path("list")) {
            assertTrue(n.path("id").asLong() < prev);
            prev = n.path("id").asLong();
        }

        JsonNode page2 = queryList(a, 2);
        assertEquals(1, page2.path("list").size());
        assertEquals(2, page2.path("totalPage").asInt());

        JsonNode nullPage = assertOk(postJson("/api/car_expense_record/query_list", a.token(), map()));
        assertEquals(20, nullPage.path("list").size(), "pageIndex 为空按第 1 页");
        assertEquals(20, queryList(a, 0).path("list").size(), "pageIndex=0 按第 1 页");
        assertEquals(20, queryList(a, -3).path("list").size(), "pageIndex 负数按第 1 页");
        JsonNode out = queryList(a, 5);
        assertEquals(0, out.path("list").size());
        assertEquals(2, out.path("totalPage").asInt());
        assertEquals(21, out.path("totalSize").asInt());

        JsonNode ignore = assertOk(postJson("/api/car_expense_record/query_list", a.token(),
                map("pageIndex", 1, "pageSize", 3)));
        assertEquals(20, ignore.path("list").size(), "pageSize 参数被忽略，后端固定 20");

        // 新用户无记录：list 为空数组而非 null，totalPage/totalSize 为 0
        JsonNode empty = queryList(b, 1);
        assertTrue(empty.path("list").isArray());
        assertEquals(0, empty.path("list").size());
        assertEquals(0, empty.path("totalPage").asInt());
        assertEquals(0, empty.path("totalSize").asInt());
    }

    @Test
    @DisplayName("跨用户越权：不能修改/删除他人消费记录；列表只返回自己的记录")
    void crossUser_modifyDeleteForbidden() throws Exception {
        LoginInfo a = loginAs("test_qa_exp_cross_a", null);
        LoginInfo b = loginAs("test_qa_exp_cross_b", null);
        long carA = createCarOk(a, "test_qa_cross车A", null, null, 1);
        long carB = createCarOk(b, "test_qa_cross车B", null, null, 1);
        long idA = createExpenseOk(a, carA, "2026-12-01", "88.00", "repair");

        assertBizError(postJson("/api/car_expense_record/save", b.token(),
                expenseBody(idA, carB, "2026-12-01", "1.00", "other")), 5110005, "消费记录不存在");
        assertBizError(postJson("/api/car_expense_record/delete", b.token(), map("id", idA)),
                5110005, "消费记录不存在");

        // A 的记录保持原样
        JsonNode listA = queryList(a, 1);
        assertEquals(1, listA.path("totalSize").asInt());
        assertDecimalEquals("88.00", listA.path("list").get(0).path("amount"));
        assertEquals("repair", listA.path("list").get(0).path("type").asText());
        // B 列表为空
        assertEquals(0, queryList(b, 1).path("totalSize").asInt());
    }

    @Test
    @DisplayName("统计查询 query_summary：全部/年份/年月/车辆过滤/空数据/跨用户")
    void querySummary_logic() throws Exception {
        LoginInfo user = loginAs("test_qa_exp_stat_u1", null);
        long car1 = createCarOk(user, "test_qa_stat车1", null, null, 1);
        long car2 = createCarOk(user, "test_qa_stat车2", null, null, 0);

        createExpenseOk(user, car1, "2026-12-01", "100.00", "charge");
        createExpenseOk(user, car1, "2026-12-15", "200.00", "fuel");
        createExpenseOk(user, car2, "2026-11-20", "50.00", "parking");
        createExpenseOk(user, car2, "2025-12-31", "999.00", "other");

        JsonNode all = summary(user, null, null);
        assertDecimalEquals("1349.00", all.path("totalAmount"));
        assertEquals(4, all.path("totalCount").asInt());

        JsonNode y2026 = summary(user, "2026", null);
        assertDecimalEquals("350.00", y2026.path("totalAmount"));
        assertEquals(3, y2026.path("totalCount").asInt());

        JsonNode m202612 = summary(user, "2026-12", null);
        assertDecimalEquals("300.00", m202612.path("totalAmount"));
        assertEquals(2, m202612.path("totalCount").asInt());

        JsonNode m202611 = summary(user, "2026-11", null);
        assertDecimalEquals("50.00", m202611.path("totalAmount"));
        assertEquals(1, m202611.path("totalCount").asInt());

        JsonNode y2025 = summary(user, "2025", null);
        assertDecimalEquals("999.00", y2025.path("totalAmount"));
        assertEquals(1, y2025.path("totalCount").asInt());

        JsonNode car1All = summary(user, null, car1);
        assertDecimalEquals("300.00", car1All.path("totalAmount"));
        assertEquals(2, car1All.path("totalCount").asInt());

        JsonNode car1Dec = summary(user, "2026-12", car1);
        assertDecimalEquals("300.00", car1Dec.path("totalAmount"));
        assertEquals(2, car1Dec.path("totalCount").asInt());

        JsonNode car2Dec = summary(user, "2026-12", car2);
        assertDecimalEquals("0.00", car2Dec.path("totalAmount"));
        assertEquals(0, car2Dec.path("totalCount").asInt());

        // 不存在的 carId：D-01 修复后应报 5110005 车辆不存在（不再静默返回 0）
        assertBizError(postJson("/api/car_expense_record/query_summary", user.token(), map("carId", 123456789L)),
                5110005, "车辆不存在");
        assertBizError(postJson("/api/car_expense_record/query_type_stat", user.token(), map("carId", 123456789L)),
                5110005, "车辆不存在");

        // 空白 time 视为全部
        JsonNode blankTime = summary(user, "   ", null);
        assertDecimalEquals("1349.00", blankTime.path("totalAmount"));
        assertEquals(4, blankTime.path("totalCount").asInt());

        // 新用户空数据
        LoginInfo emptyUser = loginAs("test_qa_exp_stat_empty", null);
        JsonNode empty = summary(emptyUser, null, null);
        assertDecimalEquals("0", empty.path("totalAmount"));
        assertEquals(0, empty.path("totalCount").asInt());
    }

    @Test
    @DisplayName("统计查询 query_type_stat：分组金额/次数/占比四舍五入/typeName/排序/空数据")
    void queryTypeStat_logic() throws Exception {
        LoginInfo user = loginAs("test_qa_exp_stat_u2", null);
        long car1 = createCarOk(user, "test_qa_stat2车1", null, null, 1);
        long car2 = createCarOk(user, "test_qa_stat2车2", null, null, 0);

        createExpenseOk(user, car1, "2026-12-01", "100.00", "charge");
        createExpenseOk(user, car1, "2026-12-15", "200.00", "fuel");
        createExpenseOk(user, car2, "2026-11-20", "50.00", "parking");
        createExpenseOk(user, car2, "2025-12-31", "999.00", "other");

        JsonNode all = typeStat(user, null, null);
        assertTrue(all.isArray());
        assertEquals(4, all.size(), "应按 type 分 4 组");

        // 排序：按 totalAmount 倒序 other > fuel > charge > parking
        assertTypeStatRow(all.get(0), "other", "其它", "999.00", 1, "74.05");
        assertTypeStatRow(all.get(1), "fuel", "加油费", "200.00", 1, "14.83");
        assertTypeStatRow(all.get(2), "charge", "充电费", "100.00", 1, "7.41");
        assertTypeStatRow(all.get(3), "parking", "停车费", "50.00", 1, "3.71");

        JsonNode y2026 = typeStat(user, "2026", null);
        assertEquals(3, y2026.size());
        assertTypeStatRow(y2026.get(0), "fuel", "加油费", "200.00", 1, "57.14");
        assertTypeStatRow(y2026.get(1), "charge", "充电费", "100.00", 1, "28.57");
        assertTypeStatRow(y2026.get(2), "parking", "停车费", "50.00", 1, "14.29");

        JsonNode car2Nov = typeStat(user, "2026-11", car2);
        assertEquals(1, car2Nov.size());
        assertTypeStatRow(car2Nov.get(0), "parking", "停车费", "50.00", 1, "100.00");

        // 多笔同类型合并统计
        createExpenseOk(user, car1, "2026-12-20", "100.00", "charge");
        JsonNode decStat = typeStat(user, "2026-12", null);
        JsonNode chargeRow = null;
        for (JsonNode n : decStat) {
            if ("charge".equals(n.path("type").asText())) {
                chargeRow = n;
            }
        }
        assertNotNull(chargeRow, "2026-12 应包含 charge 分组");
        assertTypeStatRow(chargeRow, "charge", "充电费", "200.00", 2, "50.00");

        // 空数据返回 [] 而非 null
        LoginInfo emptyUser = loginAs("test_qa_exp_stat2_empty", null);
        JsonNode empty = typeStat(emptyUser, null, null);
        assertTrue(empty.isArray(), "空数据应返回数组");
        assertEquals(0, empty.size());
    }

    private void assertTypeStatRow(JsonNode row, String type, String typeName, String amount, int count, String percent) {
        assertEquals(type, row.path("type").asText());
        assertEquals(typeName, row.path("typeName").asText());
        assertDecimalEquals(amount, row.path("totalAmount"));
        assertEquals(count, row.path("totalCount").asInt());
        assertDecimalEquals(percent, row.path("percent"));
    }

    @Test
    @DisplayName("统计查询非法 time：2026-13/abc/2026-1/2026-12-01/20261 均报 5170002")
    void stat_invalidTime() throws Exception {
        LoginInfo user = loginAs("test_qa_exp_stat_u3", null);
        String[] badTimes = {"2026-13", "abc", "2026-1", "2026-12-01", "20261", "2026-00"};
        for (String time : badTimes) {
            assertBizError(postJson("/api/car_expense_record/query_summary", user.token(), map("time", time)),
                    5170002, "时间格式不正确");
            assertBizError(postJson("/api/car_expense_record/query_type_stat", user.token(), map("time", time)),
                    5170002, "时间格式不正确");
        }
    }

    @Test
    @DisplayName("统计跨用户隔离：B 看不到 A 的数据，传 A 的 carId 被 5110005 拒绝（不返回 0 也不泄露）")
    void stat_crossUserIsolation() throws Exception {
        LoginInfo a = loginAs("test_qa_exp_stat_ca", null);
        LoginInfo b = loginAs("test_qa_exp_stat_cb", null);
        long carA = createCarOk(a, "test_qa_stat_crossA", null, null, 1);
        createExpenseOk(a, carA, "2026-12-01", "500.00", "charge");

        JsonNode summaryB = summary(b, null, null);
        assertDecimalEquals("0", summaryB.path("totalAmount"));
        assertEquals(0, summaryB.path("totalCount").asInt());

        // B 显式传 A 的 carId：D-01 修复后 5110005 拒绝
        assertBizError(postJson("/api/car_expense_record/query_summary", b.token(),
                map("time", "2026", "carId", carA)), 5110005, "车辆不存在");
        assertBizError(postJson("/api/car_expense_record/query_type_stat", b.token(),
                map("carId", carA)), 5110005, "车辆不存在");

        JsonNode statB = typeStat(b, null, null);
        assertTrue(statB.isArray());
        assertEquals(0, statB.size(), "B 未传 carId 的统计应为空数组");

        assertEquals(1, summary(a, "2026", null).path("totalCount").asInt());
        assertDecimalEquals("500.00", summary(a, "2026", null).path("totalAmount"));
    }

    @Test
    @DisplayName("业务行为（D-03 已修复）：车辆存在消费记录时禁止删除（5170004），删除记录后可正常删除车辆")
    void deleteCar_blockedWhenExpensesExist() throws Exception {
        LoginInfo user = loginAs("test_qa_exp_orphan", null);
        long carId = createCarOk(user, "test_qa_孤儿车", null, null, 1);
        long recordId = createExpenseOk(user, carId, "2026-12-01", "80.00", "parking");

        // 有消费记录时删除车辆被拒 5170004，车辆与记录均保留
        assertBizError(postJson("/api/user_car_info/delete", user.token(), map("id", carId)),
                5170004, "该车辆下存在消费记录");
        assertEquals(0, countRows("SELECT is_deleted FROM user_car_info WHERE id = ?", carId),
                "删车被拒后车辆不应被逻辑删除");
        assertEquals(1, queryList(user, 1).path("totalSize").asInt(), "消费记录应保留");
        assertEquals(1, countRows("SELECT COUNT(1) FROM user_car_info WHERE user_id = ? AND is_deleted = 0", user.userId()));
        assertDecimalEquals("80.00", summary(user, "2026", null).path("totalAmount"));
        assertEquals(1, summary(user, "2026", null).path("totalCount").asInt());

        // 先删除该车下消费记录，再删除车辆成功
        assertEquals(1, assertOk(postJson("/api/car_expense_record/delete", user.token(), map("id", recordId))).asInt());
        assertEquals(1, assertOk(postJson("/api/user_car_info/delete", user.token(), map("id", carId))).asInt());
        assertEquals(1, countRows("SELECT is_deleted FROM user_car_info WHERE id = ?", carId),
                "删除车辆应为逻辑删除 is_deleted=1");

        // 删除后：车辆列表/消费列表为空，统计归零
        JsonNode cars = assertOk(postJson("/api/user_car_info/query_list", user.token(), map("pageIndex", 1)));
        assertEquals(0, cars.path("totalSize").asInt());
        assertEquals(0, queryList(user, 1).path("totalSize").asInt());
        assertDecimalEquals("0", summary(user, "2026", null).path("totalAmount"));
        assertEquals(0, summary(user, "2026", null).path("totalCount").asInt());
    }
}
