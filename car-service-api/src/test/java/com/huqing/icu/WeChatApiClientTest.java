package com.huqing.icu;

import com.huqing.icu.client.WeChatApiClient;
import com.huqing.icu.config.WeChatMiniappProperties;
import com.huqing.icu.model.dto.WeChatSessionDto;
import com.huqing.common.exceptions.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.hamcrest.Matchers.startsWith;

/**
 * WeChatApiClient 单元测试：不启动 Spring 容器，使用 MockRestServiceServer 模拟微信 jscode2session 接口的各种返回分支。
 */
class WeChatApiClientTest {

    private RestTemplate restTemplate;

    private MockRestServiceServer mockServer;

    private WeChatMiniappProperties properties;

    private WeChatApiClient weChatApiClient;

    @BeforeEach
    void setUp() {
        restTemplate = new RestTemplate();
        mockServer = MockRestServiceServer.bindTo(restTemplate).build();
        properties = new WeChatMiniappProperties();
        properties.setAppid("wx_test_appid");
        properties.setSecret("wx_test_secret");
        weChatApiClient = new WeChatApiClient(restTemplate, properties);
    }

    private static String jsonErr(int errcode, String errmsg) {
        return "{\"errcode\":" + errcode + ",\"errmsg\":\"" + errmsg + "\"}";
    }

    @Test
    @DisplayName("正常返回：openid/unionid/session_key 映射正确，errcode=0 视为成功")
    void code2Session_success() {
        mockServer.expect(requestTo(startsWith("https://api.weixin.qq.com/sns/jscode2session")))
                .andRespond(withSuccess("{\"openid\":\"o_test_1\",\"session_key\":\"sk_1\",\"unionid\":\"u_1\",\"errcode\":0}",
                        MediaType.APPLICATION_JSON));

        WeChatSessionDto dto = weChatApiClient.code2Session("code_ok");

        assertNotNull(dto);
        assertEquals("o_test_1", dto.getOpenid());
        assertEquals("u_1", dto.getUnionid());
        assertEquals("sk_1", dto.getSessionKey());
        mockServer.verify();
    }

    @Test
    @DisplayName("errcode=40029（code 无效）映射为 WECHAT_CODE_INVALID(5020010)")
    void code2Session_40029_mappedToCodeInvalid() {
        mockServer.expect(requestTo(startsWith("https://api.weixin.qq.com/sns/jscode2session")))
                .andRespond(withSuccess(jsonErr(40029, "invalid code"), MediaType.APPLICATION_JSON));

        BusinessException ex = assertThrows(BusinessException.class, () -> weChatApiClient.code2Session("bad_code"));
        assertEquals(5020010, ex.getErrorCode());
        assertEquals("微信登录凭证无效，请重新登录", ex.getMsg());
    }

    @Test
    @DisplayName("errcode=40163（code 已被使用）映射为 WECHAT_CODE_INVALID(5020010)")
    void code2Session_40163_mappedToCodeInvalid() {
        mockServer.expect(requestTo(startsWith("https://api.weixin.qq.com/sns/jscode2session")))
                .andRespond(withSuccess(jsonErr(40163, "code been used"), MediaType.APPLICATION_JSON));

        BusinessException ex = assertThrows(BusinessException.class, () -> weChatApiClient.code2Session("used_code"));
        assertEquals(5020010, ex.getErrorCode());
    }

    @Test
    @DisplayName("errcode=45011（频率限制）映射为 5020009 且带频率提示")
    void code2Session_45011_frequency() {
        mockServer.expect(requestTo(startsWith("https://api.weixin.qq.com/sns/jscode2session")))
                .andRespond(withSuccess(jsonErr(45011, "api minute-quota reach limit"), MediaType.APPLICATION_JSON));

        BusinessException ex = assertThrows(BusinessException.class, () -> weChatApiClient.code2Session("freq"));
        assertEquals(5020009, ex.getErrorCode());
        assertEquals("登录过于频繁，请稍后再试", ex.getMsg());
    }

    @Test
    @DisplayName("其它非 0 errcode 统一映射为 WECHAT_LOGIN_FAIL(5020009)")
    void code2Session_otherErrcode() {
        mockServer.expect(requestTo(startsWith("https://api.weixin.qq.com/sns/jscode2session")))
                .andRespond(withSuccess(jsonErr(-1, "system busy"), MediaType.APPLICATION_JSON));

        BusinessException ex = assertThrows(BusinessException.class, () -> weChatApiClient.code2Session("any"));
        assertEquals(5020009, ex.getErrorCode());
    }

    @Test
    @DisplayName("微信返回空响应体映射为 WECHAT_LOGIN_FAIL(5020009)")
    void code2Session_emptyBody() {
        mockServer.expect(requestTo(startsWith("https://api.weixin.qq.com/sns/jscode2session")))
                .andRespond(withSuccess("", MediaType.APPLICATION_JSON));

        BusinessException ex = assertThrows(BusinessException.class, () -> weChatApiClient.code2Session("any"));
        assertEquals(5020009, ex.getErrorCode());
    }

    @Test
    @DisplayName("微信返回成功但缺少 openid 映射为 WECHAT_LOGIN_FAIL(5020009)")
    void code2Session_missingOpenid() {
        mockServer.expect(requestTo(startsWith("https://api.weixin.qq.com/sns/jscode2session")))
                .andRespond(withSuccess("{\"session_key\":\"sk_only\"}", MediaType.APPLICATION_JSON));

        BusinessException ex = assertThrows(BusinessException.class, () -> weChatApiClient.code2Session("any"));
        assertEquals(5020009, ex.getErrorCode());
    }

    @Test
    @DisplayName("调用微信接口 HTTP 异常映射为 THIRD_API_REQUEST_ERROR(5170001)")
    void code2Session_httpError() {
        mockServer.expect(requestTo(startsWith("https://api.weixin.qq.com/sns/jscode2session")))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        BusinessException ex = assertThrows(BusinessException.class, () -> weChatApiClient.code2Session("any"));
        assertEquals(5170001, ex.getErrorCode());
    }

    @Test
    @DisplayName("appid/secret 未配置时不发起请求，直接返回 5020009 配置缺失提示")
    void code2Session_missingConfig() {
        properties.setAppid("");
        properties.setSecret("");

        BusinessException ex = assertThrows(BusinessException.class, () -> weChatApiClient.code2Session("any"));
        assertEquals(5020009, ex.getErrorCode());
        assertTrue(ex.getMsg().contains("微信小程序配置缺失"));
        mockServer.verify();
    }

    @Test
    @DisplayName("微信未返回 unionid 字段时 session.unionid 为 null 不抛异常")
    void code2Session_noUnionid() {
        mockServer.expect(requestTo(startsWith("https://api.weixin.qq.com/sns/jscode2session")))
                .andRespond(withSuccess("{\"openid\":\"o_no_union\",\"session_key\":\"sk\"}", MediaType.APPLICATION_JSON));

        WeChatSessionDto dto = weChatApiClient.code2Session("code_ok");
        assertEquals("o_no_union", dto.getOpenid());
        assertNull(dto.getUnionid());
    }
}
