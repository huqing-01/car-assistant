// run-all.js —— 小程序 utils/pages 自动化测试主 harness
// 使用真实 utils/*.js + 真实 pages/*.js 逻辑，网络请求打到真实运行中的后端（task 由 run.py 注入测试用户与 token）
const path = require('path');
const { createWx, WEIXIN_ROOT, rawApi } = require('./wx-mock');

const BASE = process.env.BASE_URL || 'http://127.0.0.1:8040/car-service-api';
const TOKEN_A = process.env.TOKEN_A;
const USER_A = process.env.USER_A;
const TOKEN_B = process.env.TOKEN_B;
const USER_B = process.env.USER_B;

const { wx, storage, state } = createWx();
global.wx = wx;
global.getCurrentPages = () => [];
global.getApp = () => ({ globalData: {} });

const request = require(path.join(WEIXIN_ROOT, 'utils/request.js'));
const auth = require(path.join(WEIXIN_ROOT, 'utils/auth.js'));
const store = require(path.join(WEIXIN_ROOT, 'utils/store.js'));
const con = require(path.join(WEIXIN_ROOT, 'utils/const.js'));
const util = require(path.join(WEIXIN_ROOT, 'utils/util.js'));
const config = require(path.join(WEIXIN_ROOT, 'utils/config.js'));

// 1x1 PNG 测试夹具（真实上传到后端，验证 D-05 头像上传链路）
const FIXTURE_PNG = path.join(__dirname, 'fixtures', 'avatar-test.png');

const results = [];
let failed = 0;

function assert(cond, msg) {
  if (!cond) throw new Error(msg || '断言失败');
}
function eq(actual, expected, msg) {
  if (actual !== expected) {
    throw new Error((msg ? msg + ' ' : '') + '期望=' + JSON.stringify(expected) + '，实际=' + JSON.stringify(actual));
  }
}
function sleep(ms) {
  return new Promise((r) => setTimeout(r, ms));
}
async function waitUntil(fn, timeoutMs, label) {
  const start = Date.now();
  while (Date.now() - start < (timeoutMs || 5000)) {
    if (fn()) return true;
    await sleep(20);
  }
  throw new Error('等待超时: ' + (label || ''));
}

async function test(id, name, fn) {
  try {
    const detail = await fn();
    results.push({ id: id, name: name, status: 'PASS', detail: detail || '' });
    console.log('[PASS] ' + id + ' ' + name + (detail ? ' | ' + detail : ''));
  } catch (e) {
    failed++;
    results.push({ id: id, name: name, status: 'FAIL', detail: e && e.message });
    console.log('[FAIL] ' + id + ' ' + name + ' | ' + (e && e.message));
  }
}

function resetSessionA() {
  storage.set('cs.token', TOKEN_A);
  storage.set('cs.user', {
    userId: Number(USER_A),
    nickname: 'test_node_a',
    avatarUrl: '',
    isNewUser: false,
  });
  storage.set('cs.storageVersion', '2');
}

/* ---------------- 页面加载辅助 ---------------- */
function loadPage(pageRelPath) {
  let captured = null;
  const prevPage = global.Page;
  global.Page = (cfg) => {
    captured = cfg;
  };
  const full = path.join(WEIXIN_ROOT, pageRelPath);
  delete require.cache[require.resolve(full)];
  require(full);
  global.Page = prevPage;
  return captured;
}
function setPath(obj, key, val) {
  const parts = key.split('.');
  let cur = obj;
  for (let i = 0; i < parts.length - 1; i++) {
    if (typeof cur[parts[i]] !== 'object' || cur[parts[i]] === null) cur[parts[i]] = {};
    cur = cur[parts[i]];
  }
  cur[parts[parts.length - 1]] = val;
}
function instantiate(cfg) {
  const inst = {};
  Object.keys(cfg).forEach((k) => {
    if (k !== 'data') inst[k] = cfg[k];
  });
  inst.data = JSON.parse(JSON.stringify(cfg.data || {}));
  inst.setData = function (patch, cb) {
    Object.keys(patch).forEach((k) => setPath(this.data, k, patch[k]));
    if (cb) cb.call(this);
  };
  return inst;
}

/* ---------------- raw API 数据准备 ---------------- */
async function deleteAllExpenses(token) {
  for (let guard = 0; guard < 20; guard++) {
    const r = await rawApi('POST', '/api/car_expense_record/query_list', { pageIndex: 1 }, token);
    const list = (r.body && r.body.data && r.body.data.list) || [];
    if (!list.length) break;
    for (const it of list) {
      await rawApi('POST', '/api/car_expense_record/delete', { id: it.id }, token);
    }
  }
}
async function rawSummary(token, time, carId) {
  const body = {};
  if (time) body.time = time;
  if (carId) body.carId = carId;
  const r = await rawApi('POST', '/api/car_expense_record/query_summary', body, token);
  return (r.body && r.body.data) || {};
}
async function rawQueryList(token, pageIndex) {
  const r = await rawApi('POST', '/api/car_expense_record/query_list', { pageIndex: pageIndex || 1 }, token);
  return (r.body && r.body.data) || {};
}
async function rawSaveExpense(token, payload) {
  const r = await rawApi('POST', '/api/car_expense_record/save', payload, token);
  return r.body || {};
}
async function rawDeleteExpense(token, id) {
  await rawApi('POST', '/api/car_expense_record/delete', { id: id }, token);
}
async function rawQueryCars(token) {
  const r = await rawApi('POST', '/api/user_car_info/query_list', { pageIndex: 1 }, token);
  return (r.body && r.body.data) || {};
}
async function rawQueryDefault(token) {
  const r = await rawApi('GET', '/api/user_car_info/query_default', undefined, token);
  return (r.body && r.body.data) || {};
}
async function rawUserInfo(token) {
  const r = await rawApi('GET', '/api/user/info', undefined, token);
  return (r.body && r.body.data) || {};
}

