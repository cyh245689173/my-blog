package com.example.pixelblog.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 归档（按年分组）
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ArchiveYearVO {

    private int year;

    private int count;

    private List<ArchiveArticleVO> articles;
}
