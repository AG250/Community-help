package com.xxx.community.module.comment.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xxx.community.module.comment.dto.CommentDTO;
import com.xxx.community.module.comment.vo.CommentVO;

public interface CommentService {

    IPage<CommentVO> getCommentPage(Long postId, Long current, Long size);

    void addComment(CommentDTO dto);

    void deleteComment(Long commentId);
}
