package com.example.pixelblog.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 分页查询基类：page 从 1 开始，size 默认 10、上限 50
 */
@Data
public class PageQueryDTO {

    public static final int DEFAULT_PAGE = 1;
    public static final int DEFAULT_PAGE_SIZE = 10;

    @Min(value = 1, message = "page 必须大于等于 1")
    private Integer page = DEFAULT_PAGE;

    @Min(value = 1, message = "size 必须大于等于 1")
    @Max(value = 50, message = "size 不能超过 50")
    private Integer size = DEFAULT_PAGE_SIZE;

    public int pageOrDefault() {
        return page == null ? DEFAULT_PAGE : page;
    }

    public int sizeOrDefault() {
        return size == null ? DEFAULT_PAGE_SIZE : size;
    }
}
