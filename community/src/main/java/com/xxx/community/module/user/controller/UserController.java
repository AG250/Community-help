package com.xxx.community.module.user.controller;

import com.xxx.community.common.result.Result;
import com.xxx.community.module.user.dto.LoginDTO;
import com.xxx.community.module.user.dto.RealNameAuthDTO;
import com.xxx.community.module.user.dto.RegisterDTO;
import com.xxx.community.module.user.dto.UserUpdateDTO;
import com.xxx.community.module.user.service.UserService;
import com.xxx.community.module.user.vo.LoginVO;
import com.xxx.community.module.user.vo.UserStatsVO;
import com.xxx.community.module.user.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 * 处理用户相关的HTTP请求
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Tag(name = "用户管理")
public class UserController {

    private final UserService userService;

    /**
     * 用户登录接口
     * @param dto 登录参数
     * @return 登录结果（包含token）
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(userService.login(dto));
    }

    /**
     * 用户注册接口
     * @param dto 注册参数
     * @return 注册结果（包含token）
     */
    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public Result<LoginVO> register(@Valid @RequestBody RegisterDTO dto) {
        LoginVO loginVO = userService.register(dto);
        return Result.success(loginVO);
    }

    /**
     * 获取当前用户信息
     * @return 当前用户信息
     */
    @GetMapping("/info")
    @Operation(summary = "获取当前用户信息")
    public Result<UserVO> getCurrentUser() {
        return Result.success(userService.getCurrentUser());
    }

    /**
     * 修改用户信息
     * @param dto 更新参数
     * @return 修改结果
     */
    @PutMapping("/info")
    @Operation(summary = "修改用户信息")
    public Result<Void> updateUser(@RequestBody UserUpdateDTO dto) {
        userService.updateUser(dto);
        return Result.success();
    }

    /**
     * 实名认证
     * @param dto 实名认证参数
     * @return 认证结果
     */
    @PostMapping("/real-name-auth")
    @Operation(summary = "实名认证")
    public Result<Void> realNameAuth(@Valid @RequestBody RealNameAuthDTO dto) {
        userService.realNameAuth(dto);
        return Result.success();
    }

    /**
     * 申请成为志愿者
     * @return 申请结果
     */
    @PostMapping("/apply-volunteer")
    @Operation(summary = "申请成为志愿者")
    public Result<Void> applyVolunteer() {
        userService.applyVolunteer();
        return Result.success();
    }

    @GetMapping("/stats")
    @Operation(summary = "获取用户统计数据")
    public Result<UserStatsVO> getUserStats() {
        return Result.success(userService.getUserStats());
    }
}
