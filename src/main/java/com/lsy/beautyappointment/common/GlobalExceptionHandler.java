package com.lsy.beautyappointment.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * 全局异常处理。
 *
 * <p>状态码约定：业务校验失败返回 HTTP 200 并在 {@code code} 中给出 400；
 * 未登录返回 401、越权返回 403、系统异常返回 500，HTTP 状态与业务码保持一致，
 * 方便前端拦截器统一处理。</p>
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 业务校验失败 */
    @ExceptionHandler(BizException.class)
    public ResponseEntity<R<Void>> handleBiz(BizException e) {
        log.warn("业务异常：{}", e.getMessage());
        return build(e.getCode(), e.getMessage());
    }

    /** @Valid 校验失败 */
    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public ResponseEntity<R<Void>> handleValidation(BindException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String message = fieldError == null ? "参数校验失败" : fieldError.getDefaultMessage();
        return build(R.CODE_BAD_REQUEST, message);
    }

    /** 越权访问（@PreAuthorize 等方式拦截） */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<R<Void>> handleAccessDenied(AccessDeniedException e) {
        return build(R.CODE_FORBIDDEN, "没有访问权限");
    }

    /** 请求体格式错误、Content-Type 不支持、参数类型不匹配：都按参数错误处理，不抛 500 */
    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            HttpMediaTypeNotSupportedException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class
    })
    public ResponseEntity<R<Void>> handleBadRequest(Exception e) {
        log.warn("请求参数不合法：{}", e.getMessage());
        return build(R.CODE_BAD_REQUEST, "请求参数格式不正确");
    }

    /** 兜底 */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<R<Void>> handleOther(Exception e) {
        log.error("系统异常", e);
        return build(R.CODE_ERROR, "系统异常，请稍后重试");
    }

    private ResponseEntity<R<Void>> build(int code, String message) {
        HttpStatus status = switch (code) {
            case R.CODE_UNAUTHORIZED -> HttpStatus.UNAUTHORIZED;
            case R.CODE_FORBIDDEN -> HttpStatus.FORBIDDEN;
            case R.CODE_ERROR -> HttpStatus.INTERNAL_SERVER_ERROR;
            default -> HttpStatus.OK;
        };
        return ResponseEntity.status(status).body(R.fail(code, message));
    }
}
