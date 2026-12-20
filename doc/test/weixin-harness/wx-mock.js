// wx-mock.js —— 微信小程序全局 wx 对象的轻量 mock（Node 环境）
// 网络请求转发到真实运行中的后端；支持按用例临时拦截请求。
const http = require('http');
const https = require('https');
const fs = require('fs');
const { URL } = require('url');
const path = require('path');

// 从 doc/test/weixin-harness 定位到同级的小程序工程
const WEIXIN_ROOT = path.resolve(__dirname, '../../../../car-assistant-weixin');
const DEFAULT_BASE = 'http://127.0.0.1:8040/car-service-api';

function createWx() {
  const storage = new Map();
  const state = {
    requestLog: [],
    toasts: [],
    modals: [],
    loginCalls: 0,
    saveFileCalls: [],
    uploadFileCalls: [],
    navigateLog: [],
    interceptor: null, // (opt) => null | { statusCode, data, header?, delayMs? } | { __fail: Error }
    loginCode: 'test_qa_fake_wx_code',
  };

  const wx = {
    getStorageSync(k) {
      return storage.has(k) ? storage.get(k) : '';
    },
    setStorageSync(k, v) {
      storage.set(k, v);
    },
    removeStorageSync(k) {
      storage.delete(k);
    },
    clearStorageSync() {
      storage.clear();
    },
    getAccountInfoSync() {
      return { miniProgram: { envVersion: 'develop', appId: 'wx_test' } };
    },
    getWindowInfo() {
      return { statusBarHeight: 20 };
    },
    getSystemInfoSync() {
      return { statusBarHeight: 20 };
    },
    login(o) {
      state.loginCalls++;
      const code = state.loginCode;
      setTimeout(() => {
        if (code) {
          o.success && o.success({ code: code });
        } else {
          o.fail && o.fail({ errMsg: 'login:fail' });
        }
      }, 0);
    },
    request(opt) {
      state.requestLog.push({
        url: opt.url,
        method: (opt.method || 'GET').toUpperCase(),
        data: opt.data,
        header: opt.header,
      });
      if (state.interceptor) {
        let r;
        try {
          r = state.interceptor(opt);
        } catch (e) {
          r = { __fail: e };
        }
        if (r && r.__fail) {
          setTimeout(() => opt.fail && opt.fail({ errMsg: 'request:fail', err: r.__fail }), 0);
          return;
        }
        if (r) {
          setTimeout(
            () => opt.success && opt.success({ statusCode: r.statusCode || 200, data: r.data, header: r.header || {} }),
            r.delayMs || 0
          );
          return;
        }
      }
      realRequest(opt, opt.success, opt.fail);
    },
    /**
     * 真实 multipart/form-data 上传（转发到运行中的后端）：
     * 微信 wx.uploadFile 的成功回调 res.data 为字符串，这里保持一致
     */
    uploadFile(opt) {
      state.uploadFileCalls.push({
        url: opt.url,
        filePath: opt.filePath,
        name: opt.name,
        header: opt.header,
      });
      let fileBuf;
      try {
        fileBuf = fs.readFileSync(opt.filePath);
      } catch (e) {
        setTimeout(() => opt.fail && opt.fail({ errMsg: 'uploadFile:fail file not found' }), 0);
        return;
      }
      const u = new URL(opt.url);
      const lib = u.protocol === 'https:' ? https : http;
      const fieldName = opt.name || 'file';
      const fileName = path.basename(opt.filePath);
      const ext = path.extname(fileName).toLowerCase();
      const ctMap = {
        '.png': 'image/png',
        '.jpg': 'image/jpeg',
        '.jpeg': 'image/jpeg',
        '.webp': 'image/webp',
        '.txt': 'text/plain',
      };
      const contentType = ctMap[ext] || 'application/octet-stream';
      const boundary = '----qaUploadBoundary' + Date.now() + Math.floor(Math.random() * 1000);
      const head = Buffer.from(
        '--' + boundary + '\r\n' +
          'Content-Disposition: form-data; name="' + fieldName + '"; filename="' + fileName + '"\r\n' +
          'Content-Type: ' + contentType + '\r\n\r\n',
        'utf8'
      );
      const tail = Buffer.from('\r\n--' + boundary + '--\r\n', 'utf8');
      const body = Buffer.concat([head, fileBuf, tail]);
      const headers = Object.assign(
        {
          'Content-Type': 'multipart/form-data; boundary=' + boundary,
          'Content-Length': body.length,
        },
        opt.header || {}
      );
      const req = lib.request(
        {
          hostname: u.hostname,
          port: u.port,
          path: u.pathname + u.search,
          method: 'POST',
          headers: headers,
        },
        (res) => {
          let raw = '';
          res.setEncoding('utf8');
          res.on('data', (c) => (raw += c));
          res.on('end', () => {
            setTimeout(
              () =>
                opt.success &&
                opt.success({ statusCode: res.statusCode, data: raw, header: res.headers }),
              0
            );
          });
        }
      );
      req.on('error', (e) => setTimeout(() => opt.fail && opt.fail({ errMsg: 'uploadFile:fail ' + e.message }), 0));
      req.setTimeout(opt.timeout || 15000, () => req.destroy(new Error('timeout')));
      req.write(body);
      req.end();
    },
    showToast(o) {
      state.toasts.push(o);
    },
    showModal(o) {
      state.modals.push(o);
    },
    navigateTo(o) {
      state.navigateLog.push({ type: 'navigateTo', url: o && o.url });
    },
    navigateBack() {
      state.navigateLog.push({ type: 'navigateBack' });
    },
    redirectTo(o) {
      state.navigateLog.push({ type: 'redirectTo', url: o && o.url });
    },
    reLaunch(o) {
      state.navigateLog.push({ type: 'reLaunch', url: o && o.url });
    },
    getFileSystemManager() {
      return {
        saveFile(o) {
          state.saveFileCalls.push(o.tempFilePath);
          setTimeout(
            () =>
              o.success &&
              o.success({ savedFilePath: 'wxfile://store_test_qa_saved_avatar_' + state.saveFileCalls.length + '.jpeg' }),
            0
          );
        },
      };
    },
  };

  return { wx, storage, state };
}

