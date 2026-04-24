package com.xxx.community.module.post.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xxx.community.common.result.Result;
import com.xxx.community.common.utils.PageResult;
import com.xxx.community.interceptor.UserHolder;
import com.xxx.community.module.post.dto.PostPublishDTO;
import com.xxx.community.module.post.service.PostService;
import com.xxx.community.module.post.vo.PostVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/post")
@RequiredArgsConstructor
@Tag(name = "社区论坛")
public class PostController {

    private final PostService postService;

    @GetMapping("/list")
    @Operation(summary = "获取帖子分页列表")
    @Parameter(name = "categoryId", description = "分类ID")
    @Parameter(name = "current", description = "当前页")
    @Parameter(name = "size", description = "每页大小")
    @Parameter(name = "sortBy", description = "排序方式：latest最新 hot最多回复 likes最多点赞")
    public Result<PageResult<PostVO>> getPostPage(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String sortBy) {
        IPage<PostVO> page = postService.getPostPage(categoryId, current, size, sortBy);
        return Result.success(PageResult.of(page));
    }

    @GetMapping("/my")
    @Operation(summary = "获取当前用户的帖子列表")
    public Result<List<PostVO>> getMyPosts() {
        return Result.success(postService.getUserPosts(UserHolder.getUserId()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取帖子详情")
    public Result<PostVO> getPostDetail(@PathVariable Long id) {
        return Result.success(postService.getPostDetail(id));
    }

    @PostMapping("/publish")
    @Operation(summary = "发布帖子")
    public Result<Void> publishPost(@Valid @RequestBody PostPublishDTO dto) {
        postService.publishPost(dto);
        return Result.success();
    }

    @PostMapping("/like/{postId}")
    @Operation(summary = "点赞帖子")
    public Result<Void> likePost(@PathVariable Long postId) {
        postService.likePost(postId);
        return Result.success();
    }

    @DeleteMapping("/like/{postId}")
    @Operation(summary = "取消点赞")
    public Result<Void> unlikePost(@PathVariable Long postId) {
        postService.unlikePost(postId);
        return Result.success();
    }

    @GetMapping("/hot")
    @Operation(summary = "获取热门帖子")
    @Parameter(name = "limit", description = "返回数量")
    public Result<List<PostVO>> getHotPosts(@RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(postService.getHotPosts(limit));
    }

    @GetMapping("/latest")
    @Operation(summary = "获取最新帖子")
    @Parameter(name = "limit", description = "返回数量")
    public Result<List<PostVO>> getLatestPosts(@RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(postService.getLatestPosts(limit));
    }
}
