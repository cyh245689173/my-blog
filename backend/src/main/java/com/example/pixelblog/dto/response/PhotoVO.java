package com.example.pixelblog.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 照片信息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PhotoVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String title;

    private String description;

    private String location;

    /** 拍摄日期 */
    private LocalDate shotAt;

    private String url;

    private Integer sort;

    private LocalDateTime createdAt;
}
