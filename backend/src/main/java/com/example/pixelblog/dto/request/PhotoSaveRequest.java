package com.example.pixelblog.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/**
 * 照片创建 / 更新请求
 */
@Data
public class PhotoSaveRequest {

    @NotBlank(message = "照片标题不能为空")
    @Size(max = 100, message = "标题长度不能超过 100")
    private String title;

    @NotBlank(message = "图片地址不能为空")
    @Size(max = 500, message = "图片地址长度不能超过 500")
    private String url;

    @Size(max = 255, message = "描述长度不能超过 255")
    private String description;

    @Size(max = 100, message = "地点长度不能超过 100")
    private String location;

    /** 拍摄日期（yyyy-MM-dd，可空） */
    private LocalDate shotAt;

    /** 排序（越小越靠前），默认 0 */
    private Integer sort;
}
