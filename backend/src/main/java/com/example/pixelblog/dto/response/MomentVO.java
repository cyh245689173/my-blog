package com.example.pixelblog.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 朋友圈动态信息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MomentVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /** 作者昵称（博主昵称，昵称未设置时为登录名） */
    private String author;

    /** 文字内容（纯图片动态为空） */
    private String content;

    /** 位置（可空） */
    private String location;

    /** 图片地址数组（纯文字动态为空） */
    private List<String> images;

    private LocalDateTime createdAt;
}
