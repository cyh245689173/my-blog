package com.example.pixelblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.pixelblog.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户表 Mapper
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
