# 测试报告（2026-12-18）

## 一、测试概要

| 项目 | 内容 |
| --- | --- |
| 测试范围 | 用户登录/资料、车辆、消费账单相关后端接口与业务逻辑 + 微信小程序 utils/pages 逻辑与联调契约 |
| 后端工程 | `O:/HQ/3.my_work/workspace/car-assistant`（car-service-api / car-core / car-common） |
| 小程序工程 | `O:/HQ/3.my_work/workspace/car-assistant-weixin`（原生小程序） |
| 环境 | Spring Boot 3.3.0 / Java 21.0.6 / MySQL 5.7 `127.0.0.1:3306/car-assistant` / Redis `127.0.0.1:6379`；后端运行于 `http://127.0.0.1:8040/car-service-api` |
| 被测对象版本核对 | 运行进程 PID 632（Idea 启动，启动时间 2026-12-18 21:14:50，classpath 使用 `target/classes`）。`target/classes` 编译时间 21:03:49 起，全部源码最新修改时间 21:00:42，**运行中的类与当前工作区源码一致**；`car-service-api-0.0.1-SNAPSHOT.jar`（20:46）未被运行进程使用。 |
| 用例总数 / 通过 / 失败 | **81 / 81 / 0**（后端 50：单元 10 + 集成 40；小程序 Node harness 31：主流程 29 + 截断 1 + 启动登录 1） |
| 说明 | 部分用例为「缺陷复现用例」：断言当前有缺陷的实际行为（如 carId 未校验归属可入账、总支出不含充电/加油等），用例通过 = 缺陷已稳定复现，报告中单列为缺陷。 |
| 结论 | 后端接口主流程、参数校验、鉴权、统计计算、跨用户隔离基本正确，但存在 **1 个 P1 数据安全/一致性问题（消费记录 carId 未校验归属与存在性）**、**5 个 P2 功能/一致性问题**、**8 个 P3 边界/工程质量问题**。建议修复 P1/P2 后再发布，P3 排期处理。 |
| 数据清理 | 测试数据统一 `test_qa_` 前缀，用例级/ suite 级清理完成；**基线数据（user id=1、user_car_info id=1 软删旧数据）未被本测试修改**。测试期间检测到外部（非本测试）为 user id=1 新增了车辆 id=2 与 2 条消费记录（21:32~21:33 产生），本测试未触碰。 |

---

## 二、缺陷清单

### D-01【P1 严重｜归属：后端】消费记录 save 未校验 carId 的归属与存在性

- **问题描述**：`CarExpenseRecordServiceImpl.save` 直接使用请求中的 `carId` 落库，未校验该车辆是否存在、是否属于当前登录用户。
- **期望 vs 实际**：
  - 期望：使用他人 carId 或不存在 carId 记账应返回业务错误（如 5110005 车辆不存在/无权操作），不落库。
  - 实际：均返回 `code=200` 保存成功；用户 B 可挂账到用户 A 的车，也可挂到 `99999999` 不存在的车；B 后续用 A 的 carId 统计还能统计到自己这条脏数据。
- **复现 / 用例**：`CarExpenseRecordIntegrationTest#security_carIdOwnershipNotValidated`
  - B 登录后 `POST /api/car_expense_record/save {"carId":<A的车id>,"date":"2026-12-01","amount":66.00,"type":"charge","chargeType":"quick_charge"}` → HTTP 200，`{"code":200,"data":1}`；DB 存在 `user_id=B, car_id=A车` 记录；随后 `query_summary {"carId":A车}` 返回 `totalAmount=66.00,totalCount=1`。
  - `{"carId":99999999,...}` → 同样保存成功。
- **代码定位**：
  - `car-service-api/src/main/java/com/huqing/icu/service/impl/CarExpenseRecordServiceImpl.java:104-138`（新增 `record.setCarId(saveReq.getCarId())` 行 109；修改 `record.setCarId(...)` 行 126 均无校验）
  - `car-service-api/src/main/java/com/huqing/icu/model/req/CarExpenseRecordSaveReq.java`（carId 仅 `@NotNull`）
- **修复建议**：service 注入 `UserCarInfoMapper`，在 save 新增/修改分支前调用 `selectByIdAndUserId(carId, userId)`，为空则抛 `BusinessException(DATA_NOT_EXIST, "车辆不存在，请检查")`；统计/列表接口的 carId 过滤建议同样校验归属（目前仅因 SQL 带 user_id 未泄露数据，但会返回 0 而非提示）。

---

### D-02【P2 严重｜归属：小程序（后端已提供接口未用）】首页「今年总支出」与 stats 页仅统计养车账本，不含充电费/加油费

- **问题描述**：充电记录（type=charge）和加油记录（type=fuel）一律进入 `charges`/`fuels` 桶，`listLedger()` 不含它们；`home.js`「今年总支出」与 `stats.js`「总支出/按类型占比」只遍历 `store.listLedger()`，导致用户记账的大头（充电/加油）完全不计入「总支出/数据统计」。
- **期望 vs 实际**：同一天记 停车费 50 + 充电 100 + 加油 200：
  - 后端 `query_summary` 返回 `totalAmount=350, totalCount=3`。
  - 首页显示 `sum.amount="50", label="共 1 笔"`；stats 显示 `count=1, totalText="50", rows=[停车费]`。
