package com.example.pixelblog.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改当前用户资料（昵称）请求
 */
@Data
public class UpdateProfileRequest {

    /** 昵称（允许清空，清空后展示登录名） */
    @Size(max = 50, message = "昵称长度不能超过 50")
    private String nickname;
}
