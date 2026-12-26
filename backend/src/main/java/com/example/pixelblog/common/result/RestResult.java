package com.example.pixelblog.common.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一返回结构：{ code, message, data }
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RestResult<T> {

    /** 业务码，0 表示成功 */
    private int code;

    /** 提示信息 */
    private String message;

    /** 业务数据 */
    private T data;

    public static <T> RestResult<T> success() {
        return success(null);
    }

    public static <T> RestResult<T> success(final T data) {
        return new RestResult<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), data);
    }

    public static <T> RestResult<T> success(final String message, final T data) {
        return new RestResult<>(ResultCode.SUCCESS.getCode(), message, data);
    }

    public static <T> RestResult<T> error(final ResultCode resultCode) {
        return new RestResult<>(resultCode.getCode(), resultCode.getMessage(), null);
    }

    public static <T> RestResult<T> error(final ResultCode resultCode, final String message) {
        return new RestResult<>(resultCode.getCode(), message, null);
    }

    public static <T> RestResult<T> error(final int code, final String message) {
        return new RestResult<>(code, message, null);
    }
}
