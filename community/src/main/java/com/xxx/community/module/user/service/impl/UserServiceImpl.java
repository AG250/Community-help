package com.xxx.community.module.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xxx.community.common.exception.BusinessException;
import com.xxx.community.common.utils.PasswordUtil;
import com.xxx.community.config.jwt.JwtUtil;
import com.xxx.community.interceptor.UserHolder;
import com.xxx.community.module.activity.mapper.VolunteerSignupMapper;
import com.xxx.community.module.comment.mapper.CommentMapper;
import com.xxx.community.module.post.mapper.PostLikeMapper;
import com.xxx.community.module.post.mapper.PostMapper;
import com.xxx.community.module.user.dto.LoginDTO;
import com.xxx.community.module.user.dto.RealNameAuthDTO;
import com.xxx.community.module.user.dto.RegisterDTO;
import com.xxx.community.module.user.dto.UserUpdateDTO;
import com.xxx.community.module.user.entity.User;
import com.xxx.community.module.user.mapper.UserMapper;
import com.xxx.community.module.user.service.UserService;
import com.xxx.community.module.user.vo.LoginVO;
import com.xxx.community.module.user.vo.UserStatsVO;
import com.xxx.community.module.user.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

import com.xxx.community.module.activity.entity.VolunteerSignup;
import com.xxx.community.module.comment.entity.Comment;
import com.xxx.community.module.post.entity.Post;
import com.xxx.community.module.post.entity.PostLike;

/**
 * 用户服务实现类
 * 实现用户相关的业务逻辑
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final JwtUtil jwtUtil;
    private final PostMapper postMapper;
    private final CommentMapper commentMapper;
    private final PostLikeMapper postLikeMapper;
    private final VolunteerSignupMapper volunteerSignupMapper;

    /**
     * 用户登录
     * @param dto 登录参数
     * @return 登录结果
     */
    @Override
    public LoginVO login(LoginDTO dto) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        User user = this.getOne(wrapper);

        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (!PasswordUtil.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("密码错误");
        }

        LoginVO loginVO = new LoginVO();
        loginVO.setId(user.getId());
        loginVO.setUsername(user.getUsername());
        loginVO.setNickname(user.getNickname());
        loginVO.setAvatarUrl(user.getAvatarUrl());
        loginVO.setRole(user.getRole());

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        loginVO.setToken(token);

        return loginVO;
    }

    /**
     * 用户注册
     * @param dto 注册参数
     * @return 登录信息（包含token）
     */
    @Override
    public LoginVO register(RegisterDTO dto) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        if (this.count(wrapper) > 0) {
            throw new BusinessException("用户名已存在");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(PasswordUtil.encrypt(dto.getPassword()));
        // 如果没有提供昵称，使用用户名作为默认昵称
        user.setNickname(dto.getNickname() != null && !dto.getNickname().trim().isEmpty() 
                ? dto.getNickname() : dto.getUsername());
        user.setRole(0);
        user.setVolunteerStatus(0);

        this.save(user);

        // 注册成功后自动登录，返回token
        LoginVO loginVO = new LoginVO();
        loginVO.setId(user.getId());
        loginVO.setUsername(user.getUsername());
        loginVO.setNickname(user.getNickname());
        loginVO.setAvatarUrl(user.getAvatarUrl());
        loginVO.setRole(user.getRole());

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        loginVO.setToken(token);

        return loginVO;
    }

    /**
     * 获取当前用户信息
     * @return 当前用户信息
     */
    @Override
    public UserVO getCurrentUser() {
        Long userId = UserHolder.getUserId();
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }

    /**
     * 更新用户信息
     * @param dto 更新参数
     */
    @Override
    public void updateUser(UserUpdateDTO dto) {
        Long userId = UserHolder.getUserId();
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (dto.getNickname() != null) {
            user.setNickname(dto.getNickname());
        }
        if (dto.getPhone() != null) {
            user.setPhone(dto.getPhone());
        }
        if (dto.getAvatarUrl() != null) {
            user.setAvatarUrl(dto.getAvatarUrl());
        }

        this.updateById(user);
    }

    /**
     * 实名认证
     * @param dto 实名认证参数
     */
    @Override
    public void realNameAuth(RealNameAuthDTO dto) {
        Long userId = UserHolder.getUserId();
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        user.setRealName(dto.getRealName());
        user.setIdCard(dto.getIdCard());

        this.updateById(user);
    }

    /**
     * 申请成为志愿者
     */
    @Override
    public void applyVolunteer() {
        Long userId = UserHolder.getUserId();
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (user.getRealName() == null || user.getIdCard() == null) {
            throw new BusinessException("请先完成实名认证");
        }

        if (user.getVolunteerStatus() == 1) {
            throw new BusinessException("志愿者申请正在审核中");
        }

        if (user.getVolunteerStatus() == 2) {
            throw new BusinessException("已经是志愿者了");
        }

        // 设置为认证中状态，等待管理员审批
        user.setVolunteerStatus(1);
        user.setVolunteerApplyTime(LocalDateTime.now());
        this.updateById(user);
    }

    @Override
    public UserStatsVO getUserStats() {
        Long userId = UserHolder.getUserId();

        Long postCount = postMapper.selectCount(
                new LambdaQueryWrapper<Post>().eq(Post::getUserId, userId)
        );

        Long commentCount = commentMapper.selectCount(
                new LambdaQueryWrapper<Comment>().eq(Comment::getUserId, userId)
        );

        List<Post> userPosts = postMapper.selectList(
                new LambdaQueryWrapper<Post>().eq(Post::getUserId, userId)
        );
        Long likeCount = 0L;
        if (userPosts != null && !userPosts.isEmpty()) {
            List<Long> postIds = userPosts.stream().map(Post::getId).collect(java.util.stream.Collectors.toList());
            likeCount = postLikeMapper.selectCount(
                    new LambdaQueryWrapper<PostLike>().in(PostLike::getPostId, postIds)
            );
        }

        Long activityCount = volunteerSignupMapper.selectCount(
                new LambdaQueryWrapper<VolunteerSignup>()
                        .eq(VolunteerSignup::getUserId, userId)
                        .eq(VolunteerSignup::getStatus, 0)
        );

        UserStatsVO statsVO = new UserStatsVO();
        statsVO.setPostCount(postCount);
        statsVO.setCommentCount(commentCount);
        statsVO.setLikeCount(likeCount);
        statsVO.setActivityCount(activityCount);

        return statsVO;
    }
}