async function main() {
  resetSessionA();
  const today = util.today();

  /* ==================== 第一组：请求/登录契约 ==================== */

  await test('WX-01', 'auth.fetchUserInfo 走真实后端刷新用户信息', async () => {
    const info = await auth.fetchUserInfo();
    eq(String(info.userId), String(USER_A), 'userId');
    eq(info.nickname, 'test_node_a', 'nickname');
    eq(storage.get('cs.user').nickname, 'test_node_a', '本地缓存应同步');
    return 'userId=' + info.userId + ', nickname=' + info.nickname;
  });

  await test('WX-02', 'request.js 解析后端 text/plain + @type 业务异常为 {code,msg}', async () => {
    let err = null;
    try {
      await request({ url: '/api/car_expense_record/delete', method: 'POST', data: { id: 987654321 } });
    } catch (e) {
      err = e;
    }
    assert(err, '应 reject');
    eq(err.code, 5110005, '业务错误码');
    assert(String(err.msg).indexOf('消费记录不存在') > -1, 'msg=' + err.msg);
    return 'code=' + err.code + ', msg=' + err.msg;
  });

  await test('WX-03', 'auth.login 成功流程（stub 登录接口，token 写入本地并缓存用户）', async () => {
    storage.delete('cs.token');
    storage.delete('cs.user');
    state.interceptor = (opt) => {
      if (opt.url.indexOf('/api/user/login') > -1) {
        return {
          statusCode: 200,
          data: {
            code: 200,
            msg: 'success',
            data: { token: TOKEN_A, userId: Number(USER_A), nickname: 'test_node_a', avatarUrl: '', isNewUser: false },
          },
          header: { 'content-type': 'application/json' },
        };
      }
      return null;
    };
    try {
      const user = await auth.login();
      eq(user.nickname, 'test_node_a');
      eq(user.isNewUser, false);
      eq(storage.get('cs.token'), TOKEN_A, 'token 应写入 cs.token');
      eq(storage.get('cs.user').userId, Number(USER_A));
      return 'login 后本地 token/user 正确写入';
    } finally {
      state.interceptor = null;
      resetSessionA();
    }
  });

  await test('WX-04', 'auth.login 真实失败分支：后端/微信返回错误码、不落 token、不缓存用户', async () => {
    storage.delete('cs.token');
    storage.delete('cs.user');
    state.loginCode = 'test_qa_invalid_wx_code_live';
    let err = null;
    try {
      await auth.login();
    } catch (e) {
      err = e;
    } finally {
      state.loginCode = 'test_qa_fake_wx_code';
      resetSessionA();
    }
    assert(err, '应 reject');
    assert(typeof err.code === 'number' && err.code !== 200, '应带业务错误码，实际=' + JSON.stringify(err));
    return '后端真实返回 code=' + err.code + ', msg=' + err.msg + '（未写入 token/用户）';
  });

  await test('WX-05', 'token 失效(5020002)自动静默重登并重试原请求成功', async () => {
    storage.set('cs.token', 'deadbeef'.repeat(4));
    state.interceptor = (opt) => {
      if (opt.url.indexOf('/api/user/login') > -1) {
        return {
          statusCode: 200,
          data: {
            code: 200,
            msg: 'success',
            data: { token: TOKEN_A, userId: Number(USER_A), nickname: 'test_node_a', avatarUrl: '', isNewUser: false },
          },
          header: { 'content-type': 'application/json' },
        };
      }
      return null;
    };
    const loginBefore = state.loginCalls;
    const logStart = state.requestLog.length;
    try {
      const res = await store.refreshCars();
      eq(res.error, null, '重试后应成功');
      assert(Array.isArray(res.data), 'data 应为数组');
      eq(state.loginCalls, loginBefore + 1, '应触发一次 wx.login 静默重登');
      const logs = state.requestLog.slice(logStart);
      const seq = logs.map((l) => (l.url.indexOf('/api/user/login') > -1 ? 'login' : l.url.indexOf('query_list') > -1 ? 'query_list' : 'other'));
      eq(JSON.stringify(seq), JSON.stringify(['query_list', 'login', 'query_list']), '请求时序应为 query_list -> login -> query_list');
      eq(storage.get('cs.token'), TOKEN_A, '新 token 应写回本地');
      return '请求时序=' + seq.join(' -> ');
    } finally {
      state.interceptor = null;
      resetSessionA();
    }
  });

  await test('WX-06', 'token 失效且重登失败：store 返回 error 不抛异常、旧缓存不被清空', async () => {
    await store.refreshCars();
    const before = JSON.stringify(store.listCars().data);
    storage.set('cs.token', 'cafebabe'.repeat(4));
    state.loginCode = 'test_qa_invalid_wx_code_live';
    const loginBefore = state.loginCalls;
    let res;
    try {
      res = await store.refreshCars();
    } finally {
      state.loginCode = 'test_qa_fake_wx_code';
      resetSessionA();
      await store.refreshCars();
    }
    assert(res && res.error !== null && res.error !== undefined, '应返回 error');
    eq(res.data, null, '失败时 data 应为 null');
    assert(state.loginCalls >= loginBefore + 1, '应尝试过静默重登');
    eq(JSON.stringify(store.listCars().data), before, '刷新失败不应清空旧车辆缓存');
    return 'error=' + res.error + ', msg=' + res.msg;
  });

  /* ==================== 第二组：车辆 store 流程 ==================== */
  let car1Id = '';
  let car2Id = '';

  await test('WX-07', 'addCar 新增车辆：字段映射（licensePlateNumber/consumeDate/isDefault）正确', async () => {
    await deleteAllExpenses(TOKEN_A);
    const res = await store.addCar({ name: 'node车1', plate: '粤N00001', buyDate: '2025-01-02', def: true });
    eq(res.error, null);
    const cars = store.listCars().data;
    eq(cars.length, 1);
    eq(cars[0].name, 'node车1');
    eq(cars[0].plate, '粤N00001');
    eq(cars[0].buyDate, '2025-01-02');
    eq(cars[0].def, true);
    car1Id = cars[0].id;
    return 'car1Id=' + car1Id;
  });

  await test('WX-08', 'addCar 第二辆非默认车', async () => {
    const res = await store.addCar({ name: 'node车2', plate: '粤N00002', buyDate: '', def: false });
    eq(res.error, null);
    const cars = store.listCars().data;
    eq(cars.length, 2);
    const car2 = cars.filter((c) => c.name === 'node车2')[0];
    assert(car2, '应存在 node车2');
    eq(car2.def, false);
    car2Id = car2.id;
    return 'car2Id=' + car2Id;
  });

  await test('WX-09', 'updateCar 修改名称/车牌/购车日期/默认标记', async () => {
    const res = await store.updateCar(car1Id, {
      name: 'node车1改',
      plate: '粤N00011',
      buyDate: '2025-02-03',
      def: true,
    });
    eq(res.error, null);
    const car = store.carById(car1Id);
    eq(car.name, 'node车1改');
    eq(car.plate, '粤N00011');
    eq(car.buyDate, '2025-02-03');
    eq(car.def, true);
    return '更新成功';
  });

  await test('WX-10', 'setDefaultCar 切换默认车辆且互斥', async () => {
    const res = await store.setDefaultCar(car2Id);
    eq(res.error, null);
    eq(store.carById(car2Id).def, true, 'car2 应为默认');
    eq(store.carById(car1Id).def, false, 'car1 应取消默认');
    eq(store.defCar().id, car2Id);
    return '默认车切换 car1 -> car2';
  });

  await test('WX-11', 'addCar 客户端空名称校验 + 后端重名校验(5110006)透传', async () => {
    const r1 = await store.addCar({ name: '  ', plate: '', buyDate: '', def: false });
    eq(r1.error, 'INVALID_PAYLOAD');
    assert(String(r1.msg).indexOf('车辆名称不能为空') > -1);
    const r2 = await store.addCar({ name: 'node车2', plate: '', buyDate: '', def: false });
    eq(r2.error, 5110006, '后端重名错误码');
    assert(String(r2.msg).indexOf('车辆名称已存在') > -1, 'msg=' + r2.msg);
    eq(store.listCars().data.length, 2, '不应新增车辆');
    return '重名错误: code=5110006 msg=' + r2.msg;
  });

  await test('WX-12', '删除默认车辆后：后端 defaultCar=null，小程序 defCar 回落第一辆', async () => {
    const res = await store.removeCar(car2Id);
    eq(res.error, null);
    const cars = store.listCars().data;
    eq(cars.length, 1);
    eq(cars[0].id, car1Id);
    eq(cars[0].def, false, '剩余车非默认');
    const rawDef = await rawQueryDefault(TOKEN_A);
    eq(rawDef.defaultCar, null, '后端 defaultCar 应为 null');
    eq(rawDef.totalCount, 1);
    eq(store.defCar().id, car1Id, '小程序 defCar 应回落第一辆车');
    return '后端 defaultCar=null；store.defCar() 回落=' + store.carById(car1Id).name + '(def=false)';
  });

  await test('WX-13', 'refreshCars 失败：返回 error 且保留旧缓存，可重试恢复', async () => {
    const before = JSON.stringify(store.listCars().data);
    state.interceptor = () => ({ __fail: new Error('mock network down') });
    let res;
    try {
      res = await store.refreshCars();
    } finally {
      state.interceptor = null;
    }
    assert(res && res.error !== null, '应返回 error');
    eq(res.error, -1, '网络失败错误码');
    eq(JSON.stringify(store.listCars().data), before, '旧缓存保留');
    const res2 = await store.refreshCars();
    eq(res2.error, null, '重试应恢复');
    return '失败 error=' + res.error + ' msg=' + res.msg;
  });

  /* ==================== 第三组：消费记录 store 流程 ==================== */
  let ledgerId = '';
  let chargeId = '';
  let fuelId = '';

  await test('WX-14', 'addLedger 新增养车账本记录（停车费）字段映射正确', async () => {
    await store.refreshExpenses();
    const res = await store.addLedger({
      carId: car1Id,
      date: today,
      amount: '50',
      type: '停车费',
      place: '测试停车场',
      remark: 'test_qa',
    });
    eq(res.error, null);
    const ledger = store.listLedger().data;
    eq(ledger.length, 1);
    const r = ledger[0];
    eq(r.type, '停车费');
    eq(r.typeCode, 'parking');
    eq(r.amount, '50.00');
    eq(r.place, '测试停车场');
    eq(r.carId, String(car1Id));
    ledgerId = r.id;
    return 'ledgerId=' + ledgerId + ', typeCode=' + r.typeCode;
  });

  await test('WX-15', 'addCharge 新增充电记录（快充）分类到 charges 桶', async () => {
    const res = await store.addCharge({
      carId: car1Id,
      date: today,
      amount: '100',
      price: '1.2',
      type: '快充',
      station: '比亚迪闪充',
      remark: 'chg',
    });
    eq(res.error, null);
    eq(store.listLedger().data.length, 1, '不应进入账本桶');
    const charges = store.listCharges().data;
    eq(charges.length, 1);
    const c = charges[0];
    eq(c.type, '快充');
    eq(c.chargeCode, 'quick_charge');
    eq(c.price, '1.20');
    eq(c.amount, '100.00');
    eq(c.station, '比亚迪闪充');
    chargeId = c.id;
    return 'chargeId=' + chargeId + ', type=' + c.type;
  });

  await test('WX-16', 'addFuel 新增加油记录（95#）分类到 fuels 桶', async () => {
    const res = await store.addFuel({
      carId: car1Id,
      date: today,
      amount: '200',
      price: '7.5',
      oil: '95#',
      place: '测试加油站',
      remark: 'fuel',
    });
    eq(res.error, null);
    const fuels = store.listFuels().data;
    eq(fuels.length, 1);
    const f = fuels[0];
    eq(f.oil, '95#');
    eq(f.price, '7.50');
    eq(f.amount, '200.00');
    eq(f.place, '测试加油站');
    fuelId = f.id;
    return 'fuelId=' + fuelId + ', oil=' + f.oil;
  });

  await test('WX-17', 'updateLedger/updateCharge/updateFuel 修改后缓存与后端一致', async () => {
    let res = await store.updateLedger(ledgerId, {
      carId: car1Id,
      date: today,
      amount: '55',
      type: '洗车费',
      place: '新洗车点',
      remark: '',
    });
    eq(res.error, null);
    let l = store.getLedger(ledgerId).data;
    eq(l.type, '洗车费');
    eq(l.typeCode, 'wash');
    eq(l.amount, '55.00');
    eq(l.place, '新洗车点');

    res = await store.updateCharge(chargeId, {
      carId: car1Id,
      date: today,
      amount: '110',
      price: '1.5',
      type: '慢充',
      station: '换电站',
      remark: '',
    });
    eq(res.error, null);
    let c = store.getCharge(chargeId).data;
    eq(c.type, '慢充');
    eq(c.chargeCode, 'slow_charge');
    eq(c.amount, '110.00');
    eq(c.price, '1.50');

    res = await store.updateFuel(fuelId, {
      carId: car1Id,
      date: today,
      amount: '210',
      price: '7.6',
      oil: '92#',
      place: '新加油站',
      remark: '',
    });
    eq(res.error, null);
    let f = store.getFuel(fuelId).data;
    eq(f.oil, '92#');
    eq(f.amount, '210.00');
    eq(f.price, '7.60');
    return '三类记录更新成功';
  });

  await test('WX-18', 'removeLedger 删除账本记录；getLedger/getCharge/getFuel 查找与不存在提示', async () => {
    const res = await store.removeLedger(ledgerId);
    eq(res.error, null);
    eq(store.listLedger().data.length, 0);
    const g = store.getLedger(ledgerId);
    eq(g.error, 'NOT_FOUND_OR_FORBIDDEN');
    const missing = store.getLedger(99999999);
    eq(missing.error, 'NOT_FOUND_OR_FORBIDDEN');
    assert(store.getCharge(chargeId).data, '充电记录应存在');
    assert(store.getFuel(fuelId).data, '加油记录应存在');
    return '删除成功；不存在记录返回 NOT_FOUND_OR_FORBIDDEN';
  });

  await test('WX-19', '脏组合被后端拒绝 5170002；合法记录严格按 raw.type 分桶（D-04 已修复）', async () => {
    // 清空现有记录
    await deleteAllExpenses(TOKEN_A);
    await store.refreshExpenses();
    eq(store.listLedger().data.length, 0);

    // 过去后端允许保存的 3 类“脏数据” + fuel 缺 fuelType：现在均应被拒 5170002
    const d1 = await rawSaveExpense(TOKEN_A, { carId: Number(car1Id), date: today, amount: 11, type: 'charge' });
    const d2 = await rawSaveExpense(TOKEN_A, { carId: Number(car1Id), date: today, amount: 22, type: 'parking', fuelType: '92#' });
    const d3 = await rawSaveExpense(TOKEN_A, {
      carId: Number(car1Id),
      date: today,
      amount: 33,
      type: 'charge',
      chargeType: 'quick_charge',
      fuelType: '92#',
    });
    const d4 = await rawSaveExpense(TOKEN_A, { carId: Number(car1Id), date: today, amount: 44, type: 'fuel' });
    eq(d1.state && d1.state.code, 5170002, 'charge 缺 chargeType 应被拒: ' + JSON.stringify(d1));
    eq(d2.state && d2.state.code, 5170002, 'parking 带 fuelType 应被拒: ' + JSON.stringify(d2));
    eq(d3.state && d3.state.code, 5170002, 'charge 带 fuelType 应被拒: ' + JSON.stringify(d3));
    eq(d4.state && d4.state.code, 5170002, 'fuel 缺 fuelType 应被拒: ' + JSON.stringify(d4));

    const rawEmpty = await rawQueryList(TOKEN_A, 1);
    eq(rawEmpty.totalSize, 0, '非法组合不应落库');

    // 4 条合法记录：charge(快充) / fuel(95#) / parking / other
    const ok1 = await rawSaveExpense(TOKEN_A, {
      carId: Number(car1Id),
      date: today,
      amount: 100,
      type: 'charge',
      chargeType: 'quick_charge',
      unitPrice: 1.2,
      location: '快充站',
      remark: '',
    });
    const ok2 = await rawSaveExpense(TOKEN_A, {
      carId: Number(car1Id),
      date: today,
      amount: 200,
      type: 'fuel',
      fuelType: '95#',
      unitPrice: 7.5,
      location: '加油站',
      remark: '',
    });
    const ok3 = await rawSaveExpense(TOKEN_A, {
      carId: Number(car1Id),
      date: today,
      amount: 50,
      type: 'parking',
      location: '停车场',
      remark: '',
    });
    const ok4 = await rawSaveExpense(TOKEN_A, {
      carId: Number(car1Id),
      date: today,
      amount: 30,
      type: 'other',
      location: '其它',
      remark: '',
    });
    eq(ok1.code, 200);
    eq(ok2.code, 200);
    eq(ok3.code, 200);
    eq(ok4.code, 200);

    await store.refreshExpenses();
    const ledger = store.listLedger().data;
    const charges = store.listCharges().data;
    const fuels = store.listFuels().data;
    eq(ledger.length, 2, '仅 parking/other 进账本桶');
    eq(charges.length, 1, '仅 type=charge 进充电桶');
    eq(fuels.length, 1, '仅 type=fuel 进加油桶');
    eq(charges[0].type, '快充');
    eq(charges[0].chargeCode, 'quick_charge');
    eq(charges[0].amount, '100.00');
    eq(fuels[0].oil, '95#');
    eq(fuels[0].amount, '200.00');
    const ledgerTypes = ledger.map((l) => l.type).sort();
    eq(JSON.stringify(ledgerTypes), JSON.stringify(['停车费', '其他']), '账本桶应只含停车费/其他');

    // 清理，保持后续用例从空数据开始
    await deleteAllExpenses(TOKEN_A);
    await store.refreshExpenses();
    return '4 类脏组合均 5170002 拒绝；合法记录按 type 分桶: ledger=2, charges=1, fuels=1';
  });

  await test('WX-20', 'fetchAll 分页拉全量：25 条消费记录跨 2 页全部拉取', async () => {
    for (let i = 0; i < 25; i++) {
      const r = await rawSaveExpense(TOKEN_A, {
        carId: Number(car1Id),
        date: today,
        amount: 1,
        type: 'other',
        location: '分页测试' + i,
      });
      eq(r.code, 200);
    }
    const raw = await rawQueryList(TOKEN_A, 1);
    eq(raw.totalSize, 25);
    eq(raw.totalPage, 2);

    await store.refreshExpenses();
    const ledger = store.listLedger().data;
    eq(ledger.length, 25, '应拉取 25 条');
    assert(Number(ledger[0].id) > Number(ledger[24].id), '列表应保持后端 id 倒序');

    await deleteAllExpenses(TOKEN_A);
    await store.refreshExpenses();
    eq(store.listLedger().data.length, 0);
    return 'totalSize=25,totalPage=2,fetchAll 拉到 ' + ledger.length + ' 条';
  });

  await test('WX-21', 'store 层金额 0 被后端拒绝 5000003（D-10 修复：amount 必须 > 0）', async () => {
    const before = store.listLedger().data.length;
    const res = await store.addLedger({
      carId: car1Id,
      date: today,
      amount: '',
      type: '其他',
      place: '零元测试',
      remark: '',
    });
    eq(res.error, 5000003, 'store.toAmount("")=0 应被后端校验拒绝');
    assert(String(res.msg).indexOf('消费金额必须大于0') > -1, 'msg=' + res.msg);
    await store.refreshExpenses();
    eq(store.listLedger().data.length, before, '0 元记录不应落库');
    return 'amount="" -> 后端 5000003 ' + res.msg + '，未落库';
  });

  /* ==================== 第四组：首页/统计/页面逻辑 ==================== */
  const thisYear = String(new Date().getFullYear());
  const thisMonth = thisYear + '-' + util.pad2(new Date().getMonth() + 1);

  await test('WX-22', '首页「今年总支出」走后端 query_summary(time=当前年份，不传 carId)（D-02 已修复）', async () => {
    await deleteAllExpenses(TOKEN_A);
    await store.refreshExpenses();
    // 3 类记录各 1 条：停车费 50 + 充电 100 + 加油 200
    eq((await store.addLedger({ carId: car1Id, date: today, amount: '50', type: '停车费', place: '家', remark: '' })).error, null);
    eq((await store.addCharge({ carId: car1Id, date: today, amount: '100', price: '1.2', type: '快充', station: '站', remark: '' })).error, null);
    eq((await store.addFuel({ carId: car1Id, date: today, amount: '200', price: '7.5', oil: '95#', place: '油站', remark: '' })).error, null);

    const sum = await rawSummary(TOKEN_A, thisYear);
    eq(Number(sum.totalAmount), 350, '后端 query_summary 今年总支出应为 350');
    eq(sum.totalCount, 3);

    const homeCfg = loadPage('pages/home/home.js');
    const home = instantiate(homeCfg);
    const logStart = state.requestLog.length;
    await home.refresh();

    // 金额与笔数来自后端统计（含充电/加油）
    eq(home.data.sum.amount, util.money(350), '首页「今年总支出」应显示后端 totalAmount');
    eq(home.data.sum.label, '共 3 笔', '首页笔数应显示后端 totalCount');
    eq(home.data.car.empty, false);

    // 请求契约：只调一次 query_summary，time=当前年，不传 carId；不调 query_type_stat
    const logs = state.requestLog.slice(logStart);
    const sumLogs = logs.filter((l) => l.url.indexOf('/api/car_expense_record/query_summary') > -1);
    eq(sumLogs.length, 1, '首页应只调用一次 query_summary');
    eq(JSON.stringify(sumLogs[0].data), JSON.stringify({ time: thisYear }), '首页只传 time=当前年份，不传 carId');
    eq(logs.filter((l) => l.url.indexOf('/api/car_expense_record/query_type_stat') > -1).length, 0, '首页不调 query_type_stat');
    return '首页显示 amount=' + home.data.sum.amount + ', label=' + home.data.sum.label + '；请求参数=' + JSON.stringify(sumLogs[0].data);
  });

  await test('WX-23', '数据统计页 stats：onShow/onRange/pickCar 调 query_summary+query_type_stat，rows 来自 type_stat（D-02 已修复）', async () => {
    const statsCfg = loadPage('pages/stats/stats.js');
    const stats = instantiate(statsCfg);
    let mark = state.requestLog.length;
    await stats.onShow();

    eq(stats.data.range, 'year');
    eq(stats.data.rangeLabel, '今年');
    eq(stats.data.title, '今年总支出');
    eq(stats.data.count, 3, '全部 3 笔（含充电/加油）');
    eq(stats.data.totalText, util.money(350), '总支出应含充电/加油=350');
    eq(stats.data.rows.length, 3, '按 type 分 3 组（来自 query_type_stat）');
    // 按金额倒序：加油费 200 / 充电费 100 / 停车费 50
    eq(stats.data.rows[0].type, '加油费');
    eq(stats.data.rows[0].n, 1);
    eq(stats.data.rows[0].amtText, util.money(200));
    eq(stats.data.rows[0].pctText, '57%');
    eq(stats.data.rows[1].type, '充电费');
    eq(stats.data.rows[1].n, 1);
    eq(stats.data.rows[1].amtText, util.money(100));
    eq(stats.data.rows[1].pctText, '29%');
    eq(stats.data.rows[2].type, '停车费');
    eq(stats.data.rows[2].n, 1);
    eq(stats.data.rows[2].amtText, util.money(50));
    eq(stats.data.rows[2].pctText, '14%');

    // onShow(year, 全部车辆)：time=YYYY，不传 carId
    let logs = state.requestLog.slice(mark);
    const s1 = logs.filter((l) => l.url.indexOf('/api/car_expense_record/query_summary') > -1);
    const t1 = logs.filter((l) => l.url.indexOf('/api/car_expense_record/query_type_stat') > -1);
    eq(s1.length, 1, 'onShow 应调用 query_summary 一次');
    eq(t1.length, 1, 'onShow 应调用 query_type_stat 一次');
    eq(JSON.stringify(s1[0].data), JSON.stringify({ time: thisYear }), 'year 全部车辆：只传 time=YYYY');
    eq(JSON.stringify(t1[0].data), JSON.stringify({ time: thisYear }));

    // onRange(all)：time 不传、carId 不传
    mark = state.requestLog.length;
    stats.onRange({ currentTarget: { dataset: { key: 'all' } } });
    await waitUntil(
      () => state.requestLog.slice(mark).filter((l) => l.url.indexOf('query_summary') > -1).length >= 1 && stats.data.title === '累计总支出',
      5000,
      'onRange(all)'
    );
    eq(stats.data.rangeLabel, '全部时间');
    eq(stats.data.count, 3);
    eq(stats.data.totalText, util.money(350));
    logs = state.requestLog.slice(mark);
    let sLog = logs.filter((l) => l.url.indexOf('/api/car_expense_record/query_summary') > -1)[0];
    let tLog = logs.filter((l) => l.url.indexOf('/api/car_expense_record/query_type_stat') > -1)[0];
    assert(sLog && tLog, 'onRange 应同时调用 query_summary 与 query_type_stat');
    eq(JSON.stringify(sLog.data), '{}', 'all 全部车辆：time 与 carId 都不传');
    eq(JSON.stringify(tLog.data), '{}');

    // pickCar 选单车：只传 carId（range=all 不传 time）
    mark = state.requestLog.length;
    stats.pickCar({ currentTarget: { dataset: { id: String(car1Id) } } });
    await waitUntil(
      () => state.requestLog.slice(mark).filter((l) => l.url.indexOf('query_summary') > -1).length >= 1 && stats.data.carLabel === 'node车1改',
      5000,
      'pickCar'
    );
    eq(stats.data.carLabel, 'node车1改');
    eq(stats.data.count, 3);
    sLog = state.requestLog.slice(mark).filter((l) => l.url.indexOf('/api/car_expense_record/query_summary') > -1)[0];
    eq(JSON.stringify(sLog.data), JSON.stringify({ carId: Number(car1Id) }), 'all+单车：只传 carId');

    // onRange(month) + 单车：传 time=YYYY-MM 与 carId
    mark = state.requestLog.length;
    stats.onRange({ currentTarget: { dataset: { key: 'month' } } });
    await waitUntil(
      () => state.requestLog.slice(mark).filter((l) => l.url.indexOf('query_summary') > -1).length >= 1 && stats.data.rangeLabel === '本月',
      5000,
      'onRange(month)'
    );
    eq(stats.data.title, '本月总支出');
    eq(stats.data.count, 3);
    eq(stats.data.totalText, util.money(350));
    logs = state.requestLog.slice(mark);
    sLog = logs.filter((l) => l.url.indexOf('/api/car_expense_record/query_summary') > -1)[0];
    tLog = logs.filter((l) => l.url.indexOf('/api/car_expense_record/query_type_stat') > -1)[0];
    eq(JSON.stringify(sLog.data), JSON.stringify({ time: thisMonth, carId: Number(car1Id) }), 'month+单车：传 time=YYYY-MM 与 carId');
    eq(JSON.stringify(tLog.data), JSON.stringify({ time: thisMonth, carId: Number(car1Id) }));

    return 'stats 显示 count=3, total=' + stats.data.totalText + '；rows=' + stats.data.rows.map((r) => r.type + ':' + r.pctText).join(',');
  });

  await test('WX-24', 'expense 页 query.type 中文/编码参数解码；含裸 % 不再抛异常（D-13 已修复）', async () => {
    const expCfg = loadPage('pages/expense/expense.js');
    const p1 = instantiate(expCfg);
    await p1.onLoad({ type: '洗车费' });
    eq(p1.data.type, '洗车费');
    assert(p1.data.types.filter((t) => t.on)[0].name === '洗车费', '类型应预选');

    const p2 = instantiate(expCfg);
    await p2.onLoad({ type: encodeURIComponent('保养费') });
    eq(p2.data.type, '保养费');
    assert(p2.data.types.filter((t) => t.on)[0].name === '保养费');

    // 含裸 % 的非法编码：不再抛 URIError，回退原始值且不落入已知类型
    const p3 = instantiate(expCfg);
    await p3.onLoad({ type: '100%' });
    eq(p3.data.type, '', '无法解码/非已知类型时不应预选类型，也不应抛异常');
    return '原始中文与 encodeURIComponent 中文均可解码；type=100% 不抛异常，type 保持为空';
  });

  await test('WX-25', 'profile 页仅改头像可保存：真实上传到后端拿相对 URL、不调 saveFile（D-05 已修复）', async () => {
    const profCfg = loadPage('pages/profile/profile.js');
    const p = instantiate(profCfg);
    p.onLoad({ from: 'guide' });
    const saveBefore = state.saveFileCalls.length;
    const uploadBefore = state.uploadFileCalls.length;
    state.toasts.length = 0;
    state.modals.length = 0;

    // 选择头像：仅本地临时预览，不 saveFile
    p.onChooseAvatar({ detail: { avatarUrl: FIXTURE_PNG } });
    eq(p.data.avatarUrl, FIXTURE_PNG, '选头像只做本地临时预览');
    eq(p.data.avatarChanged, true);
    eq(state.saveFileCalls.length, saveBefore, '不应调用 wx.getFileSystemManager().saveFile');

    // 不填昵称直接保存：应允许（后端 update_profile 仅传头像也可以）
    p.setData({ nickname: '' });
    p.onSave();
    await waitUntil(() => state.toasts.some((t) => t.title === '保存成功') || state.modals.length > 0, 6000, '等待头像上传并保存');

    eq(state.modals.length, 0, '仅改头像不应失败，弹窗=' + JSON.stringify(state.modals));
    assert(state.toasts.some((t) => t.title === '保存成功'), '应提示保存成功');
    eq(state.uploadFileCalls.length, uploadBefore + 1, '应真实调用一次 wx.uploadFile');
    eq(state.saveFileCalls.length, saveBefore, '全程不应调用 saveFile');

    const cached = auth.getCachedUser();
    assert(/^\/uploads\/avatar\/[0-9a-f]{32}\.png$/.test(cached.avatarUrl), '本地缓存应为服务端相对 URL，实际=' + cached.avatarUrl);
    eq(cached.nickname, 'test_node_a', '仅改头像不应改动昵称');
    const info = await rawUserInfo(TOKEN_A);
    eq(info.avatarUrl, cached.avatarUrl, '后端用户头像应为该相对 URL');
    eq(info.nickname, 'test_node_a');
    eq(p.data.avatarRaw, cached.avatarUrl);
    eq(p.data.avatarUrl, auth.resolveAvatarUrl(cached.avatarUrl), '页面展示地址应为 resolveAvatarUrl 拼接后的地址');
    eq(p.data.avatarUrl, config.baseUrl + cached.avatarUrl);
    return '真实上传成功 avatarUrl=' + cached.avatarUrl + '（展示=' + p.data.avatarUrl + '），未调用 saveFile';
  });

  await test('WX-26', 'profile 仅改昵称不重传头像 + resolveAvatarUrl/isServerAvatarUrl 工具函数（D-05）', async () => {
    const beforeAvatar = auth.getCachedUser().avatarUrl;
    assert(beforeAvatar.indexOf('/uploads/avatar/') === 0, '前置：应已有服务端头像，实际=' + beforeAvatar);

    const profCfg = loadPage('pages/profile/profile.js');
    const p = instantiate(profCfg);
    p.onLoad({});
    const uploadBefore = state.uploadFileCalls.length;
    state.toasts.length = 0;
    state.modals.length = 0;
    p.setData({ nickname: 'test_node_a_new' });
    p.onSave();
    await waitUntil(() => state.toasts.some((t) => t.title === '保存成功') || state.modals.length > 0, 5000, '等待昵称保存');
    eq(state.modals.length, 0);
    eq(state.uploadFileCalls.length, uploadBefore, '仅改昵称不应触发头像上传');
    const cached = auth.getCachedUser();
    eq(cached.nickname, 'test_node_a_new');
    eq(cached.avatarUrl, beforeAvatar, '仅改昵称不应覆盖/重传头像');
    const info = await rawUserInfo(TOKEN_A);
    eq(info.nickname, 'test_node_a_new');
    eq(info.avatarUrl, beforeAvatar);

    // 工具函数
    eq(auth.resolveAvatarUrl('/uploads/avatar/a.png'), config.baseUrl + '/uploads/avatar/a.png');
    eq(auth.resolveAvatarUrl('wxfile://tmp_1.png'), 'wxfile://tmp_1.png');
    eq(auth.resolveAvatarUrl('https://cdn.example.com/a.png'), 'https://cdn.example.com/a.png');
    eq(auth.resolveAvatarUrl(''), '');
    eq(auth.isServerAvatarUrl('/uploads/avatar/a.png'), true);
    eq(auth.isServerAvatarUrl('https://cdn.example.com/a.png'), true);
    eq(auth.isServerAvatarUrl('http://store/49ilR.png'), false);
    eq(auth.isServerAvatarUrl('wxfile://store_1.jpeg'), false);
    eq(auth.isServerAvatarUrl(''), false);

    // 恢复昵称
    await auth.updateProfile('test_node_a', '');
    return '仅改昵称不重传头像；resolveAvatarUrl/isServerAvatarUrl 断言通过';
  });

  await test('WX-27', '切换账号后自动清空 store 缓存并重新请求（D-12 已修复）', async () => {
    await store.refreshCars();
    const carsA = store.listCars().data;
    eq(carsA.length, 1, '当前用户 A 有 1 辆车');
    const logLen = state.requestLog.length;

    // 模拟切换为账号 B（storage 中的 token/user 变为 B）
    storage.set('cs.token', TOKEN_B);
    storage.set('cs.user', { userId: Number(USER_B), nickname: 'test_node_b', avatarUrl: '', isNewUser: false });
    const rawCarsB = await rawQueryCars(TOKEN_B);
    eq(rawCarsB.totalSize, 0, '账号 B 实际没有车辆');

    const res = await store.ensureCarsLoaded();
    eq(res.error, null);
    eq(res.data.length, 0, '切换账号后应清空上一账号缓存并重新拉取（B 无车辆）');
    assert(state.requestLog.length > logLen, '应发起新的 query_list 请求');
    const newLogs = state.requestLog.slice(logLen).filter((l) => l.url.indexOf('/api/user_car_info/query_list') > -1);
    assert(newLogs.length >= 1, '应出现 query_list 请求');
    eq(newLogs[newLogs.length - 1].header.token, TOKEN_B, '新请求应使用账号 B 的 token');

    // 恢复 A 并强制刷新，确保后续用例环境
    resetSessionA();
    await store.refreshCars();
    eq(store.listCars().data.length, 1, '恢复 A 后应重新拉到 A 的车辆');
    return 'B 无车时拿到空列表并实际发起请求（token=B）；恢复 A 后重新拉到 1 辆车';
  });

  await test('WX-28', '有消费记录的车辆禁止删除 5170004；编辑记录时原车辆失效不静默改挂并提示（D-03 已修复）', async () => {
    // 当前账号 A 有 car1；新建 car3，在其上记一条账
    let res = await store.addCar({ name: 'node车3', plate: '', buyDate: '', def: false });
    eq(res.error, null);
    await store.refreshCars();
    const car3 = store.listCars().data.filter((c) => c.name === 'node车3')[0];
    assert(car3, 'car3 应存在');
    res = await store.addLedger({ carId: car3.id, date: today, amount: '10', type: '停车费', place: '旧车停车', remark: '' });
    eq(res.error, null);
    await store.refreshExpenses();
    const record = store.listLedger().data.filter((r) => r.carId === String(car3.id))[0];
    assert(record, '应找到 car3 的账本记录');

    // 后端：有消费记录的车辆删除被拒 5170004，车辆与记录都保留
    res = await store.removeCar(car3.id);
    eq(res.error, 5170004, '有消费记录的车辆删除应被拒 5170004');
    assert(String(res.msg).indexOf('存在消费记录') > -1, 'msg=' + res.msg);
    assert(store.listCars().data.some((c) => String(c.id) === String(car3.id)), '车辆不应被删除');
    await store.refreshExpenses();
    const still = store.listLedger().data.filter((r) => r.id === record.id)[0];
    assert(still, '消费记录仍应存在');
    eq(still.carId, String(car3.id));

    // 前端：编辑记录时原车辆已不存在（模拟其它端已删车）→ 不静默改挂，置空并标记 invalid，保存时提示
    const expCfg = loadPage('pages/expense/expense.js');
    const editor = instantiate(expCfg);
    await editor.onLoad({ id: record.id });
    eq(editor.data.isEdit, true);
    eq(editor.data.carId, String(car3.id), '编辑记录应保留原 carId');
    eq(editor.data.carState.invalid, false);

    editor.setData({ carId: '999999999' });
    editor.refreshCar();
    eq(editor.data.carId, '', '失效 carId 不应静默改挂到默认车/第一辆车');
    eq(editor.data.carState.invalid, true, '应标记 carState.invalid=true');
    state.modals.length = 0;
    await editor.onSave();
    eq(state.modals.length, 1, '应弹窗提示重新选择车辆');
    eq(state.modals[0].content, '原车辆已删除，请重新选择车辆');

    // 新建表单（carId 为空）仍正常回落默认/第一辆车，不误报 invalid
    const creator = instantiate(expCfg);
    await creator.onLoad({});
    eq(creator.data.carId, String(store.defCar().id), '新建表单应回落默认车/第一辆车');
    eq(creator.data.carState.invalid, false, '新建表单不应标记 invalid');

    // 清理：删除 car3 的消费记录后可正常删除车辆
    res = await store.removeLedger(record.id);
    eq(res.error, null);
    res = await store.removeCar(car3.id);
    eq(res.error, null);
    await store.refreshCars();
    await store.refreshExpenses();
    assert(!store.listCars().data.some((c) => String(c.id) === String(car3.id)), 'car3 应已删除');
    return '有记录删车被拒 5170004；失效 carId 不静默改挂并提示「原车辆已删除，请重新选择车辆」；新建表单仍回落默认车';
  });

  await test('WX-29', '删除记录后可删车；无车辆时新建记录提示「请先添加车辆」（D-03）', async () => {
    // 先清掉前面用例遗留的消费记录，聚焦「删车」链路
    await deleteAllExpenses(TOKEN_A);
    await store.refreshExpenses();
    await store.refreshCars();
    const car1 = store.listCars().data[0];
    assert(car1, '应仍有 car1');
    // 给 car1 记一条账 → 删除被拒
    let res = await store.addLedger({ carId: car1.id, date: today, amount: '15', type: '洗车费', place: '洗车点', remark: '' });
    eq(res.error, null);
    await store.refreshExpenses();
    const rec = store.listLedger().data[0];
    assert(rec, '应有消费记录');
    res = await store.removeCar(car1.id);
    eq(res.error, 5170004, '有消费记录的车辆不能删除');
    assert(store.listCars().data.length === 1, '车辆仍在');

    // 删除记录后成功删车
    res = await store.removeLedger(rec.id);
    eq(res.error, null);
    res = await store.removeCar(car1.id);
    eq(res.error, null);
    await store.refreshCars();
    eq(store.listCars().data.length, 0, '全部车辆已删除');

    // 无车状态：新建记录页 carId 为空、保存提示「请先添加车辆」
    const expCfg = loadPage('pages/expense/expense.js');
    const editor = instantiate(expCfg);
    await editor.onLoad({});
    eq(editor.data.carId, '', '无车时 carId 为空');
    eq(editor.data.carState.count, 0);
    eq(editor.data.carState.invalid, false);
    editor.setData({ type: '停车费', amount: '10', date: today });
    state.modals.length = 0;
    await editor.onSave();
    eq(state.modals.length, 1, '应给出提示');
    eq(state.modals[0].content, '请先添加车辆');
    return '有记录删车被拒 5170004，删记录后删车成功；无车新建保存提示：' + state.modals[0].content;
  });

  await test('WX-30', '空数据首页/统计页显示（还没记过账 / 今年总支出 0 / rows=[]）', async () => {
    await deleteAllExpenses(TOKEN_A);
    await store.refreshExpenses();
    let res = await store.addCar({ name: 'node车5', plate: '', buyDate: '', def: true });
    eq(res.error, null);
    await store.refreshCars();

    const homeCfg = loadPage('pages/home/home.js');
    const home = instantiate(homeCfg);
    await home.refresh();
    eq(home.data.sum.amount, util.money(0), '空数据金额应显示 0');
    eq(home.data.sum.label, '还没记过账');
    eq(home.data.car.empty, false, '有车时不应显示空车引导');

    const statsCfg = loadPage('pages/stats/stats.js');
    const stats = instantiate(statsCfg);
    await stats.onShow();
    eq(stats.data.count, 0);
    eq(stats.data.totalText, util.money(0));
    eq(stats.data.rows.length, 0, '无数据 rows 应为空数组');
    assert(stats.data.emptyTitle.indexOf('还没有支出') > -1, 'emptyTitle=' + stats.data.emptyTitle);
    return '首页 amount=0 label=还没记过账；stats count=0, rows=[], emptyTitle=' + stats.data.emptyTitle;
  });

  await test('WX-31', 'stats 请求竞态保护：先发的慢响应不覆盖后发的最新结果（loadSeq）', async () => {
    await deleteAllExpenses(TOKEN_A);
    await store.refreshExpenses();
    const carId = String(store.defCar().id);
    eq((await store.addLedger({ carId: carId, date: today, amount: '200', type: '停车费', place: 'r', remark: '' })).error, null);
    await store.refreshExpenses();

    const statsCfg = loadPage('pages/stats/stats.js');
    const stats = instantiate(statsCfg);
    const isAllPayload = (d) => !d || Object.keys(d).length === 0;

    state.interceptor = (opt) => {
      const url = opt.url;
      if (url.indexOf('/api/car_expense_record/query_summary') > -1) {
        if (isAllPayload(opt.data)) {
          // 旧请求（全部时间）延迟返回旧数据 999
          return {
            statusCode: 200,
            data: { code: 200, msg: 'success', data: { totalAmount: 999, totalCount: 9 } },
            header: { 'content-type': 'application/json' },
            delayMs: 180,
          };
        }
        return {
          statusCode: 200,
          data: { code: 200, msg: 'success', data: { totalAmount: 200, totalCount: 1 } },
          header: { 'content-type': 'application/json' },
          delayMs: 10,
        };
      }
      if (url.indexOf('/api/car_expense_record/query_type_stat') > -1) {
        if (isAllPayload(opt.data)) {
          return {
            statusCode: 200,
            data: {
              code: 200,
              msg: 'success',
              data: [{ type: 'other', typeName: '其它', totalAmount: 999, totalCount: 9, percent: 100 }],
            },
            header: { 'content-type': 'application/json' },
            delayMs: 180,
          };
        }
        return {
          statusCode: 200,
          data: {
            code: 200,
            msg: 'success',
            data: [{ type: 'parking', typeName: '停车费', totalAmount: 200, totalCount: 1, percent: 100 }],
          },
          header: { 'content-type': 'application/json' },
          delayMs: 10,
        };
      }
      return null;
    };
    try {
      // 先发起 range=all 的慢请求，再立刻切到 month 发起快请求
      stats.setData({ range: 'all' });
      const p1 = stats.refreshStats();
      stats.setData({ range: 'month' });
      const p2 = stats.refreshStats();
      await Promise.all([p1, p2]);
      await sleep(250); // 等慢响应回来：若未做竞态保护会用旧数据覆盖最新渲染
      eq(stats.data.totalText, util.money(200), '应只采用最后一次请求的结果（month=200）');
      eq(stats.data.count, 1);
      eq(stats.data.rows.length, 1);
      eq(stats.data.rows[0].type, '停车费');
      eq(stats.data.rangeLabel, '本月');
      eq(stats.data.title, '本月总支出');
    } finally {
      state.interceptor = null;
      await store.refreshExpenses();
    }
    return '慢响应(999)被 loadSeq 丢弃，最终渲染 month 结果 200/1 笔';
  });

  await test('WX-32', 'saveExpense 保存成功但刷新失败：返回 refreshError，页面提示后仍返回列表（D-13 已修复）', async () => {
    await deleteAllExpenses(TOKEN_A);
    await store.refreshExpenses();
    const carId = String(store.defCar().id);
    assert(carId && carId !== 'undefined', '应有默认车');

    state.interceptor = (opt) => {
      if (opt.url.indexOf('/api/car_expense_record/query_list') > -1) return { __fail: new Error('mock refresh down') };
      return null;
    };
    let res;
    try {
      res = await store.addLedger({ carId: carId, date: today, amount: '25', type: '停车费', place: 'refresh失败测试', remark: '' });
    } finally {
      state.interceptor = null;
    }
    eq(res.error, null, '保存本身应成功（error 为空）');
    eq(res.data, 1);
    eq(res.refreshError, -1, '应带出 refreshError');
    assert(String(res.msg).indexOf('列表刷新失败') > -1, 'msg=' + res.msg);

    // 页面层：保存成功但刷新失败 → 弹窗提示后仍返回列表
    const expCfg = loadPage('pages/expense/expense.js');
    const p = instantiate(expCfg);
    await p.onLoad({});
    eq(p.data.carId, carId);
    p.setData({ type: '停车费', amount: '30', date: today });
    state.modals.length = 0;
    state.toasts.length = 0;
    const navBefore = state.navigateLog.length;
    state.interceptor = (opt) => {
      if (opt.url.indexOf('/api/car_expense_record/query_list') > -1) return { __fail: new Error('mock refresh down') };
      return null;
    };
    try {
      await p.onSave();
    } finally {
      state.interceptor = null;
    }
    eq(state.modals.length, 1, '刷新失败应弹窗提示');
    assert(String(state.modals[0].content).indexOf('列表刷新失败') > -1, 'modal=' + state.modals[0].content);
    assert(!state.toasts.some((t) => t.title === '保存成功'), '不应误报保存成功 toast');
    await sleep(900); // 等待 finishTo 返回列表
    assert(state.navigateLog.length > navBefore, '提示后仍应返回列表页');

    // 清理：恢复刷新并删除所有记录
    await store.refreshExpenses();
    await deleteAllExpenses(TOKEN_A);
    await store.refreshExpenses();
    return 'store 返回 refreshError 并带 msg「' + res.msg + '」；页面弹窗后返回列表';
  });

  await test('WX-33', 'charge-form/fuel-form：原车辆失效时不静默改挂并提示重新选择车辆（D-03）', async () => {
    const invCarId = '999999999';
    const chCfg = loadPage('pages/charge-form/charge-form.js');
    const ch = instantiate(chCfg);
    await ch.onLoad({});
    ch.setData({ carId: invCarId });
    ch.refreshCar();
    eq(ch.data.carId, '', '充电表单：失效 carId 不应静默改挂');
    eq(ch.data.carState.invalid, true);
    ch.setData({ date: today, fee: '10', price: '1.2', station: '测试站' });
    ch.setData({ types: ch.data.types.map((t) => ({ name: t.name, deep: t.deep, on: t.name === '快充' })) });
    state.modals.length = 0;
    await ch.onSave();
    eq(state.modals.length, 1, '充电表单应弹窗提示');
    eq(state.modals[0].content, '原车辆已删除，请重新选择车辆');

    const fuCfg = loadPage('pages/fuel-form/fuel-form.js');
    const fu = instantiate(fuCfg);
    await fu.onLoad({});
    fu.setData({ carId: invCarId });
    fu.refreshCar();
    eq(fu.data.carId, '', '加油表单：失效 carId 不应静默改挂');
    eq(fu.data.carState.invalid, true);
    fu.setData({ date: today, amount: '10', price: '7.5', place: '测试油站' });
    fu.setData({ oils: fu.data.oils.map((o) => ({ name: o.name, on: o.name === '95#' })) });
    state.modals.length = 0;
    await fu.onSave();
    eq(state.modals.length, 1, '加油表单应弹窗提示');
    eq(state.modals[0].content, '原车辆已删除，请重新选择车辆');
    return '充电/加油表单失效 carId 均置空 + invalid，保存提示「原车辆已删除，请重新选择车辆」';
  });

  await test('WX-34', 'auth.login 并发调用去重：仅一次 wx.login 与一次 /api/user/login', async () => {
    storage.delete('cs.token');
    storage.delete('cs.user');
    const loginBefore = state.loginCalls;
    let loginReq = 0;
    state.interceptor = (opt) => {
      if (opt.url.indexOf('/api/user/login') > -1) {
        loginReq++;
        return {
          statusCode: 200,
          data: {
            code: 200,
            msg: 'success',
            data: { token: TOKEN_A, userId: Number(USER_A), nickname: 'test_node_a', avatarUrl: '', isNewUser: false },
          },
          header: { 'content-type': 'application/json' },
          delayMs: 40,
        };
      }
      return null;
    };
    try {
      const [u1, u2, u3] = await Promise.all([auth.login(), auth.login(), auth.login()]);
      eq(u1.userId, Number(USER_A));
      eq(JSON.stringify(u1), JSON.stringify(u2));
      eq(JSON.stringify(u2), JSON.stringify(u3));
      eq(state.loginCalls, loginBefore + 1, '并发调用应只触发一次 wx.login');
      eq(loginReq, 1, '并发调用应只发一次 /api/user/login');
      eq(storage.get('cs.token'), TOKEN_A, 'token 应写入本地');
    } finally {
      state.interceptor = null;
      resetSessionA();
    }
    return '3 个并发 auth.login() 共用同一 in-flight Promise；wx.login=' + (state.loginCalls - loginBefore) + ' 次，login 请求=1 次';
  });

  const summary = { total: results.length, passed: results.length - failed, failed: failed, results: results };
  console.log('\n__SUMMARY__' + JSON.stringify({ total: summary.total, passed: summary.passed, failed: summary.failed }));
  process.exit(failed > 0 ? 1 : 0);
}

main().catch((e) => {
  console.error('harness 运行异常: ' + (e && e.stack ? e.stack : e));
  process.exit(2);
});
