package com.example.pixelblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.pixelblog.entity.Photo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 照片墙 Mapper
 */
@Mapper
public interface PhotoMapper extends BaseMapper<Photo> {
}