- **复现 / 用例**：`weixin-harness/run-all.js` WX-22、WX-23（真实后端写入 3 条记录后加载真实 `pages/home/home.js`、`pages/stats/stats.js` 配置执行 `refresh()` / `onShow()`）。
- **代码定位**：
  - `car-assistant-weixin/pages/home/home.js:50-58`（只读 `store.listLedger()`）
  - `car-assistant-weixin/pages/stats/stats.js:100-110`（`filterList` 只取 `store.listLedger()`）
  - `car-assistant-weixin/utils/store.js:235-290`（`buildExpenseCaches` 分桶）
  - 后端已有 `POST /api/car_expense_record/query_summary`、`POST /api/car_expense_record/query_type_stat`（`CarExpenseRecordController.java:56-65`），经全局搜索小程序**完全未调用**。
- **修复建议**：明确产品口径后二选一：① 首页/统计页改调后端 `query_summary`、`query_type_stat`（支持年份/年月、carId，已验证口径正确、占比四舍五入正确）；② 若暂不接后端，前端聚合 `ledger+charges+fuels` 全部记录（注意 charge/fuel 的 type 需还原为中文展示名）。

---

### D-03【P2 严重｜归属：后端 + 小程序】删除车辆不级联，消费记录成孤儿；编辑记录时 car-mixin 静默把 carId 改成默认/第一辆车

- **问题描述**：`UserCarInfoServiceImpl.delete` 仅逻辑删除车辆，关联消费记录仍保留（`is_deleted=0`、`car_id` 指向已删车辆）；小程序 `car-mixin.refreshCar` 发现当前 carId 无效时静默回落 `defCar()`（默认车或第一辆），编辑旧记录并保存会把记录悄悄改挂到别的车上；无车时 carId 置空，保存被「请先添加车辆」拦截，旧记录无法编辑/删除归属。
- **期望 vs 实际**：
  - 期望：删除车辆时明确处理关联消费记录（禁止删除/级联软删/迁移），或编辑页明确提示「原车辆已删除，请重新选择」。
  - 实际：后端不处理；小程序无任何提示地改写 carId。
- **复现 / 用例**：
  - `CarExpenseRecordIntegrationTest#deleteCar_keepsExpenseRecords`：删车后 `query_list totalSize=1`、记录 carId 仍为已删车、`query_summary "2026"` 仍计 80.00。
  - `weixin-harness/run-all.js` WX-28：记录 carId=62(已删) → 编辑页 `onLoad({id})` 后 `data.carId` 变为 60（默认/第一辆车），`modals.length=0`（无提示）。
  - WX-29：删除全部车辆后编辑记录 `data.carId=""`，`onSave` 弹窗「请先添加车辆」，记录仍在后端统计中。
- **代码定位**：
  - `car-service-api/src/main/java/com/huqing/icu/service/impl/UserCarInfoServiceImpl.java:139-148`（delete 未检查/处理 car_expense_record）
  - `car-assistant-weixin/utils/car-mixin.js:13-31`（refreshCar 静默回落）
  - `car-assistant-weixin/pages/expense/expense.js:54-67`（fill 后回调 refreshCar 覆盖 carId）
- **修复建议**：后端删除车辆前校验是否存在未删除消费记录（存在则拒绝并提示，或按产品方案级联软删/迁移）；小程序 `refreshCar` 区分「新建表单」与「编辑已有记录」：编辑时若原车已删，保留原 carId 并提示用户重新选择车辆，不要静默替换。

---

### D-04【P2 严重｜归属：后端 + 小程序】type 与 chargeType/fuelType 无一致性校验，小程序按 fuelType/chargeType 分桶导致脏数据误分类

- **问题描述**：后端对 `type`、`chargeType`、`fuelType` 各自做枚举校验但彼此无约束：`type=parking` 可带 `fuelType=92#` 或 `chargeType=quick_charge`；`type=charge` 可不带 `chargeType`。小程序 `buildExpenseCaches` 优先判断 `typeCode === 'fuel' || fuelType`，再判断 `typeCode === 'charge' && chargeCode`，于是：
  - `type=charge` 且无 `chargeType` → 落入账本桶（显示为「充电费」，不进充电列表）；
  - `type=parking` 且带 `fuelType=92#` → 被分进**加油记录**（停车费出现在加油列表）；
  - `type=charge` 且带 `chargeType` 与 `fuelType` → 因先命中 fuelType 被分进**加油记录**。
- **期望 vs 实际**：期望后端保证语义一致（charge 必有 chargeType 且无 fuelType；fuel 必有 fuelType；其他类型两者为空），前端仅按 `type` 分桶；实际见上。
- **复现 / 用例**：
  - `CarExpenseRecordIntegrationTest#validation_typeEnums`：3 组脏组合全部返回 `code=200` 保存成功。
  - `weixin-harness/run-all.js` WX-19：写入 3 条脏数据后 `refreshExpenses()` 实际分桶 `ledger=1, charges=0, fuels=2`。
- **代码定位**：
  - `car-service-api/src/main/java/com/huqing/icu/service/impl/CarExpenseRecordServiceImpl.java:79-102`
  - `car-assistant-weixin/utils/store.js:250-276`
