package com.example.pixelblog.common.result;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * 业务状态码（与 HTTP 状态码对齐）
 * <p>code = 0 表示成功，其余为业务错误码</p>
 */
@Getter
@RequiredArgsConstructor
public enum ResultCode {

    SUCCESS(0, "ok", HttpStatus.OK),
    BAD_REQUEST(40000, "参数校验失败", HttpStatus.BAD_REQUEST),
    UNAUTHORIZED(40100, "未登录或登录已过期", HttpStatus.UNAUTHORIZED),
    FORBIDDEN(40300, "无权限访问", HttpStatus.FORBIDDEN),
    NOT_FOUND(40400, "资源不存在", HttpStatus.NOT_FOUND),
    CONFLICT(40900, "资源冲突", HttpStatus.CONFLICT),
    PAYLOAD_TOO_LARGE(41300, "文件大小超出限制（最大 5MB）", HttpStatus.PAYLOAD_TOO_LARGE),
    UNSUPPORTED_MEDIA_TYPE(41500, "不支持的文件类型", HttpStatus.UNSUPPORTED_MEDIA_TYPE),
    INTERNAL_ERROR(50000, "服务器内部错误", HttpStatus.INTERNAL_SERVER_ERROR);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

    /**
     * 根据业务码查找枚举，未知业务码回退为 INTERNAL_ERROR
     */
    public static ResultCode fromCode(final int code) {
        for (final ResultCode value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        return INTERNAL_ERROR;
    }
}
