package com.xxx.community.module.comment.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xxx.community.common.result.Result;
import com.xxx.community.common.utils.PageResult;
import com.xxx.community.module.comment.dto.CommentDTO;
import com.xxx.community.module.comment.service.CommentService;
import com.xxx.community.module.comment.vo.CommentVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/comment")
@RequiredArgsConstructor
@Tag(name = "评论管理")
public class CommentController {

    private final CommentService commentService;

    @GetMapping("/list")
    @Operation(summary = "获取评论分页列表")
    @Parameter(name = "postId", description = "帖子ID")
    @Parameter(name = "current", description = "当前页")
    @Parameter(name = "size", description = "每页大小")
    public Result<PageResult<CommentVO>> getCommentPage(
            @RequestParam Long postId,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size) {
        IPage<CommentVO> page = commentService.getCommentPage(postId, current, size);
        return Result.success(PageResult.of(page));
    }

    @PostMapping("/add")
    @Operation(summary = "添加评论")
    public Result<Void> addComment(@Valid @RequestBody CommentDTO dto) {
        commentService.addComment(dto);
        return Result.success();
    }
}