- **修复建议**：后端增加组合约束（如 `type=charge` 必须 `chargeType` 且 `fuelType` 置空；`type=fuel` 必须 `fuelType` 且 `chargeType` 置空；其他 type 两者必须为空）；小程序分桶改为以 `raw.type` 为准（`type==='fuel'`、`type==='charge'`），`chargeType`/`fuelType` 只做展示。

---

### D-05【P2 严重｜归属：小程序】头像把本机保存路径写入后端（跨设备/重装不可用）；onSave 强制昵称导致只改头像无法保存

- **问题描述**：
  1. `profile.js onChooseAvatar` 用 `wx.getFileSystemManager().saveFile` 把临时头像转存为本机文件，直接把 `savedFilePath`（`wxfile://store_...` 或基线中可见的 `http://store/...` 本机存储路径）提交后端 `avatar_url`；该路径仅当前设备有效，换设备/清除缓存/重装后头像无法显示；且每次选择都会新增一个本地持久文件，无清理逻辑。
  2. `onSave` 强制校验昵称非空（`if (!nickname) toast('请填写昵称')`），只选头像不填昵称无法保存；后端 `update_profile` 本身是允许仅传头像的（已验证 `updateProfile_avatarOnly_allowedByBackend` 成功）。
  3. 基线证据：数据库 user id=1 的 `avatar_url` 当前为 `http://store/49ilRJnvgcmXcbbb59a14f474f952d7362108ea66a9a.jpeg`，即本机保存路径已落库。
- **复现 / 用例**：
  - `weixin-harness/run-all.js` WX-25：`nickname='' + avatarUrl=wxfile://...` → `toast='请填写昵称'`，`auth.updateProfile` 未被调用。
  - WX-26：`onChooseAvatar` 调用 `saveFile`，`data.avatarUrl='wxfile://store_test_qa_saved_avatar_1.jpeg'`；真实调用后端后 `/api/user/info` 返回该 `wxfile://` 路径。
- **代码定位**：`car-assistant-weixin/pages/profile/profile.js:23-38`（saveFile）、`:49-59`（强制昵称）；`pages/profile/profile.wxml:28`（昵称标「必填」）。
- **修复建议**：头像改走上传接口存对象存储（工程已有 MinIO SDK 依赖）返回 https URL 再保存；本地仅保留上传前预览，不上送本地路径，也不重复 saveFile；产品上允许「仅改头像」保存（昵称留空时不覆盖原昵称）或明确提示为什么必须填昵称。

---

### D-06【P2 严重｜归属：小程序】`app.globalData.loginReady` 缓存陈旧 rejected Promise：静默重登恢复后 `waitLogin()` 仍返回启动时的失败结果

- **问题描述**：`app.js onLaunch` 调 `this.login()` 把 Promise 存入 `globalData.loginReady`；启动时网络/微信失败该 Promise 永久 rejected。之后 `request.js` 收到 5020002 时由 `unauthorizedHandler` 调用的是 `auth.login()`（`utils/auth.js:129`），并不会更新 `globalData.loginReady`。页面（如 my 页 `app.waitLogin()`）之后仍拿到旧的 rejected Promise：新用户 `guideProfile` 引导、`logged` 状态不会因恢复成功而自动更新，my 页会一直停留在「未登录/点击重新登录」，直到手动调用 `app.login()`。
- **复现 / 用例**：`weixin-harness/app-login-test.js` WX-APP-01：模拟启动登录失败→`auth.login()` 成功恢复（缓存用户 `recovered`）→ `app.waitLogin()` 仍 `rejected:5020009`，`globalData.loginReady` 未变；再次 `app.login()` 才 resolved。
- **代码定位**：`car-assistant-weixin/app.js:24-37`、`utils/request.js:64-71`、`utils/auth.js:129`。
- **修复建议**：让 `auth.login()` 成功后通知 app 更新 `globalData.user/loginReady/guideProfile`（如 auth 暴露事件或 `app.login()` 在 unauthorizedHandler 中调用）；或 `waitLogin()` 在缓存 Promise rejected 且 `auth.getCachedUser()` 已存在时改用成功结果/重新发起 `app.login()`。

---

### D-07【P2 严重｜归属：后端】字典接口 `/api/biz_dict_item/query_by_dict_code` 运行必 500：数据库缺少 biz_dict/biz_dict_item 表，且表设计脚本、实体类型、XML 互不一致

- **问题描述**：
  1. `car-assistant` 库当前仅有 `user`、`user_car_info`、`car_expense_record` 三张表，`biz_dict`/`biz_dict_item` 不存在；接口放行登录后访问数据库直接报错，真实运行返回 HTTP 500 Spring 默认 JSON。
  2. `doc/表设计/V1/公共配置.sql` 的 `biz_dict_item` 没有 `dict_code` 列，而 XML（`BizDictItemMapper.xml`）按 `dict_code` 查询；`BizDictItem.dictCode` 实体类型为 `Long`，而 XML 参数/表设计为 `varchar`。
- **复现 / 证据**：
  - 运行中服务：`curl "http://127.0.0.1:8040/car-service-api/api/biz_dict_item/query_by_dict_code?dictCode=charge_type"` → `HTTP 500 {"timestamp":...,"status":500,"error":"Internal Server Error","path":"/car-service-api/api/biz_dict_item/query_by_dict_code"}`。
  - `AuthUserIntegrationTest#auth_exemptPaths`：MockMvc 捕获根因异常（缺表 `biz_dict`），同时证明该接口确实未被登录拦截器拦成 5020002。
  - MySQL：`SHOW TABLES` 仅 3 张表。
