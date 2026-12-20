package com.huqing.icu;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.huqing.common.base.handler.GlobalExceptionHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * GlobalExceptionHandler 单元测试（不启动 Spring）：
 * 验证 D-08 统一异常契约（HTTP 200 + application/json + {state:{code,msg}}，无 @type）与兜底异常分支。
 * 其中 DataIntegrityViolation / 兜底 Exception / 参数类型不匹配等分支无法通过当前对外接口稳定触发，故在此直接验证处理器。
 */
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/test");

    private JsonNode assertUnified(ResponseEntity<String> resp, int expectedCode, String msgPart) throws Exception {
        assertEquals(HttpStatus.OK, resp.getStatusCode(), "统一异常响应应返回 HTTP 200");
        MediaType contentType = resp.getHeaders().getContentType();
        assertNotNull(contentType, "应带 Content-Type");
        assertTrue(MediaType.APPLICATION_JSON.isCompatibleWith(contentType),
                " Content-Type 应为 application/json，实际=" + contentType);
        String body = resp.getBody();
        assertNotNull(body, "响应体不应为空");
        assertFalse(body.contains("@type"), "响应体不应含 fastjson @type，实际=" + body);
        JsonNode state = objectMapper.readTree(body).path("state");
        assertTrue(state.isObject(), "响应应为 {state:{code,msg}}，实际=" + body);
        assertEquals(expectedCode, state.path("code").asInt(), "错误码不符，实际=" + body);
        String msg = state.path("msg").asText();
        assertTrue(msg.contains(msgPart), "提示应包含[" + msgPart + "]，实际=" + msg);
        return state;
    }

    @Test
    @DisplayName("DataIntegrityViolation → 5170002 参数不合法，请检查输入内容（不泄露 SQL 细节）")
    void dataIntegrityViolation_unifiedError() throws Exception {
        ResponseEntity<String> resp = handler.dataIntegrityViolationHandler(
                new DataIntegrityViolationException("SQL [insert into secret_table] Duplicate entry"));
        assertUnified(resp, 5170002, "参数不合法，请检查输入内容");
        assertFalse(resp.getBody().contains("secret_table"), "不应向客户端泄露 SQL/表名细节");
    }

    @Test
    @DisplayName("兜底 Exception → 5000000 系统繁忙，请稍后重试（不泄露内部异常信息）")
    void unexpectedException_fallback5000000() throws Exception {
        ResponseEntity<String> resp = handler.jsonErrorHandler(request, new RuntimeException("internal-secret-stack"));
        assertUnified(resp, 5000000, "系统繁忙，请稍后重试");
        assertFalse(resp.getBody().contains("internal-secret-stack"), "不应泄露内部异常信息");
    }

    @Test
    @DisplayName("参数类型不匹配 → 5000003 请求参数不正确")
    void methodArgumentTypeMismatch_5000003() throws Exception {
        MethodParameter param = new MethodParameter(
                this.getClass().getDeclaredMethod("sampleEndpoint", String.class), 0);
        MethodArgumentTypeMismatchException ex = new MethodArgumentTypeMismatchException(
                "abc", Long.class, "carId", param, new IllegalArgumentException("bad number"));
        assertUnified(handler.paramsErrorHandler(request, ex), 5000003, "请求参数不正确");
    }

    /**
     * 仅用于构造 MethodParameter（模拟 controller 方法入参）
     */
    @SuppressWarnings("unused")
    private void sampleEndpoint(String carId) {
    }

    @Test
    @DisplayName("缺少必填请求参数 → 5000003 请求参数不完整，请检查")
    void missingRequestParam_5000003() throws Exception {
        assertUnified(handler.missingParamHandler(new MissingServletRequestParameterException("dictCode", "String")),
                5000003, "请求参数不完整，请检查");
    }

    @Test
    @DisplayName("请求方法不支持 → 5170002 请求方法不正确（HTTP 200 + state 格式）")
    void methodNotSupported_5170002() throws Exception {
        assertUnified(handler.methodNotSupportedHandler(new HttpRequestMethodNotSupportedException("POST")),
                5170002, "请求方法不正确");
    }

    @Test
    @DisplayName("请求体不可读/非法 JSON → 5170002 请求参数格式不正确")
    void messageNotReadable_5170002() throws Exception {
        HttpMessageNotReadableException ex = new HttpMessageNotReadableException(
                "JSON parse error", new MockHttpInputMessage(new byte[0]));
        assertUnified(handler.messageNotReadableHandler(ex), 5170002, "请求参数格式不正确");
    }

    @Test
    @DisplayName("媒体类型不支持 → 5000003 请求方法不正确")
    void mediaTypeNotSupported_5000003() throws Exception {
        assertUnified(handler.jsonErrorHandler(request, new HttpMediaTypeNotSupportedException("text/plain")),
                5000003, "请求方法不正确");
    }

    @Test
    @DisplayName("上传文件超限 → 591001 文件大小超出上限，请压缩后重试")
    void maxUploadSizeExceeded_591001() throws Exception {
        assertUnified(handler.maxUploadSizeExceededHandler(new MaxUploadSizeExceededException(5 * 1024 * 1024)),
                591001, "文件大小超出上限，请压缩后重试");
    }
}
