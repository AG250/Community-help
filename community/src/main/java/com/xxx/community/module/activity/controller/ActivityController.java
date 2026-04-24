package com.xxx.community.module.activity.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xxx.community.common.result.Result;
import com.xxx.community.common.utils.PageResult;
import com.xxx.community.interceptor.UserHolder;
import com.xxx.community.module.activity.dto.ActivityPublishDTO;
import com.xxx.community.module.activity.dto.ActivitySignupDTO;
import com.xxx.community.module.activity.service.ActivityService;
import com.xxx.community.module.activity.vo.ActivityVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/activity")
@RequiredArgsConstructor
@Tag(name = "志愿活动管理")
public class ActivityController {

    private final ActivityService activityService;

    @GetMapping("/list")
    @Operation(summary = "获取活动分页列表")
    @Parameter(name = "categoryId", description = "分类ID")
    @Parameter(name = "status", description = "状态：0招募中 1进行中 2已结束")
    @Parameter(name = "current", description = "当前页")
    @Parameter(name = "size", description = "每页大小")
    @Parameter(name = "keyword", description = "搜索关键词")
    public Result<PageResult<ActivityVO>> getActivityPage(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String keyword) {
        IPage<ActivityVO> page = activityService.getActivityPage(categoryId, status, current, size, keyword);
        return Result.success(PageResult.of(page));
    }

    @GetMapping("/my")
    @Operation(summary = "获取我参与的活动列表")
    public Result<List<ActivityVO>> getMyActivities() {
        return Result.success(activityService.getUserActivities(UserHolder.getUserId()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取活动详情")
    public Result<ActivityVO> getActivityDetail(@PathVariable Long id) {
        return Result.success(activityService.getActivityDetail(id));
    }

    @PostMapping("/publish")
    @Operation(summary = "发布活动（仅志愿者或管理员）")
    public Result<Void> publishActivity(@Valid @RequestBody ActivityPublishDTO dto) {
        activityService.publishActivity(dto);
        return Result.success();
    }

    @PostMapping("/signup")
    @Operation(summary = "报名活动（仅认证志愿者）")
    public Result<Void> signupActivity(@Valid @RequestBody ActivitySignupDTO dto) {
        activityService.signupActivity(dto);
        return Result.success();
    }

    @DeleteMapping("/signup/{activityId}")
    @Operation(summary = "取消报名")
    public Result<Void> cancelSignup(@PathVariable Long activityId) {
        activityService.cancelSignup(activityId);
        return Result.success();
    }

    @GetMapping("/latest")
    @Operation(summary = "获取最新活动")
    @Parameter(name = "limit", description = "返回数量")
    public Result<List<ActivityVO>> getLatestActivities(@RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(activityService.getLatestActivities(limit));
    }
}
