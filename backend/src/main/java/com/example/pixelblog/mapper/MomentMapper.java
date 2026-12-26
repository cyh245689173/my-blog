package com.example.pixelblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.pixelblog.entity.Moment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 朋友圈动态 Mapper
 */
@Mapper
public interface MomentMapper extends BaseMapper<Moment> {
}
