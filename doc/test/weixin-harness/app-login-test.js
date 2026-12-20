// app-login-test.js —— 独立验证 app.js + 真实 auth/request/store 的登录恢复链路（D-06 已修复）
// 场景：启动静默登录失败（loginReady 为 rejected Promise）→ 业务请求收到真实 5020002
//      → app.onLaunch 注入的 unauthorizedHandler 调 app.login() 静默重登成功
//      → globalData.user/loginReady 同步更新，app.waitLogin() resolve 最新用户
// 仅拦截 /api/user/login 的返回（控制失败/成功），其余请求（query_list 等）走真实运行中的后端。
const path = require('path');
const { createWx, WEIXIN_ROOT } = require('./wx-mock');

const { wx, storage, state } = createWx();
global.wx = wx;
global.getCurrentPages = () => [];

const TOKEN_A = process.env.TOKEN_A;
const USER_A = Number(process.env.USER_A);

let appConfig = null;
global.App = (cfg) => {
  appConfig = cfg;
};
global.getApp = () => appConfig;

// 加载真实 app.js（其内部 require 真实 utils/auth、request、store）
require(path.join(WEIXIN_ROOT, 'app.js'));
const auth = require(path.join(WEIXIN_ROOT, 'utils/auth.js'));
const store = require(path.join(WEIXIN_ROOT, 'utils/store.js'));

let loginMode = 'fail';
state.interceptor = (opt) => {
  if (opt.url.indexOf('/api/user/login') > -1) {
    if (loginMode === 'fail') {
      return {
        statusCode: 200,
        data: { state: { code: 5020010, msg: '微信登录凭证无效，请重新登录' } },
        header: { 'content-type': 'application/json' },
      };
    }
    return {
      statusCode: 200,
      data: {
        code: 200,
        msg: 'success',
        data: { token: TOKEN_A, userId: USER_A, nickname: 'test_node_a', avatarUrl: '', isNewUser: false },
      },
      header: { 'content-type': 'application/json' },
    };
  }
  return null; // 其它请求走真实后端
};

function flush(ms) {
  return new Promise((r) => setTimeout(r, ms || 20));
}

async function settle(p) {
  try {
    const value = await p;
    return { status: 'resolved', value: value };
  } catch (e) {
    return { status: 'rejected:' + (e && e.code), value: null };
  }
}

(async () => {
  let pass = false;
  let detail = '';
  try {
    if (!appConfig) throw new Error('未捕获 App 配置');
    if (!TOKEN_A || !USER_A) throw new Error('缺少 TOKEN_A / USER_A 环境变量（需通过 run.py 运行）');

    // 1) 启动静默登录失败：loginReady 为 rejected Promise
    appConfig.onLaunch();
    const initialPromise = appConfig.globalData.loginReady;
    const initialResult = await settle(initialPromise);
    if (initialResult.status !== 'rejected:5020010') {
      throw new Error('前置失败：首次启动登录应失败，实际=' + initialResult.status);
    }
    if (storage.get('cs.token')) throw new Error('前置失败：登录失败不应写入 token');
    const requestsBefore = state.requestLog.length;

    // 2) 恢复阶段：/api/user/login 返回成功；发起一个未带 token 的业务请求 → 真实后端返回 5020002
    loginMode = 'success';
    const res = await store.refreshCars();

    // 3) 校验：请求触发静默重登并重试成功
    if (res.error !== null || !Array.isArray(res.data)) {
      throw new Error('5020002 恢复后 refreshCars 应成功，实际=' + JSON.stringify(res));
    }
    const logs = state.requestLog.slice(requestsBefore);
    const seq = logs.map((l) => {
      const isLogin = l.url.indexOf('/api/user/login') > -1;
      const isCarList = l.url.indexOf('/api/user_car_info/query_list') > -1;
      const hasToken = !!(l.header && l.header.token);
      return (isLogin ? 'login' : isCarList ? 'query_list' : 'other') + (hasToken ? '(token)' : '(no-token)');
    });
    const expectedSeq = ['query_list(no-token)', 'login(no-token)', 'query_list(token)'];
    if (JSON.stringify(seq) !== JSON.stringify(expectedSeq)) {
      throw new Error('请求时序不符，期望=' + JSON.stringify(expectedSeq) + '，实际=' + JSON.stringify(seq));
    }

    // 4) 登录态与全局态同步：auth 缓存 / app.globalData.user / loginReady / waitLogin
    const cached = auth.getCachedUser();
    if (!cached || cached.userId !== USER_A) {
      throw new Error('本地缓存用户不符，实际=' + JSON.stringify(cached));
    }
    if (storage.get('cs.token') !== TOKEN_A) throw new Error('新 token 未写入本地');
    if (!appConfig.globalData.user || appConfig.globalData.user.userId !== USER_A) {
      throw new Error('globalData.user 未同步，实际=' + JSON.stringify(appConfig.globalData.user));
    }
    if (appConfig.globalData.loginReady === initialPromise) {
      throw new Error('globalData.loginReady 仍指向启动时旧的 rejected Promise');
    }
    const wait1 = await settle(appConfig.waitLogin());
    const wait2 = await settle(appConfig.waitLogin());
    if (wait1.status !== 'resolved' || !wait1.value || wait1.value.userId !== USER_A) {
      throw new Error('app.waitLogin() 应 resolve 最新用户，实际=' + JSON.stringify(wait1));
    }
    if (wait2.status !== 'resolved' || wait2.value.nickname !== 'test_node_a') {
      throw new Error('app.waitLogin() 二次调用应保持最新结果，实际=' + JSON.stringify(wait2));
    }

    pass = true;
    detail =
      '启动登录失败(' +
      initialResult.status +
      ') → 真实 5020002 → 时序 ' +
      seq.join(' -> ') +
      ' → waitLogin() resolved userId=' +
      wait1.value.userId +
      '，globalData.user 与 loginReady 均已同步最新用户';
    console.log('[PASS] WX-APP-01 app.loginReady 陈旧 Promise 修复验证 | ' + detail);
    await flush(30);
  } catch (e) {
    detail = e && e.message;
    console.log('[FAIL] WX-APP-01 app-login 运行异常: ' + (e && e.stack ? e.stack : e));
  }
  console.log('\n__SUMMARY__' + JSON.stringify({ total: 1, passed: pass ? 1 : 0, failed: pass ? 0 : 1 }));
  process.exit(pass ? 0 : 1);
})();
