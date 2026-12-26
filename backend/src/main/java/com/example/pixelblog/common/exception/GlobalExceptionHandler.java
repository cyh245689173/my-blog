package com.example.pixelblog.common.exception;

import com.example.pixelblog.common.result.RestResult;
import com.example.pixelblog.common.result.ResultCode;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.stream.Collectors;

/**
 * 全局异常处理：所有异常统一转换为 { code, message, data } 结构
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<RestResult<Void>> handleBusinessException(final BusinessException e) {
        final ResultCode resultCode = ResultCode.fromCode(e.getCode());
        return ResponseEntity.status(resultCode.getHttpStatus())
                .body(RestResult.error(e.getCode(), e.getMessage()));
    }

    /**
     * 请求体 / 查询对象参数校验失败（@Valid）
     */
    @ExceptionHandler(BindException.class)
    public ResponseEntity<RestResult<Void>> handleBindException(final BindException e) {
        final String message = e.getBindingResult().getAllErrors().stream()
                .map(error -> (error instanceof FieldError fieldError
                        ? fieldError.getField() + ": "
                        : "") + error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return error(ResultCode.BAD_REQUEST,
                message.isBlank() ? ResultCode.BAD_REQUEST.getMessage() : message);
    }

    /**
     * 方法级参数约束校验失败
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<RestResult<Void>> handleConstraintViolation(final ConstraintViolationException e) {
        final String message = e.getConstraintViolations().stream()
                .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                .collect(Collectors.joining("; "));
        return error(ResultCode.BAD_REQUEST, message);
    }

    /**
     * 请求体缺失或 JSON 解析失败
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<RestResult<Void>> handleNotReadable(final HttpMessageNotReadableException e) {
        log.warn("请求体不可读: {}", e.getMessage());
        return error(ResultCode.BAD_REQUEST, "请求体缺失或格式错误");
    }

    /**
     * 缺少必要查询参数
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<RestResult<Void>> handleMissingParameter(final MissingServletRequestParameterException e) {
        return error(ResultCode.BAD_REQUEST, "缺少必要参数: " + e.getParameterName());
    }

    /**
     * 参数类型不匹配
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<RestResult<Void>> handleTypeMismatch(final MethodArgumentTypeMismatchException e) {
        return error(ResultCode.BAD_REQUEST, "参数格式错误: " + e.getName());
    }

    /**
     * 不支持的请求方法（HTTP 405）
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<RestResult<Void>> handleMethodNotSupported(final HttpRequestMethodNotSupportedException e) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(RestResult.error(ResultCode.BAD_REQUEST, "不支持的请求方法: " + e.getMethod()));
    }

    /**
     * 不支持的 Content-Type（HTTP 415）
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<RestResult<Void>> handleMediaTypeNotSupported(final HttpMediaTypeNotSupportedException e) {
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .body(RestResult.error(ResultCode.BAD_REQUEST, "不支持的 Content-Type"));
    }

    /**
     * 上传文件超出大小限制
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<RestResult<Void>> handleMaxUploadSize(final MaxUploadSizeExceededException e) {
        return error(ResultCode.PAYLOAD_TOO_LARGE);
    }

    /**
     * 缺少 multipart 文件字段（上传接口）
     */
    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<RestResult<Void>> handleMissingPart(final MissingServletRequestPartException e) {
        return error(ResultCode.BAD_REQUEST, "缺少上传文件: " + e.getRequestPartName());
    }

    /**
     * 非法 multipart 请求（如非 multipart 的 Content-Type）
     */
    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<RestResult<Void>> handleMultipart(final MultipartException e) {
        return error(ResultCode.BAD_REQUEST, "上传请求不合法");
    }

    /**
     * 静态资源 / 未知路径 404
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<RestResult<Void>> handleNoResourceFound(final NoResourceFoundException e) {
        return error(ResultCode.NOT_FOUND);
    }

    /**
     * 已登录但无权限（如方法级 @PreAuthorize 拒绝）
     * <p>说明：过滤器链层面的 401/403 由 RestAuthenticationEntryPoint / RestAccessDeniedHandler 处理</p>
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<RestResult<Void>> handleAccessDenied(final AccessDeniedException e) {
        return error(ResultCode.FORBIDDEN);
    }

    /**
     * 兜底：未预期异常，只记录日志，不向客户端泄露内部细节
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<RestResult<Void>> handleException(final Exception e) {
        log.error("未处理的服务器异常", e);
        return error(ResultCode.INTERNAL_ERROR);
    }

    private ResponseEntity<RestResult<Void>> error(final ResultCode resultCode) {
        return error(resultCode, resultCode.getMessage());
    }

    private ResponseEntity<RestResult<Void>> error(final ResultCode resultCode, final String message) {
        return ResponseEntity.status(resultCode.getHttpStatus())
                .body(RestResult.error(resultCode, message));
    }
}