- **代码定位**：`BizDictItemController.java:29-33`、`BizDictItemServiceImpl.java:36-43`、`car-core/src/main/resources/mapper/BizDictItemMapper.xml`、`car-core/src/main/java/com/huqing/icu/model/entity/BizDictItem.java:25-26`、`car-core/src/main/resources/mapper/BizDictMapper.xml`、`doc/表设计/V1/公共配置.sql`。
- **修复建议**：按现行字段规范补齐 `biz_dict`/`biz_dict_item` 建表脚本并执行（同时修正 V1 脚本缺 `dict_code` 列的问题、把 `BizDictItem.dictCode` 与 `BizDictMapper.selectByDictCode` 类型统一为 String）；在小程序端尚未使用该接口前也可先下线/改造为静态枚举。修复前建议在 `GlobalExceptionHandler` 中把缺表类异常转为可读业务错误（见 D-08）。

---

### D-08【P3 一般｜归属：后端】统一异常响应带 fastjson `@type` 且 Content-Type 为 text/plain；未兜底异常返回 Spring 默认 JSON（无 state.code/msg）

- **问题描述**：
  1. `ProtocolUtils` 错误响应通过 `JsonUtils.obj2String`（`JSONWriter.Feature.WriteClassName`）序列化，实际响应体为 `{"@type":"java.util.HashMap","state":{"@type":"java.util.HashMap","msg":"请先登录","code":5020002}}`，且因 ControllerAdvice 返回 `String` 未声明 produces，响应 `Content-Type: text/plain;charset=UTF-8`。
  2. `GlobalExceptionHandler` 的通用 `Exception` 兜底被注释；金额超 `decimal(10,2)`（`100000000.00`）、缺表等未处理异常直接落到 Spring 默认错误 JSON（`{"timestamp","status":500,"error":"Internal Server Error","path"}`），没有 `state.code/msg`；非法 JSON 请求体返回 HTTP 400 默认 JSON；`GET /api/user/login` 返回 405 默认 JSON。
- **影响**：当前小程序 `request.js` 已做「字符串 JSON.parse + 取 body.state」和兜底文案，**实测可正常解析**（WX-02 通过，code=5110005/msg 正确）；但响应契约不统一：任何依赖 `application/json` 或读取 `data` 的客户端会失败；未兜底异常时用户只能看到通用「请求失败，请稍后重试」且无业务码。
- **证据**：live curl：无 token 访问 `query_default` → HTTP 200 + `Content-Type: text/plain;charset=UTF-8` + 上述带 `@type` 的 JSON；`CarExpenseRecordIntegrationTest#validation_amount` 中 `100000000.00` 触发 `DataIntegrityViolationException` 未转换为业务错误（MockMvc 直接抛出）；`AuthUserIntegrationTest#login_parameterValidation` 中非法 JSON→400、GET→405。
- **代码定位**：`car-common/src/main/java/com/huqing/common/utils/JsonUtils.java:19`、`car-common/src/main/java/com/huqing/common/utils/ProtocolUtils.java:129-136`、`car-common/src/main/java/com/huqing/common/base/handler/GlobalExceptionHandler.java:56-60`（业务异常 handler 返回 String）、`:141-146`（被注释的兜底 handler）。
- **修复建议**：错误响应改用与 `R<T>` 一致的 JSON（或至少去掉 `WriteClassName`、设置 `produces = MediaType.APPLICATION_JSON_VALUE`）；补充 `@ExceptionHandler(Exception.class)` 兜底返回统一错误码（如 500/5000000）并记录日志；对金额上限、请求体格式错误做前置校验/友好提示。

---

### D-09【P3 一般｜归属：后端】CORS 预检带 Origin 返回 403（`CommonBeanConfig` 未导入 `CorsConfig`）

- **问题描述**：`car-common` 提供 `CorsConfig`，但 `car-service-api` 的 `CommonBeanConfig` 只 `@Import` 了 `RedisConfig, RedisUtils, RestTemplateConfig, GlobalExceptionHandler`，未导入 CORS 配置。带 `Origin` 的 OPTIONS 预检被 Spring `DefaultCorsProcessor` 以 `Invalid CORS request` 403 拒绝；无 Origin 的 OPTIONS 返回 200。
- **影响**：微信 `wx.request` 无浏览器 CORS 限制，不影响当前小程序；后续 H5/Web 端、Knife4j 跨域调试或后台管理跨域调用会失败。
- **证据**：live curl `OPTIONS /api/user/info -H "Origin: http://example.com" -H "Access-Control-Request-Method: GET"` → HTTP 403 `Invalid CORS request`；`AuthUserIntegrationTest#optionsPreflightBehavior` 断言无 Origin 200、带 Origin 403。
- **代码定位**：`car-service-api/src/main/java/com/huqing/icu/config/CommonBeanConfig.java:16`；`car-common/src/main/java/com/huqing/common/config/CorsConfig.java`。
- **修复建议**：`CommonBeanConfig` 的 `@Import` 加上 `CorsConfig.class`，或在 `MyWebMvcConfigurer` 中注册 `CorsFilter` 仅对需要的路径放行。

