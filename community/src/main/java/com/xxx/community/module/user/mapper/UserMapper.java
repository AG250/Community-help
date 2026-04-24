package com.xxx.community.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xxx.community.module.user.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户Mapper接口
 * 继承BaseMapper，提供用户表的CRUD操作
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
