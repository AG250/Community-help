package com.xxx.community.module.comment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xxx.community.module.comment.entity.Comment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
}