---

### D-10【P3 一般｜归属：后端】参数约束宽松：消费金额允许 0、购车日期不校验格式

- **问题描述**：
  - `CarExpenseRecordSaveReq.amount` 只有 `@DecimalMin("0")`，`amount=0` 能保存（小程序页面校验 `amt<=0` 会拦截，但 `store.toAmount('')=0` 可绕过，WX-21 已复现后端落库 0.00）。
  - `UserCarInfoSaveReq.consumeDate` 仅 `@Size(max=20)`，不校验格式；存 `"not-a-date"` 成功（集成测试 `save_validation` 已断言）。
- **影响**：与小程序端校验口径不一致；脏日期会影响后续展示/排序；0 元记录可能污染统计笔数。
- **代码定位**：`CarExpenseRecordSaveReq.java:35`、`UserCarInfoSaveReq.java:32-33`、`weixin utils/store.js:366-380`（toAmount）。
- **修复建议**：金额若业务不允许 0 改为 `@DecimalMin(value="0.01")`（或明确 0 为合法并统一前端）；`consumeDate` 增加 `@Pattern(regexp="^\\d{4}-\\d{2}-\\d{2}$")` 并在 service 用 `LocalDate.parse` 校验真实日期（与消费日期保持一致）。

---

### D-11【P3 一般｜归属：小程序】`store.fetchAll` 最多拉 100 页（2000 条），超出后静默截断

- **问题描述**：`fetchAll` 循环条件 `while (pageIndex <= 100)`，当后端 `totalPage > 100` 时只取前 2000 条即结束，无任何提示；账本/统计/列表会少了 2000 条之后的记录。
- **证据**：`weixin-harness/cap-test.js` WX-CAP-01：stub 返回 `totalPage=150,totalSize=3000`，实际分页请求 100 次、加载 2000 条，静默丢弃 1000 条。
- **代码定位**：`car-assistant-weixin/utils/store.js:80-93`。
- **修复建议**：循环条件按 `totalPage`（同时保留安全上限并在超限时提示/上报）；或由后端提供不分页导出/按年拉取、统计走 `query_summary/query_type_stat`。

---

### D-12【P3 一般｜归属：小程序】store 模块级缓存不区分账号，切换账号/重新登录后 `ensureCarsLoaded/ensureExpensesLoaded` 直接返回上一账号数据

- **问题描述**：`cars/ledger/charges/fuels/carsLoaded/expensesLoaded` 是模块级变量，无按 userId 维度隔离，也没有在 `auth.login()` 成功（尤其 openid 变化/换 token 换用户）时清空。若进程内发生账号切换，页面用 `ensureCarsLoaded()`（car-form/expense 等）会直接使用上一账号缓存而不发请求。当前产品无退出登录入口，触发概率低，但一旦新增切换账号/注销功能就是数据串号风险。
- **证据**：`weixin-harness/run-all.js` WX-27：A 有 1 辆车；切换 storage 为 B（后端查询 B 实际 0 辆车）后调 `store.ensureCarsLoaded()` 返回 A 的 `node车1改`，且请求日志无新请求。
- **代码定位**：`car-assistant-weixin/utils/store.js:23-30, 157-160, 313-316`；`utils/auth.js`（无清理钩子）。
- **修复建议**：`store` 暴露 `resetCache()`，在 `auth.login()` 成功且 userId 变化时调用，清空内存数据并将 `carsLoaded/expensesLoaded` 置 false、`carsPromise/expensesPromise` 置 null（同时可按需清理页面/本地缓存）。

---

### D-13【P3 一般｜归属：小程序】保存后刷新失败仍提示成功；`decodeURIComponent(query.type)` 对含裸 `%` 参数抛 URIError

- **问题描述**：
  1. `store.saveExpense` 保存成功后 `await refreshExpenses()` 但忽略其返回的 `error`，`saveExpense` 始终返回 `{data:1, error:null}`；页面据此提示「保存成功」，若刷新失败（网络抖动）列表仍是旧数据/数据不一致，用户看到成功但列表没更新。
  2. `expense.js onLoad` 对 `query.type` 直接 `decodeURIComponent`，未 try/catch；若 URL 参数含非法的裸 `%`（如 `?type=100%`）会抛 `URIError` 中断 onLoad。
- **证据**：`store.js:350-359` 代码审查；WX-24 中 `onLoad({type:'100%'})` 抛出 `URIError`（测试断言通过）。
- **代码定位**：`car-assistant-weixin/utils/store.js:350-359`、`pages/expense/expense.js:44`。
- **修复建议**：`saveExpense` 返回前检查刷新结果，刷新失败给「保存成功但刷新失败，请下拉重试/重启」提示；`decodeURIComponent` 用 try/catch 包裹（或 WeChat 已解码时直接使用，不再二次解码）。

---

### D-14【P3 一般｜归属：工程/测试基建】工程自带测试 `CarServiceApiApplicationTests` 无法启动上下文；本机 JDK21 + Mockito inline mockmaker 不可用

