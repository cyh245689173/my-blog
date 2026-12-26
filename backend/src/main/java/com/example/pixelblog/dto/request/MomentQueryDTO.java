package com.example.pixelblog.dto.request;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 朋友圈动态分页查询（时间轴按发布时间倒序）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MomentQueryDTO extends PageQueryDTO {
}
