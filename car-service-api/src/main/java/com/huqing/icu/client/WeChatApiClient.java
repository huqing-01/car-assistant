package com.huqing.icu.client;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.exceptions.BusinessException;
import com.huqing.icu.config.WeChatMiniappProperties;
import com.huqing.icu.model.dto.WeChatSessionDto;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * @Description 微信小程序服务端接口客户端
 * @Author huqing
 * @Date 2026/12/17 23:15
 **/
@Component
public class WeChatApiClient {

    private static final Logger log = LoggerFactory.getLogger(WeChatApiClient.class);

    /**
     * 登录凭证校验接口：用小程序端 wx.login() 拿到的 code 换 openid / session_key
     */
    private static final String JSCODE2SESSION_URL =
            "https://api.weixin.qq.com/sns/jscode2session?appid={appid}&secret={secret}&js_code={jsCode}&grant_type=authorization_code";

    private final RestTemplate restTemplate;

    private final WeChatMiniappProperties properties;

    public WeChatApiClient(RestTemplate restTemplate, WeChatMiniappProperties properties) {
        this.restTemplate = restTemplate;
        this.properties = properties;
    }

    /**
     * 调用微信 jscode2session 接口，用 code 换取 openid
     *
     * @param code 小程序端 wx.login() 获取的临时登录凭证
     * @return 微信返回的会话信息
     */
    public WeChatSessionDto code2Session(String code) {
        if (StringUtils.isBlank(properties.getAppid()) || StringUtils.isBlank(properties.getSecret())) {
            log.error("微信小程序 appid 或 secret 未配置，请检查 wechat.miniapp 配置");
            throw new BusinessException(BusinessResponseCodeEnum.WECHAT_LOGIN_FAIL.getCode(), "微信小程序配置缺失，请联系管理员");
        }

        String responseBody;
        try {
            responseBody = restTemplate.getForObject(JSCODE2SESSION_URL, String.class,
                    properties.getAppid(), properties.getSecret(), code);
        } catch (RestClientException e) {
            log.error("调用微信 jscode2session 接口异常, code={}", code, e);
            throw new BusinessException(BusinessResponseCodeEnum.THIRD_API_REQUEST_ERROR);
        }

        JSONObject json = StringUtils.isBlank(responseBody) ? null : JSON.parseObject(responseBody);
        if (json == null) {
            log.error("微信 jscode2session 返回为空, response={}", responseBody);
            throw new BusinessException(BusinessResponseCodeEnum.WECHAT_LOGIN_FAIL);
        }

        Integer errcode = json.getInteger("errcode");
        if (errcode != null && errcode != 0) {
            String errmsg = json.getString("errmsg");
            log.warn("微信 jscode2session 返回错误, errcode={}, errmsg={}, code={}", errcode, errmsg, code);
            if (errcode == 40029 || errcode == 40163) {
                // 40029: code 无效；40163: code 已被使用
                throw new BusinessException(BusinessResponseCodeEnum.WECHAT_CODE_INVALID);
            }
            if (errcode == 45011) {
                throw new BusinessException(BusinessResponseCodeEnum.WECHAT_LOGIN_FAIL.getCode(), "登录过于频繁，请稍后再试");
            }
            throw new BusinessException(BusinessResponseCodeEnum.WECHAT_LOGIN_FAIL);
        }

        String openid = json.getString("openid");
        if (StringUtils.isBlank(openid)) {
            log.error("微信 jscode2session 未返回 openid, response={}", responseBody);
            throw new BusinessException(BusinessResponseCodeEnum.WECHAT_LOGIN_FAIL);
        }

        WeChatSessionDto sessionDto = new WeChatSessionDto();
        sessionDto.setOpenid(openid);
        sessionDto.setUnionid(json.getString("unionid"));
        sessionDto.setSessionKey(json.getString("session_key"));
        return sessionDto;
    }
}