- **问题描述**：
  1. `car-core` 的 `CarCoreApplication`（`@SpringBootApplication`）与 `CarServiceApiApplication` 同在 `com.huqing.icu` 包，后者依赖 car-core 时 classpath 上出现两个 `@SpringBootConfiguration`，`@SpringBootTest` 未指定 `classes` 时启动报 `IllegalStateException: Found multiple @SpringBootConfiguration annotated classes`（`mvn -Dtest=CarServiceApiApplicationTests` 复现，1 error）。
  2. 本机 JDK 21.0.6 下 Mockito 5 inline mockmaker 自附加失败（`Could not initialize inline Byte Buddy mock maker`），`@MockBean` 无法初始化。
- **规避/处理（未改生产代码）**：新增测试类统一 `@SpringBootTest(classes = CarServiceApiApplication.class)`；添加测试资源 `car-service-api/src/test/resources/mockito-extensions/org.mockito.plugins.MockMaker`（`mock-maker-subclass`），`@MockBean WeChatApiClient` 正常工作。
- **代码定位**：`car-core/src/main/java/com/huqing/icu/CarCoreApplication.java`、`car-service-api/src/test/java/com/huqing/icu/CarServiceApiApplicationTests.java`。
- **修复建议**：`CarServiceApiApplicationTests` 补 `classes = CarServiceApiApplication.class`；长期建议移除 car-core 中多余的启动类或改用 `@Configuration`；在工程测试规范中固化 `@SpringBootTest(classes=...)` 与 mockito 配置。

---

## 三、已验证正常的能力清单

### 后端（真实 MySQL/Redis；仅 Mock 微信 code2Session 成功分支；失败分支另用真实微信接口/单测验证）

- **登录/注册**
  - 新用户首次登录自动注册：`nickname=微信用户`、`avatar_url=""`、`status=1`、`is_deleted=0`；`data.isNewUser=true` 字段名与小程序 `auth.js` 读取的 `data.isNewUser` 一致（JSON 确认无 `newUser`/蛇形命名）；响应不下发 `openid`/`sessionKey`。
  - token：32 位无短横线 uuid；真实写入 Redis `app:user:token:<token>`，值为 userId（序列化为 `"userId"`），TTL 604800 秒（7 天）；可直接用于 `/api/user/info`。
  - 已存在用户再次登录：`isNewUser=false`、不重复插入、新旧 token 均有效。
  - unionid 空值时登录补全；已存在 unionid 不被覆盖。
  - 禁用账号（status=0）登录 → `5170004 账号已被禁用`。
  - 参数校验：empty/空白/缺失/超长(129) code → `5000003` 对应中文提示；非 JSON 媒体类型 → `state 5000003 请求方法不正确`；非法 JSON → HTTP 400；`GET /api/user/login` → 405；校验失败不调用微信接口。
  - 同一 openid 4 线程并发首次登录：全部成功返回同一 userId、`isNewUser=true` 最多 1 次、DB 仅 1 条用户（唯一索引冲突分支未导致报错）。
  - `WeChatApiClient` 单测 10 条：正常映射 openid/unionid/session_key；40029 与 40163 → `5020010 微信登录凭证无效，请重新登录`；45011 → `5020009 登录过于频繁，请稍后再试`；其它非 0 errcode、空响应、缺少 openid → `5020009`；HTTP 异常 → `5170001`；appid/secret 缺失 → `5020009 微信小程序配置缺失`。另用运行中服务+真实微信接口以无效 code 实测返回 `5020010`。
- **鉴权拦截**
  - 缺失 token / 伪造 token / Redis 值为非数字 32 位 token → `5020002`（「请先登录」/「登录已失效，请重新登录」）；`query_default`、`car_expense_record/query_summary` 等同样拦截。
  - `token` 请求头（前后空格 trim 生效）与 `Authorization: Bearer <token>` 均可通过；小写 `bearer ` 不识别（行为约定）；`?token=` 不支持（行为约定）。
  - 滑动续期：将 TTL 缩短到 60 秒后任意通过鉴权的请求会把 TTL 重置回约 7 天。
  - 放行：`/api/user/login` 无需 token；`/api/biz_dict_item/**` 确实不经过登录拦截（其 500 为缺表问题 D-07）。
  - 无 Origin 的 OPTIONS 直接放行 200。
- **用户资料**
  - `update_profile` 昵称+头像保存、昵称 trim、`/api/user/info` 返回最新值；仅传头像后端允许保存；两者全空/未传 → `5170002 昵称和头像不能同时为空`；昵称 64/512 边界通过、65/513 → `5000003`；未登录 → `5020002`；`/api/user/info` 不返回 openid。
- **车辆**
  - 新增/修改全字段落库与返回（name、licensePlateNumber、consumeDate、isDefault、userId、createTime、updateTime）。
  - 名称唯一（同用户、trim 后判重、修改排除自身、跨用户可重名）；车牌唯一（非空判重、修改排除自身、空车牌可多辆）。
  - 校验：名称必填/空白/31 字、车牌 31 字、购车日期 21 字、isDefault 仅 0/1 → 对应 `5000003` 提示；`set_default` 缺 id → `5000003`。
  - 默认互斥：新增/修改设默认会取消旧默认；`set_default` 切换正确、重复设置幂等；全部显式非默认时 `query_default.defaultCar=null, totalCount` 仍为总数。
  - 删除：逻辑删除 `is_deleted=1`、重复删除 `5110005`；删除默认车后 `defaultCar=null`。
  - 分页：固定 20 条/页、按 id 倒序；`totalPage/totalSize` 正确（22 条→2 页）；`pageIndex` 为空/0/负数按第 1 页；越界页返回空列表但 total 正确；`pageSize` 参数被忽略。
  - 跨用户隔离：B 看不到 A 的车辆，B 改/删/设默认 A 的车均 `5110005 车辆不存在`，A 数据不受影响。
