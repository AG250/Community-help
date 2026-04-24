package com.xxx.community.module.lost.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xxx.community.common.result.Result;
import com.xxx.community.common.utils.PageResult;
import com.xxx.community.interceptor.UserHolder;
import com.xxx.community.module.lost.dto.LostItemPublishDTO;
import com.xxx.community.module.lost.dto.LostItemUpdateStatusDTO;
import com.xxx.community.module.lost.service.LostItemService;
import com.xxx.community.module.lost.vo.LostItemVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/lost")
@RequiredArgsConstructor
@Tag(name = "失物招领")
public class LostItemController {

    private final LostItemService lostItemService;

    @GetMapping("/list")
    @Operation(summary = "获取失物招领分页列表")
    @Parameter(name = "type", description = "类型：0丢失 1拾到")
    @Parameter(name = "status", description = "状态：0待认领 1已认领 2已过期")
    @Parameter(name = "current", description = "当前页")
    @Parameter(name = "size", description = "每页大小")
    public Result<PageResult<LostItemVO>> getLostItemPage(
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size) {
        IPage<LostItemVO> page = lostItemService.getLostItemPage(type, status, current, size);
        return Result.success(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取失物招领详情")
    public Result<LostItemVO> getLostItemDetail(@PathVariable Long id) {
        return Result.success(lostItemService.getLostItemDetail(id));
    }

    @PostMapping("/publish")
    @Operation(summary = "发布失物招领")
    public Result<Void> publishLostItem(@Valid @RequestBody LostItemPublishDTO dto) {
        lostItemService.publishLostItem(dto);
        return Result.success();
    }

    @PutMapping("/status/{id}")
    @Operation(summary = "修改失物招领状态")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody LostItemUpdateStatusDTO dto) {
        lostItemService.updateStatus(id, dto);
        return Result.success();
    }

    @GetMapping("/latest")
    @Operation(summary = "获取最新失物招领")
    @Parameter(name = "limit", description = "返回数量")
    public Result<List<LostItemVO>> getLatestLostItems(@RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(lostItemService.getLatestLostItems(limit));
    }

    @GetMapping("/my")
    @Operation(summary = "获取我发布的失物招领列表")
    public Result<List<LostItemVO>> getMyLostItems() {
        return Result.success(lostItemService.getUserLostItems(UserHolder.getUserId()));
    }

    @PostMapping("/claim/{id}")
    @Operation(summary = "认领失物招领")
    public Result<Void> claimLostItem(@PathVariable Long id) {
        lostItemService.claimLostItem(id);
        return Result.success();
    }

    @PostMapping("/cancel-claim/{id}")
    @Operation(summary = "取消认领")
    public Result<Void> cancelClaim(@PathVariable Long id) {
        lostItemService.cancelClaim(id);
        return Result.success();
    }
}
