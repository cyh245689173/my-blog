package com.example.pixelblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.pixelblog.entity.Media;
import org.apache.ibatis.annotations.Mapper;

/**
 * 媒体文件表 Mapper
 */
@Mapper
public interface MediaMapper extends BaseMapper<Media> {
}