- **消费/账单**
  - 新增/修改全字段落库与返回；可选字段不传时清空/unitPrice 默认 0.00；修改不存在 id → `5110005`；删除为逻辑删除 `is_deleted=1`、只能删自己的、重复删除 `5110005`。
  - 校验提示准确：金额缺失/负数、单价负数、日期空/格式错/`2026-13-40`/`2026-02-30`、type 缺失/非法、chargeType 非法、fuelType 非法、location/remark 超 50、carId 缺失；边界 50/50 通过。
  - 列表分页固定 20、id 倒序、pageIndex 空/0/负/越界、pageSize 忽略；新用户 `list=[]`、total 0。
  - 统计 `query_summary`：全部/年份/年月/空白视为全部/carId 过滤/不存在 carId 返回 0/新用户返回 0 与 0 笔，金额与笔数与本测试数据完全一致。
  - 统计 `query_type_stat`：按 type 分组、按金额倒序、typeName 中文映射（充电费/加油费/停车费/其它）、percent 保留 2 位四舍五入（74.05、14.83、7.41、3.71；57.14、28.57、14.29；100.00）、多笔同类型合并、空数据返回 `[]`。
  - 非法 time（`2026-13`、`abc`、`2026-1`、`2026-12-01`、`20261`、`2026-00`）→ `5170002 时间格式不正确`。
  - 跨用户隔离：B 改/删 A 记录 `5110005`，B 列表/汇总/类型统计均不含 A 数据，B 传 A 的 carId 不泄露统计。

### 小程序（真实 utils/pages 代码 + 真实后端 + 测试用户 token）

- `request.js`：业务错误响应（text/plain + `@type` JSON）能被正确解析为 `{code,msg}`；`5020002` 自动触发静默重登并重试原请求一次成功，请求时序 `query_list → login → query_list`，新 token 写回本地；重登失败时 store 返回 error（不抛异常）且保留旧缓存。
- `auth.js`：静默登录成功流程保存 token/user；真实失败分支（真实后端/微信返回 5020010）不落 token、不缓存用户；`fetchUserInfo` 走真实后端正常刷新。
- `store.js`：车辆 add/update/setDefault/remove 与字段映射（licensePlateNumber→plate、consumeDate→buyDate、isDefault→def）正确；账本/充电/加油 add/update/remove 与中文类型↔code、unitPrice 两位小数、amount 两位小数映射正确；`getLedger/getCharge/getFuel` 查找与不存在返回 `NOT_FOUND_OR_FORBIDDEN`；`fetchAll` 25 条跨 2 页完整拉取且保持倒序；`refreshCars` 网络失败返回 `error=-1`、保留旧缓存、可重试恢复。
- 页面逻辑：`expense` 页 `query.type` 原始中文与 `encodeURIComponent` 中文均可解码预选；`profile` 页 `onChooseAvatar` 会调用 `saveFile`；`defCar` 在无默认车时回落第一辆（WX-12）。
- 已通过的真实联调契约：登录响应 `data.token/userId/nickname/avatarUrl/isNewUser`；车辆/消费保存返回 `data=1`；列表 `data.list/totalPage/totalSize`；`unitPrice=0` 序列化正常。

---

## 四、测试脚本 / 用例清单及运行方法

### 1. 后端测试（JUnit 5 + Spring Boot Test + MockMvc，真实 MySQL/Redis）

| 文件 | 用例数 | 覆盖 |
| --- | --- | --- |
| `car-service-api/src/test/java/com/huqing/icu/WeChatApiClientTest.java` | 10 | `WeChatApiClient.code2Session` 全部返回/异常分支（MockRestServiceServer，不启动 Spring） |
| `car-service-api/src/test/java/com/huqing/icu/AbstractApiIntegrationTest.java` | 基类 | MockMvc 请求/JSON 断言、登录取 token、车辆/消费辅助、`@AfterEach` 按 `test_qa_` 前缀清理 DB 与 Redis token |
| `car-service-api/src/test/java/com/huqing/icu/AuthUserIntegrationTest.java` | 14 | 登录各分支/并发/参数校验、鉴权拦截/续期/放行、用户资料 |
| `car-service-api/src/test/java/com/huqing/icu/UserCarInfoIntegrationTest.java` | 10 | 车辆 CRUD、唯一性、默认互斥、校验、分页、跨用户隔离 |
| `car-service-api/src/test/java/com/huqing/icu/CarExpenseRecordIntegrationTest.java` | 16 | 消费记录 CRUD/校验/分页/跨用户、carId 归属缺陷、统计汇总与类型占比、删车孤儿记录 |
| `car-service-api/src/test/resources/mockito-extensions/org.mockito.plugins.MockMaker` | 测试资源 | 内容 `mock-maker-subclass`，规避本机 JDK21 inline mockmaker 失败（仅测试资源，未改生产代码） |

运行命令（在 `O:/HQ/3.my_work/workspace/car-assistant` 下）：

