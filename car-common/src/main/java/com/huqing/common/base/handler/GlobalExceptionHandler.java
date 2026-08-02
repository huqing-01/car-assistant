package com.huqing.common.base.handler;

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
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

/**
 * @author KingsHunter
 * @createDate May 28th,2016
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(value = HttpMediaTypeNotSupportedException.class)
    @ResponseBody
    public String jsonErrorHandler(HttpServletRequest req, HttpMediaTypeNotSupportedException e) {
        logger.error(
                "访问方法异常, uri: "
                        + req.getRequestURI()
                        + ", method: "
                        + req.getMethod()
                        /*+ ", client-info: "
                        + CustomWebUtils.getClientInfo(req)
                        + ", user-agent: "
                        + CustomWebUtils.getUserAgent(req)
                        + ", ip: "
                        + CustomWebUtils.getIp(req)*/);
        logger.error("error = ", e);
        return ProtocolUtils.populateResponseJson(
                SystemResponseCode.PARAM_VALUE_ILLEGAL.getCode(), "请求方法不正确");
    }

    @ExceptionHandler(value = BusinessException.class)
    @ResponseBody
    public String jsonErrorHandler(HttpServletRequest req, BusinessException e) {
        logger.info("业务异常：" + e.getMsg());
        e.printStackTrace();
        return ProtocolUtils.populateResponseJson(e.getErrorCode(), e.getMsg());
    }


    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseBody
    public String paramsErrorHandler(
            HttpServletRequest request, MethodArgumentTypeMismatchException ex) {
        logger.error(
                "请求参数错误, argument name: "
                        + ex.getName()
                        + ", method name: "
                        + ex.getParameter().getMethod().getName());
        return ProtocolUtils.populateResponseJson(
                SystemResponseCode.PARAM_VALUE_ILLEGAL.getCode(), "请求参数不正确");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseBody
    public String paramNotValid(MethodArgumentNotValidException ex) {
        BindingResult bindingResult = ex.getBindingResult();
        List<FieldError> fieldErrors = bindingResult.getFieldErrors();
        return ProtocolUtils.populateResponseJson(
                SystemResponseCode.PARAM_VALUE_ILLEGAL.getCode(), fieldErrors.get(0).getDefaultMessage());
    }

    @ExceptionHandler(CheckedException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R<String> exceptionHandler(CheckedException e) {
        logger.error("校验异常：{}", e.getMessage());
        return R.fail(e.getMessage());
    }

    /*@ExceptionHandler(OAuthClientException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R<String> oAuthClientExceptionHandler(OAuthClientException e) {
        logger.error("客户端认证异常：{}", e.getMessage());
        return R.failed(e.getMessage());
    }*/

    @ExceptionHandler(ValidateCodeException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R<String> validateCodeExceptionHandler(ValidateCodeException e) {
        logger.error("验证码异常：{}", e.getMessage());
        return R.fail(e.getMessage());
    }

//    @ExceptionHandler(BadCredentialsException.class)
//    @ResponseStatus(HttpStatus.UNAUTHORIZED)
//    public R<String> badCredentialsExceptionHandler(BadCredentialsException e) {
//        logger.error("认证异常：{}", e.getMessage());
//        return R.failed(e.getMessage());
//    }

    @ExceptionHandler(HttpClientErrorException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public R<String> httpClientErrorExceptionHandler(HttpClientErrorException e) {
        logger.error("认证异常：{}", e.getMessage());
        return R.fail(e.getMessage());
    }

//    @ExceptionHandler(AuthorizationDeniedException.class)
//    @ResponseStatus(HttpStatus.FORBIDDEN)
//    public R<String> authorizationDeniedExceptionHandler(AuthorizationDeniedException e) {
//        logger.error("权限不足：{}", e.getMessage());
//        return R.authFailed(e.getMessage());
//    }

    @ExceptionHandler(UnexpectedException.class)
    @ResponseBody
    public String jsonErrorHandler(UnexpectedException e) {
        logger.error("未知异常: ", e);

        return ProtocolUtils.populateResponseJson(
                SystemResponseCode.UNKOWN_ERROR.getCode(),
                StringUtils.isNotBlank(e.getMessage())
                        ? e.getMessage()
                        : SystemResponseCode.UNKOWN_ERROR.getMsg());
    }

//    @ExceptionHandler(Exception.class)
//    @ResponseBody
//    public String jsonErrorHandler(HttpServletRequest req, Exception e) {
//        logger.error("内部异常: ", e);
//        return ProtocolUtils.populateResponseJson(
//                SystemResponseCode.INTERNAL_ERROR.getCode(), SystemResponseCode.INTERNAL_ERROR.getMsg());
//    }
}
