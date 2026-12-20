# -*- coding: utf-8 -*-
"""
小程序端自动化测试编排脚本（Python）：
1. 在 MySQL 创建 test_qa_node_* 测试用户，并在 Redis 写入可通过鉴权的 token；
2. 调用 Node 测试 harness（使用真实 utils/*.js + 真实运行中的后端）；
3. 无论成功失败，清理测试用户及其车辆/消费记录与测试 token（不触碰基线用户 id=1 的数据）。

运行：python run.py
"""
import json
import os
import socket
import subprocess
import sys
import uuid

try:
    sys.stdout.reconfigure(encoding="utf-8")
except Exception:
    pass

BASE_URL = "http://127.0.0.1:8040/car-service-api"
MYSQL = ["mysql", "-h127.0.0.1", "-uroot", "-padmin123", "-N", "-B", "car-assistant", "-e"]
REDIS_HOST, REDIS_PORT = "127.0.0.1", 6379
TOKEN_PREFIX = "app:user:token:"
HERE = os.path.dirname(os.path.abspath(__file__))
# 运行中后端的头像本地上传目录（相对进程工作目录，兼容从工程根目录或 car-service-api 目录启动）
ROOT_DIR = os.path.abspath(os.path.join(HERE, "..", "..", ".."))
AVATAR_DIRS = [
    os.path.join(ROOT_DIR, "car-service-api", "uploads", "avatar"),
    os.path.join(ROOT_DIR, "uploads", "avatar"),
]


def mysql(sql):
    out = subprocess.run(MYSQL + [sql], capture_output=True, text=True, encoding="utf-8")
    if out.returncode != 0:
        raise RuntimeError("mysql 执行失败: %s\n%s" % (sql, out.stderr))
    return out.stdout.strip()


class Redis:
    def __init__(self):
        self.sock = socket.create_connection((REDIS_HOST, REDIS_PORT), 5)
        self.f = self.sock.makefile("rb")

    def cmd(self, *args):
        buf = b"*%d\r\n" % len(args)
        for a in args:
            b = str(a).encode("utf-8")
            buf += b"$%d\r\n%s\r\n" % (len(b), b)
        self.sock.sendall(buf)
        return self._read()

    def _read(self):
        line = self.f.readline()
        t, rest = line[:1], line[1:-2]
        if t in (b"+", b"-"):
            return rest.decode("utf-8")
        if t == b":":
            return int(rest)
        if t == b"$":
            n = int(rest)
            if n < 0:
                return None
            data = self.f.read(n + 2)
            return data[:-2].decode("utf-8")
        if t == b"*":
            return [self._read() for _ in range(int(rest))]
        raise RuntimeError("未知 RESP 响应: %r" % line)

    def close(self):
        try:
            self.f.close()
            self.sock.close()
        except Exception:
            pass


def seed_user(redis, key, openid, nickname):
    mysql("DELETE FROM car_expense_record WHERE user_id IN (SELECT id FROM `user` WHERE openid = '%s')" % openid)
    mysql("DELETE FROM user_car_info WHERE user_id IN (SELECT id FROM `user` WHERE openid = '%s')" % openid)
    mysql("DELETE FROM `user` WHERE openid = '%s'" % openid)
    mysql(
        "INSERT INTO `user`(openid, unionid, nickname, avatar_url, status, is_deleted) "
        "VALUES('%s', '', '%s', '', 1, 0)" % (openid, nickname)
    )
    uid = int(mysql("SELECT id FROM `user` WHERE openid='%s'" % openid))
    token = uuid.uuid4().hex
    # 后端 RedisConfig 使用 Jackson 序列化，String 值在 Redis 中带双引号
    redis.cmd("SET", TOKEN_PREFIX + token, '"%d"' % uid, "EX", 3600)
    return {"id": uid, "token": token, "openid": openid}