```bash
mvn -pl car-service-api -am test \
  -Dtest='WeChatApiClientTest,AuthUserIntegrationTest,UserCarInfoIntegrationTest,CarExpenseRecordIntegrationTest' \
  -Dsurefire.failIfNoSpecifiedTests=false
```

实际结果：`Tests run: 50, Failures: 0, Errors: 0, Skipped: 0`（含 WeChatApiClientTest 10、AuthUserIntegrationTest 14、CarExpenseRecordIntegrationTest 16、UserCarInfoIntegrationTest 10），`BUILD SUCCESS`。

另：工程原有 `CarServiceApiApplicationTests` 单独运行结果为 `Tests run: 1, Errors: 1`（D-14，非本次新增用例）。

### 2. 小程序测试（Node harness，真实 utils/pages 代码 + 真实运行后端）

| 文件 | 用例数 | 说明 |
| --- | --- | --- |
| `doc/test/weixin-harness/wx-mock.js` | 基础库 | wx 全局 mock（storage/request/login/toast/modal/saveFile 等），request 按 Content-Type 仿真微信解析；`rawApi` 用于准备/清理数据 |
| `doc/test/weixin-harness/run-all.js` | 29（WX-01~WX-29） | 请求/登录契约、车辆 store、消费 store、分桶脏数据、分页、首页/统计、expense 页、profile 页、账号切换缓存、删车编辑 |
| `doc/test/weixin-harness/cap-test.js` | 1（WX-CAP-01） | 独立进程验证 fetchAll 100 页/2000 条截断（stub 分页） |
| `doc/test/weixin-harness/app-login-test.js` | 1（WX-APP-01） | 独立进程验证 `app.loginReady` 陈旧 rejected Promise |
| `doc/test/weixin-harness/run.py` | 编排 | 创建 2 个 `test_qa_node_*` 用户 + Redis token（校验可用），依次运行 3 个 Node 脚本，`finally` 清理测试用户/车辆/消费记录/测试 token |

运行命令（在 `O:/HQ/3.my_work/workspace/car-assistant` 下）：

```bash
python doc/test/weixin-harness/run.py
```

实际结果：
- `run-all.js`：`__SUMMARY__{"total":29,"passed":29,"failed":0}`
- `cap-test.js`：`__SUMMARY__{"total":1,"passed":1,"failed":0}`
- `app-login-test.js`：`__SUMMARY__{"total":1,"passed":1,"failed":0}`
- 测试用户及数据、测试 token 已清理；基线 user id=1 与 user_car_info id=1 未被修改。

### 3. 运行中服务的现场 curl 验证（节选）

```bash
# 无效 code 走真实微信接口 → 5020010
curl -s -X POST http://127.0.0.1:8040/car-service-api/api/user/login -H "Content-Type: application/json" -d '{"code":"test_qa_dummy_code_123"}'
# 无 token → 5020002
curl -s -i http://127.0.0.1:8040/car-service-api/api/user_car_info/query_default
# 字典接口 → 500（缺表）
curl -s -i "http://127.0.0.1:8040/car-service-api/api/biz_dict_item/query_by_dict_code?dictCode=charge_type"
```

---

## 五、未覆盖项与风险

1. **真机/微信开发者工具渲染与交互未覆盖**：无小程序 CLI/自动化渲染环境，WXML/WXSS 布局、分包、iOS/Android 差异、真机 `chooseAvatar`/`saveFile` 行为未验证；本测试以真实 utils/pages JS 逻辑 + wx mock + 真实后端覆盖业务逻辑。
2. **真实成功登录链路**：无法从微信获取真实 `wx.login` code，登录成功分支通过 Mock `WeChatApiClient` + 真实 MySQL/Redis 验证；失败分支（40029→5020010）已对运行中服务用真实微信接口验证。真实微信 `unionid` 返回、session_key 处理未在线上验证。
3. **并发与边界**：车辆名称/车牌唯一性仅应用层校验，DB 无唯一索引，高并发下存在重复写入窗口（未自动化压测）；统计 `parseDateRange` 对 `time="9999"` 会生成 `endDate="10000-01-01"`，按 varchar 字典序比较存在边界错误（代码推演，未构造数据验证，建议改用真实日期类型或参数化比较）。
4. **小程序缓存/多账号**：无退出登录入口，「切换账号」场景通过直接更换 storage 模拟，实际微信多账号切换缓存共享行为需真机确认（风险已在 D-12 记录）；页面长时间驻留/`onShow` 节流未测。
5. **未测模块**：车贷 `plan/repays`（本地存储）、`tips/about/index/loan` 页面、Knife4j 文档、Kafka/MinIO 等与用户诉求（登录/车辆/账单）无关的能力未覆盖。
6. **测试环境数据变化**：测试期间发现基线用户 id=1 新增车辆 id=2「小鹏G9L」与 2 条消费记录（充电 5.00、加油 66.00，创建时间 21:32~21:33），非本测试写入（本测试仅创建并清理 `test_qa_%` 数据），未做删除/修改；请主理人确认是否为联调/手工操作产生。
7. **修复建议归属**：D-01/D-04/D-07/D-08/D-09/D-10 → 后端（Alex/架构）；D-02/D-03/D-05/D-06/D-11/D-12/D-13 → 小程序；D-14 → 工程/测试基建。当前团队内仅主理人与 QA，建议由主理人转派对应开发修复后回归。
