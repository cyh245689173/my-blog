package com.example.pixelblog.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 朋友圈动态创建 / 更新请求
 * <p>文字内容与图片至少填写一项；图片最多 9 张</p>
 */
@Data
public class MomentSaveRequest {

    /** 单条动态图片上限 */
    public static final int MAX_IMAGES = 9;

    @Size(max = 2000, message = "文字内容长度不能超过 2000")
    private String content;

    @Size(max = 100, message = "位置长度不能超过 100")
    private String location;

    @Size(max = MAX_IMAGES, message = "图片最多 9 张")
    private List<@Size(max = 500, message = "图片地址长度不能超过 500") String> images;

    /** 文字内容与图片至少填写一项 */
    @AssertTrue(message = "文字内容与图片至少填写一项")
    @JsonIgnore
    public boolean isContentOrImagesPresent() {
        return StringUtils.hasText(content) || (images != null && !images.isEmpty());
    }
}