def cleanup(redis, users):
    try:
        # 先按测试用户当前头像 URL 删除上传到后端本地目录的测试头像文件（D-05）
        try:
            urls = mysql("SELECT avatar_url FROM `user` WHERE openid LIKE 'test_qa_node_%'").splitlines()
            for url in urls:
                url = url.strip()
                if url.startswith("/uploads/avatar/"):
                    name = url.rsplit("/", 1)[-1]
                    if not name:
                        continue
                    for d in AVATAR_DIRS:
                        p = os.path.join(d, name)
                        if os.path.exists(p):
                            os.remove(p)
                            print("[cleanup] 删除测试上传头像文件: %s" % p)
        except Exception as e:
            print("[cleanup] 清理头像文件异常: %s" % e)

        ids = [str(u["id"]) for u in users]
        if ids:
            in_sql = ",".join(ids)
            mysql("DELETE FROM car_expense_record WHERE user_id IN (%s)" % in_sql)
            mysql("DELETE FROM user_car_info WHERE user_id IN (%s)" % in_sql)
            mysql("DELETE FROM `user` WHERE id IN (%s) AND openid LIKE 'test_qa_node_%%'" % in_sql)
        # 兜底按 openid 前缀清理
        mysql("DELETE FROM car_expense_record WHERE user_id IN (SELECT id FROM `user` WHERE openid LIKE 'test_qa_node_%')")
        mysql("DELETE FROM user_car_info WHERE user_id IN (SELECT id FROM `user` WHERE openid LIKE 'test_qa_node_%')")
        mysql("DELETE FROM `user` WHERE openid LIKE 'test_qa_node_%'")
        # 兜底清理字典测试数据
        mysql("DELETE FROM biz_dict_item WHERE dict_code LIKE 'test_qa_%'")
        mysql("DELETE FROM biz_dict WHERE dict_code LIKE 'test_qa_%'")
        # 清理 Redis 中本次/历史测试 openid 对应的 token：按 token 键值属于测试用户 id 清理（清理前记录 id）
        for u in users:
            redis.cmd("DEL", TOKEN_PREFIX + u["token"])
        # 扫描可能残留的、值为已删除测试用户 id 的 token（仅当 user 表已不存在该 id 且原属测试）；
        # 为安全起见这里不按值扫描，避免误删基线用户 id=1 的 token。
    except Exception as e:
        print("[cleanup] 清理异常: %s" % e)


def main():
    redis = Redis()
    users = []
    try:
        user_a = seed_user(redis, "a", "test_qa_node_a", "test_node_a")
        user_b = seed_user(redis, "b", "test_qa_node_b", "test_node_b")
        users = [user_a, user_b]

        # 快速自检：注入的 token 能被后端 /api/user/info 识别
        import urllib.request

        req = urllib.request.Request(BASE_URL + "/api/user/info", headers={"token": user_a["token"]})
        with urllib.request.urlopen(req, timeout=10) as resp:
            body = json.loads(resp.read().decode("utf-8"))
        if body.get("code") != 200 or body.get("data", {}).get("userId") != user_a["id"]:
            raise RuntimeError("注入 token 校验失败: %s" % body)

        env = dict(os.environ)
        env.update({
            "BASE_URL": BASE_URL,
            "TOKEN_A": user_a["token"],
            "USER_A": str(user_a["id"]),
            "TOKEN_B": user_b["token"],
            "USER_B": str(user_b["id"]),
        })

        # 1) 主 harness
        main_res = subprocess.run(["node", os.path.join(HERE, "run-all.js")], env=env, cwd=HERE,
                                  capture_output=True, text=True, encoding="utf-8")
        print(main_res.stdout)
        if main_res.stderr.strip():
            print("[node stderr]\n" + main_res.stderr.strip())
        # 2) 独立进程 harness：fetchAll 100页截断
        cap_res = subprocess.run(["node", os.path.join(HERE, "cap-test.js")], env=env, cwd=HERE,
                                 capture_output=True, text=True, encoding="utf-8")
        print(cap_res.stdout)
        if cap_res.stderr.strip():
            print("[node cap stderr]\n" + cap_res.stderr.strip())
        # 3) 独立进程 harness：app.loginReady 陈旧 rejected Promise
        app_res = subprocess.run(["node", os.path.join(HERE, "app-login-test.js")], env=env, cwd=HERE,
                                 capture_output=True, text=True, encoding="utf-8")
        print(app_res.stdout)
        if app_res.stderr.strip():
            print("[node app-login stderr]\n" + app_res.stderr.strip())

        code = max(main_res.returncode, cap_res.returncode, app_res.returncode)
        sys.exit(code)
    finally:
        cleanup(redis, users)
        redis.close()


if __name__ == "__main__":
    main()
