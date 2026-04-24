package com.xxx.community.module.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xxx.community.module.user.dto.LoginDTO;
import com.xxx.community.module.user.dto.RealNameAuthDTO;
import com.xxx.community.module.user.dto.RegisterDTO;
import com.xxx.community.module.user.dto.UserUpdateDTO;
import com.xxx.community.module.user.entity.User;
import com.xxx.community.module.user.vo.LoginVO;
import com.xxx.community.module.user.vo.UserStatsVO;
import com.xxx.community.module.user.vo.UserVO;

/**
 * 用户服务接口
 * 定义用户相关的业务逻辑
 */
public interface UserService extends IService<User> {

    /**
     * 用户登录
     * @param dto 登录参数
     * @return 登录结果（包含token）
     */
    LoginVO login(LoginDTO dto);

    /**
     * 用户注册
     * @param dto 注册参数
     * @return 登录结果（包含token）
     */
    LoginVO register(RegisterDTO dto);

    /**
     * 获取当前用户信息
     * @return 当前用户信息
     */
    UserVO getCurrentUser();

    /**
     * 更新用户信息
     * @param dto 更新参数
     */
    void updateUser(UserUpdateDTO dto);

    /**
     * 实名认证
     * @param dto 实名认证参数
     */
    void realNameAuth(RealNameAuthDTO dto);

    /**
     * 申请成为志愿者
     */
    void applyVolunteer();

    /**
     * 获取用户统计数据
     * @return 用户统计数据
     */
    UserStatsVO getUserStats();
}
