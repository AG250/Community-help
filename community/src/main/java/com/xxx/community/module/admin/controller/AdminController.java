package com.xxx.community.module.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xxx.community.common.result.Result;
import com.xxx.community.common.utils.PageResult;
import com.xxx.community.module.admin.dto.ActivityAuditDTO;
import com.xxx.community.module.admin.dto.VolunteerAuditDTO;
import com.xxx.community.module.admin.service.AdminService;
import com.xxx.community.module.admin.vo.ActivityAuditVO;
import com.xxx.community.module.admin.vo.DashboardStatsVO;
import com.xxx.community.module.admin.vo.VolunteerAuditVO;
import com.xxx.community.module.post.vo.PostVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@Tag(name = "管理员后台")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/stats")
    @Operation(summary = "获取仪表盘统计数据")
    public Result<DashboardStatsVO> getDashboardStats() {
        return Result.success(adminService.getDashboardStats());
    }

    @GetMapping("/activity/pending")
    @Operation(summary = "获取待审批活动列表")
    @Parameter(name = "current", description = "当前页")
    @Parameter(name = "size", description = "每页大小")
    public Result<PageResult<ActivityAuditVO>> getPendingActivities(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size) {
        IPage<ActivityAuditVO> page = adminService.getPendingActivities(current, size);
        return Result.success(PageResult.of(page));
    }

    @GetMapping("/activity/audit-list")
    @Operation(summary = "获取活动审批记录列表")
    @Parameter(name = "auditStatus", description = "审批状态：0待审批 1已通过 2未通过")
    @Parameter(name = "current", description = "当前页")
    @Parameter(name = "size", description = "每页大小")
    public Result<PageResult<ActivityAuditVO>> getActivityAuditList(
            @RequestParam(required = false) Integer auditStatus,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size) {
        IPage<ActivityAuditVO> page = adminService.getActivityAuditList(auditStatus, current, size);
        return Result.success(PageResult.of(page));
    }

    @PostMapping("/activity/audit/{id}")
    @Operation(summary = "审批活动")
    public Result<Void> auditActivity(@PathVariable Long id, @Valid @RequestBody ActivityAuditDTO dto) {
        adminService.auditActivity(id, dto);
        return Result.success();
    }

    @GetMapping("/volunteer/pending")
    @Operation(summary = "获取待审批志愿者列表")
    @Parameter(name = "current", description = "当前页")
    @Parameter(name = "size", description = "每页大小")
    public Result<PageResult<VolunteerAuditVO>> getPendingVolunteers(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size) {
        IPage<VolunteerAuditVO> page = adminService.getPendingVolunteers(current, size);
        return Result.success(PageResult.of(page));
    }

    @GetMapping("/volunteer/list")
    @Operation(summary = "获取志愿者列表")
    @Parameter(name = "status", description = "认证状态：0未认证 1认证中 2已通过 3未通过")
    @Parameter(name = "current", description = "当前页")
    @Parameter(name = "size", description = "每页大小")
    public Result<PageResult<VolunteerAuditVO>> getVolunteerList(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size) {
        IPage<VolunteerAuditVO> page = adminService.getVolunteerList(status, current, size);
        return Result.success(PageResult.of(page));
    }

    @PostMapping("/volunteer/audit/{userId}")
    @Operation(summary = "审批志愿者申请")
    public Result<Void> auditVolunteer(@PathVariable Long userId, @Valid @RequestBody VolunteerAuditDTO dto) {
        adminService.auditVolunteer(userId, dto);
        return Result.success();
    }

    @GetMapping("/post/list")
    @Operation(summary = "获取帖子管理列表")
    @Parameter(name = "current", description = "当前页")
    @Parameter(name = "size", description = "每页大小")
    @Parameter(name = "keyword", description = "搜索关键词")
    public Result<PageResult<PostVO>> getPostList(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String keyword) {
        IPage<PostVO> page = adminService.getPostList(current, size, keyword);
        return Result.success(PageResult.of(page));
    }

    @PostMapping("/post/top/{postId}")
    @Operation(summary = "置顶帖子")
    public Result<Void> topPost(@PathVariable Long postId) {
        adminService.topPost(postId);
        return Result.success();
    }

    @PostMapping("/post/untop/{postId}")
    @Operation(summary = "取消置顶帖子")
    public Result<Void> untopPost(@PathVariable Long postId) {
        adminService.untopPost(postId);
        return Result.success();
    }

    @DeleteMapping("/post/{postId}")
    @Operation(summary = "删除帖子")
    public Result<Void> deletePost(@PathVariable Long postId) {
        adminService.deletePost(postId);
        return Result.success();
    }
}
