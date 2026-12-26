package com.example.pixelblog.common.exception;

import com.example.pixelblog.common.result.ResultCode;
import lombok.Getter;

/**
 * 业务异常：由 {@link GlobalExceptionHandler} 统一转换为 { code, message, data } 返回
 */
@Getter
public class BusinessException extends RuntimeException {

    /** 业务码，与 {@link ResultCode} 对应 */
    private final int code;

    public BusinessException(final ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }

    public BusinessException(final ResultCode resultCode, final String message) {
        super(message);
        this.code = resultCode.getCode();
    }

    public BusinessException(final int code, final String message) {
        super(message);
        this.code = code;
    }
}
