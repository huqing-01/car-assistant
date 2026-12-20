package com.huqing.common.base.handler;

import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.exceptions.BusinessException;
import com.huqing.common.exceptions.UnexpectedException;
import com.huqing.common.exceptions.auth.CheckedException;
import com.huqing.common.exceptions.auth.ValidateCodeException;
import com.huqing.common.protocol.SystemResponseCode;
import com.huqing.common.utils.ProtocolUtils;
import com.huqing.common.utils.R;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 全局异常处理器：
 * 所有错误响应统一返回业务约定的 JSON 结构 { "state": { "code": ..., "msg": ... } }，
 * Content-Type 固定为 application/json，不泄露堆栈等内部信息。
 *
 * @author KingsHunter
 * @createDate May 28th,2016
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static final MediaType JSON_MEDIA_TYPE = new MediaType(MediaType.APPLICATION_JSON, StandardCharsets.UTF_8);

    /**
     * 构建统一错误响应：HTTP 200 + application/json + {state:{code,msg}}
     *
     * @param code 业务错误码
     * @param msg  错误提示
     * @return
     */
    private ResponseEntity<String> errorResponse(int code, String msg) {
        return ResponseEntity.ok()
                .contentType(JSON_MEDIA_TYPE)
                .body(ProtocolUtils.populateResponseJson(code, msg));
    }

    /**
     * 请求媒体类型不支持（例如用 text/plain 提交 JSON 接口）
     *
     * @param req
     * @param e
     * @return
     */
    @ExceptionHandler(value = HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<String> jsonErrorHandler(HttpServletRequest req, HttpMediaTypeNotSupportedException e) {
        logger.error("访问方法异常, uri: {}, method: {}, contentType: {}",
                req.getRequestURI(), req.getMethod(), e.getContentType());
        return errorResponse(SystemResponseCode.PARAM_VALUE_ILLEGAL.getCode(), "请求方法不正确");
    }

    /**
     * 业务异常：返回业务错误码与中文提示
     *
     * @param req
     * @param e
     * @return
     */
    @ExceptionHandler(value = BusinessException.class)
    public ResponseEntity<String> jsonErrorHandler(HttpServletRequest req, BusinessException e) {
        logger.info("业务异常, uri: {}, code: {}, msg: {}", req.getRequestURI(), e.getErrorCode(), e.getMsg());
        String msg = StringUtils.isBlank(e.getMsg()) ? BusinessResponseCodeEnum.SYSTEM_ERROR.getMsg() : e.getMsg();
        return errorResponse(e.getErrorCode(), msg);
    }

    /**
     * 请求参数类型不匹配
     *
     * @param request
     * @param ex
     * @return
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<String> paramsErrorHandler(HttpServletRequest request, MethodArgumentTypeMismatchException ex) {
        logger.error("请求参数错误, argument name: {}, method name: {}",
                ex.getName(), ex.getParameter().getMethod().getName());
        return errorResponse(SystemResponseCode.PARAM_VALUE_ILLEGAL.getCode(), "请求参数不正确");
    }

    /**
     * 缺少必填请求参数
     *
     * @param ex
     * @return
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<String> missingParamHandler(MissingServletRequestParameterException ex) {
        logger.info("请求参数缺失, parameter: {}", ex.getParameterName());
        return errorResponse(SystemResponseCode.PARAM_VALUE_ILLEGAL.getCode(), "请求参数不完整，请检查");
    }

    /**
     * Bean 校验失败
     *
     * @param ex
     * @return
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> paramNotValid(MethodArgumentNotValidException ex) {
        BindingResult bindingResult = ex.getBindingResult();
        List<FieldError> fieldErrors = bindingResult.getFieldErrors();
        String message = null;
        // 多个约束同时不满足时（如必填项同时不满足格式/长度约束），优先提示「不能为空」，避免提示不直观
        for (FieldError fieldError : fieldErrors) {
            String defaultMessage = fieldError.getDefaultMessage();
            if (StringUtils.isNotBlank(defaultMessage) && defaultMessage.contains("不能为空")) {
                message = defaultMessage;
                break;
            }
        }
        if (StringUtils.isBlank(message) && !fieldErrors.isEmpty()) {
            message = fieldErrors.get(0).getDefaultMessage();
        }
        if (StringUtils.isBlank(message)) {
            message = "请求参数不正确";
        }
        return errorResponse(SystemResponseCode.PARAM_VALUE_ILLEGAL.getCode(), message);
    }

    /**
     * 请求体不是合法 JSON / 无法反序列化
     *
     * @param ex
     * @return
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<String> messageNotReadableHandler(HttpMessageNotReadableException ex) {
        logger.info("请求体解析失败: {}", ex.getMessage());
        return errorResponse(BusinessResponseCodeEnum.PARAMETER_INVALID.getCode(), "请求参数格式不正确");
    }

    /**
     * 请求方法不支持（例如 GET 调 POST 接口）
     *
     * @param ex
     * @return
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<String> methodNotSupportedHandler(HttpRequestMethodNotSupportedException ex) {
        logger.info("请求方法不支持: {}", ex.getMethod());
        return errorResponse(BusinessResponseCodeEnum.PARAMETER_INVALID.getCode(), "请求方法不正确");
    }

    /**
     * 数据库约束异常（字段超长、数值越界等），转成可读的业务提示
     *
     * @param ex
     * @return
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> dataIntegrityViolationHandler(DataIntegrityViolationException ex) {
        logger.error("数据库约束异常: {}", ex.getMessage());
        return errorResponse(BusinessResponseCodeEnum.PARAMETER_INVALID.getCode(), "参数不合法，请检查输入内容");
    }

    /**
     * 上传文件超出大小限制
     *
     * @param ex
     * @return
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<String> maxUploadSizeExceededHandler(MaxUploadSizeExceededException ex) {
        logger.info("上传文件超出大小限制: {}", ex.getMessage());
        return errorResponse(BusinessResponseCodeEnum.FILE_UPLOAD_FAIL.getCode(), "文件大小超出上限，请压缩后重试");
    }

    @ExceptionHandler(CheckedException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<R<String>> exceptionHandler(CheckedException e) {
        logger.error("校验异常：{}", e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(JSON_MEDIA_TYPE)
                .body(R.fail(e.getMessage()));
    }

    @ExceptionHandler(ValidateCodeException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<R<String>> validateCodeExceptionHandler(ValidateCodeException e) {
        logger.error("验证码异常：{}", e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(JSON_MEDIA_TYPE)
                .body(R.fail(e.getMessage()));
    }

    @ExceptionHandler(HttpClientErrorException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ResponseEntity<R<String>> httpClientErrorExceptionHandler(HttpClientErrorException e) {
        logger.error("认证异常：{}", e.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .contentType(JSON_MEDIA_TYPE)
                .body(R.fail(e.getMessage()));
    }

    /**
     * 未知异常
     *
     * @param e
     * @return
     */
    @ExceptionHandler(UnexpectedException.class)
    public ResponseEntity<String> jsonErrorHandler(UnexpectedException e) {
        logger.error("未知异常: ", e);
        return errorResponse(SystemResponseCode.UNKOWN_ERROR.getCode(),
                StringUtils.isNotBlank(e.getMessage())
                        ? e.getMessage()
                        : SystemResponseCode.UNKOWN_ERROR.getMsg());
    }

    /**
     * 兜底异常：统一返回「系统繁忙，请稍后重试」，只记录日志不向客户端暴露内部信息
     *
     * @param req
     * @param e
     * @return
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> jsonErrorHandler(HttpServletRequest req, Exception e) {
        logger.error("系统异常, uri: {}, method: {}", req.getRequestURI(), req.getMethod(), e);
        return errorResponse(SystemResponseCode.INTERNAL_ERROR.getCode(), "系统繁忙，请稍后重试");
    }
}
