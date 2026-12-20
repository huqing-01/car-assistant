// cap-test.js —— 独立验证 store.fetchAll 的分页拉全与安全上限（D-11 已修复，使用 stub 分页响应，不访问后端）
// WX-CAP-01：totalPage=150 时应拉满 150 页 / 3000 条（不再截断在 100 页 / 2000 条）
// WX-CAP-02：超过安全页数上限 MAX_FETCH_PAGES=1000 时抛 TOO_MANY_RECORDS（不再静默截断）
// WX-CAP-03：超过安全记录数上限 MAX_FETCH_RECORDS=20000 时抛 TOO_MANY_RECORDS
const path = require('path');
const { createWx, WEIXIN_ROOT } = require('./wx-mock');

const { wx, state } = createWx();
global.wx = wx;

const store = require(path.join(WEIXIN_ROOT, 'utils/store.js'));

const results = [];
let queryCalls = 0;
let stub = null;

function makeRecord(id) {
  return {
    id: id,
    userId: 2,
    carId: 1,
    date: '2026-12-18',
    amount: 1,
    type: 'other',
    chargeType: '',
    fuelType: '',
    unitPrice: 0,
    location: 'stub',
    remark: '',
    isDeleted: 0,
  };
}

state.interceptor = (opt) => {
  if (opt.url.indexOf('/api/car_expense_record/query_list') > -1 && stub) {
    queryCalls++;
    const pageIndex = (opt.data && opt.data.pageIndex) || 1;
    const list = [];
    for (let i = 0; i < stub.perPage; i++) {
      list.push(makeRecord(pageIndex * 100000 + i));
    }
    return {
      statusCode: 200,
      data: {
        code: 200,
        msg: 'success',
        data: { list: list, totalPage: stub.totalPage, totalSize: stub.totalSize },
      },
      header: { 'content-type': 'application/json' },
    };
  }
  return { statusCode: 500, data: 'unexpected request: ' + opt.url };
};

async function runCase(id, name, cfg, verify) {
  stub = cfg;
  queryCalls = 0;
  const logBefore = state.requestLog.length;
  try {
    const res = await store.refreshExpenses();
    const detail = verify(res);
    results.push({ id: id, name: name, status: 'PASS' });
    console.log('[PASS] ' + id + ' ' + name + ' | ' + detail);
  } catch (e) {
    results.push({ id: id, name: name, status: 'FAIL', detail: e && e.message });
    console.log('[FAIL] ' + id + ' ' + name + ' | ' + (e && e.message));
  }
}

function assert(cond, msg) {
  if (!cond) throw new Error(msg || '断言失败');
}
function eq(actual, expected, msg) {
  if (actual !== expected) {
    throw new Error((msg ? msg + ' ' : '') + '期望=' + JSON.stringify(expected) + '，实际=' + JSON.stringify(actual));
  }
}

(async () => {
  // WX-CAP-01：totalPage=150 → 拉满 150 页 / 3000 条
  await runCase('WX-CAP-01', 'fetchAll 按 totalPage 拉全：150 页 / 3000 条不截断', { totalPage: 150, totalSize: 3000, perPage: 20 }, (res) => {
    const ledger = store.listLedger().data;
    eq(res.error, null, '拉取应成功');
    eq(queryCalls, 150, '应请求 150 页');
    eq(ledger.length, 3000, '应加载全部 3000 条记录');
    eq(ledger[0].id, String(100000), '首条应来自第 1 页');
    eq(ledger[2999].id, String(150 * 100000 + 19), '末条应来自第 150 页（顺序保持）');
    return '分页请求=' + queryCalls + ' 次，实际加载=' + ledger.length + ' 条（totalSize=3000）';
  });

  // WX-CAP-02：totalPage=1001 → 达到 1000 页上限后明确报错（不静默截断）
  await runCase('WX-CAP-02', 'fetchAll 超过 MAX_FETCH_PAGES=1000 页上限抛 TOO_MANY_RECORDS', { totalPage: 1001, totalSize: 99999, perPage: 20 }, (res) => {
    eq(res.error, 'TOO_MANY_RECORDS', '应返回 TOO_MANY_RECORDS');
    assert(String(res.msg).indexOf('数据量过大') > -1, 'msg=' + res.msg);
    eq(res.data, null, '超限时不应返回部分数据');
    eq(queryCalls, 1000, '最多请求 1000 页即停止');
    return '请求 ' + queryCalls + ' 页后返回 error=' + res.error + ' msg=' + res.msg;
  });

  // WX-CAP-03：单页记录数很大导致 total > 20000 → 抛 TOO_MANY_RECORDS
  await runCase('WX-CAP-03', 'fetchAll 超过 MAX_FETCH_RECORDS=20000 条上限抛 TOO_MANY_RECORDS', { totalPage: 2, totalSize: 20002, perPage: 10001 }, (res) => {
    eq(res.error, 'TOO_MANY_RECORDS', '应返回 TOO_MANY_RECORDS');
    assert(String(res.msg).indexOf('数据量过大') > -1, 'msg=' + res.msg);
    eq(res.data, null, '超限时不应返回部分数据');
    eq(queryCalls, 2, '第 2 页累计超过 20000 条后立即停止');
    return '第 2 页累计 20002 条后返回 error=' + res.error;
  });

  const passed = results.filter((r) => r.status === 'PASS').length;
  const failed = results.length - passed;
  console.log('\n__SUMMARY__' + JSON.stringify({ total: results.length, passed: passed, failed: failed }));
  process.exit(failed > 0 ? 1 : 0);
})().catch((e) => {
  console.log('[FAIL] cap-test 运行异常: ' + (e && e.stack ? e.stack : e));
  console.log('\n__SUMMARY__' + JSON.stringify({ total: results.length + 1, passed: 0, failed: 1 }));
  process.exit(1);
});
