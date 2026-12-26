package com.example.pixelblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.pixelblog.entity.Setting;
import org.apache.ibatis.annotations.Mapper;

/**
 * 站点设置表 Mapper
 */
@Mapper
public interface SettingMapper extends BaseMapper<Setting> {
}