/**
 * 真实 HTTP 请求并仿照微信 wx.request 的 data 解析规则：
 * Content-Type 含 json 时返回对象，否则返回原始字符串（后端业务异常以 text/plain 返回 JSON 字符串，可验证 request.js 的字符串解析逻辑）
 */
function realRequest(opt, success, fail) {
  const u = new URL(opt.url);
  const lib = u.protocol === 'https:' ? https : http;
  const method = (opt.method || 'GET').toUpperCase();
  const headers = Object.assign({}, opt.header || {});
  let payload = null;
  if (method !== 'GET' && opt.data !== undefined) {
    payload = typeof opt.data === 'string' ? opt.data : JSON.stringify(opt.data);
    headers['Content-Length'] = Buffer.byteLength(payload);
  }
  const req = lib.request(
    {
      hostname: u.hostname,
      port: u.port,
      path: u.pathname + u.search,
      method: method,
      headers: headers,
    },
    (res) => {
      let raw = '';
      res.setEncoding('utf8');
      res.on('data', (c) => {
        raw += c;
      });
      res.on('end', () => {
        const ct = String(res.headers['content-type'] || '');
        let data = raw;
        if (ct.indexOf('json') > -1) {
          try {
            data = JSON.parse(raw);
          } catch (e) {
            data = raw;
          }
        }
        success && success({ statusCode: res.statusCode, data: data, header: res.headers });
      });
    }
  );
  req.on('error', (e) => fail && fail({ errMsg: 'request:fail ' + e.message }));
  req.setTimeout(opt.timeout || 15000, () => req.destroy(new Error('timeout')));
  if (payload) req.write(payload);
  req.end();
}

/** 不经过全局 wx 的原始 API 调用（用于准备/清理测试数据，避免污染 requestLog） */
function rawApi(method, urlPath, data, token) {
  return new Promise((resolve, reject) => {
    const header = { 'Content-Type': 'application/json' };
    if (token) header.token = token;
    const opt = {
      url: (process.env.BASE_URL || DEFAULT_BASE) + urlPath,
      method: method,
      data: data,
      header: header,
      timeout: 15000,
    };
    // 临时包装 retry：realRequest 对 GET 不写 body
    const u = new URL(opt.url);
    const lib = u.protocol === 'https:' ? https : http;
    const m = method.toUpperCase();
    const headers = Object.assign({}, header);
    let payload = null;
    if (m !== 'GET' && data !== undefined) {
      payload = JSON.stringify(data);
      headers['Content-Length'] = Buffer.byteLength(payload);
    }
    const req = lib.request(
      { hostname: u.hostname, port: u.port, path: u.pathname + u.search, method: m, headers: headers },
      (res) => {
        let raw = '';
        res.setEncoding('utf8');
        res.on('data', (c) => (raw += c));
        res.on('end', () => {
          let body = raw;
          try {
            body = JSON.parse(raw);
          } catch (e) {
            /* 保留字符串 */
          }
          resolve({ status: res.statusCode, body: body });
        });
      }
    );
    req.on('error', reject);
    req.setTimeout(15000, () => req.destroy(new Error('timeout')));
    if (payload) req.write(payload);
    req.end();
  });
}

module.exports = { createWx, WEIXIN_ROOT, DEFAULT_BASE, rawApi };
