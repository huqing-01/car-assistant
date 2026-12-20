package com.huqing.icu.util;

import com.huqing.common.utils.RedisUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * @Description 登录 token 管理：token 存 Redis（token -> userId），带过期时间并支持滑动续期
 * @Author huqing
 * @Date 2026/12/17 23:15
 **/
@Component
public class UserTokenManager {

    /**
     * 登录 token 在 Redis 中的 key 前缀
     */
    private static final String TOKEN_KEY_PREFIX = "app:user:token:";

    /**
     * token 有效期：7 天（秒），每次请求通过 renew 重置过期时间
     */
    public static final long TOKEN_EXPIRE_SECONDS = 7L * 24 * 60 * 60;

    private final RedisUtils redisUtils;

    public UserTokenManager(RedisUtils redisUtils) {
        this.redisUtils = redisUtils;
    }

    /**
     * 生成登录 token 并写入 Redis
     *
     * @param userId 用户ID
     * @return 登录 token（32位uuid，不含短横线）
     */
    public String createToken(Long userId) {
        String token = UUID.randomUUID().toString().replace("-", "");
        redisUtils.set(buildKey(token), String.valueOf(userId), TOKEN_EXPIRE_SECONDS);
        return token;
    }

    /**
     * 根据 token 获取用户ID，token 不存在或已过期返回 null
     *
     * @param token 登录 token
     * @return 用户ID
     */
    public Long getUserId(String token) {
        if (StringUtils.isBlank(token)) {
            return null;
        }
        Object value = redisUtils.get(buildKey(token));
        if (value == null || StringUtils.isBlank(value.toString())) {
            return null;
        }
        try {
            return Long.valueOf(value.toString().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 滑动续期：重置 token 过期时间
     *
     * @param token 登录 token
     */
    public void renew(String token) {
        if (StringUtils.isBlank(token)) {
            return;
        }
        redisUtils.expire(buildKey(token), TOKEN_EXPIRE_SECONDS);
    }

    private String buildKey(String token) {
        return TOKEN_KEY_PREFIX + token;
    }
}
