package com.xxx.community.module.lost.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xxx.community.common.exception.BusinessException;
import com.xxx.community.common.utils.PageResult;
import com.xxx.community.interceptor.UserHolder;
import com.xxx.community.module.lost.dto.LostItemPublishDTO;
import com.xxx.community.module.lost.dto.LostItemUpdateStatusDTO;
import com.xxx.community.module.lost.entity.LostItem;
import com.xxx.community.module.lost.mapper.LostItemMapper;
import com.xxx.community.module.lost.service.LostItemService;
import com.xxx.community.module.lost.vo.LostItemVO;
import com.xxx.community.module.user.entity.User;
import com.xxx.community.module.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LostItemServiceImpl implements LostItemService {

    private final LostItemMapper lostItemMapper;
    private final UserMapper userMapper;

    @Override
    public IPage<LostItemVO> getLostItemPage(Integer type, Integer status, Long current, Long size) {
        Page<LostItem> page = PageResult.buildPage(current, size);

        LambdaQueryWrapper<LostItem> wrapper = new LambdaQueryWrapper<>();
        if (type != null) {
            wrapper.eq(LostItem::getType, type);
        }
        if (status != null) {
            wrapper.eq(LostItem::getStatus, status);
        }
        wrapper.orderByDesc(LostItem::getCreateTime);

        IPage<LostItem> lostItemPage = lostItemMapper.selectPage(page, wrapper);
        List<LostItem> records = lostItemPage.getRecords();

        if (records.isEmpty()) {
            return lostItemPage.convert(item -> {
                LostItemVO vo = new LostItemVO();
                BeanUtils.copyProperties(item, vo);
                return vo;
            });
        }

        // ========================
        // 用户昵称 Map（一次性 final）
        // ========================
        Set<Long> userIds = records.stream()
                .map(LostItem::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        final Map<Long, String> userNicknameMap = userIds.isEmpty()
                ? Collections.emptyMap()
                : userMapper.selectBatchIds(userIds).stream()
                .filter(u -> u != null && u.getNickname() != null)
                .collect(Collectors.toMap(User::getId, User::getNickname));

        // ========================
        // 转 VO
        // ========================
        return lostItemPage.convert(lostItem -> {
            LostItemVO vo = new LostItemVO();
            BeanUtils.copyProperties(lostItem, vo);
            vo.setUserNickname(userNicknameMap.get(lostItem.getUserId()));
            return vo;
        });
    }

    @Override
    public LostItemVO getLostItemDetail(Long id) {
        LostItem lostItem = lostItemMapper.selectById(id);
        if (lostItem == null) {
            throw new BusinessException("失物招领不存在");
        }

        LostItemVO vo = new LostItemVO();
        BeanUtils.copyProperties(lostItem, vo);

        User user = userMapper.selectById(lostItem.getUserId());
        if (user != null) {
            vo.setUserNickname(user.getNickname());
        }

        // 获取认领者信息
        if (lostItem.getClaimerId() != null) {
            User claimer = userMapper.selectById(lostItem.getClaimerId());
            if (claimer != null) {
                vo.setClaimerNickname(claimer.getNickname());
            }
        }

        // 检查当前用户是否已认领
        Long currentUserId = UserHolder.getUserId();
        vo.setIsClaimedByMe(currentUserId != null && currentUserId.equals(lostItem.getClaimerId()));

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishLostItem(LostItemPublishDTO dto) {
        Long userId = UserHolder.getUserId();

        // 检查是否实名认证
        User currentUser = userMapper.selectById(userId);
        if (currentUser == null || currentUser.getRealName() == null || currentUser.getIdCard() == null) {
            throw new BusinessException("请先完成实名认证才能发布失物招领");
        }

        LostItem lostItem = new LostItem();
        lostItem.setTitle(dto.getTitle());
        lostItem.setDescription(dto.getDescription());
        lostItem.setImage(dto.getImage());
        lostItem.setLocation(dto.getLocation());
        lostItem.setType(dto.getType());
        lostItem.setStatus(0);
        lostItem.setUserId(userId);
        lostItem.setPhone(dto.getPhone());
        lostItem.setContact(dto.getContact());

        lostItemMapper.insert(lostItem);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, LostItemUpdateStatusDTO dto) {
        Long userId = UserHolder.getUserId();

        LostItem lostItem = lostItemMapper.selectById(id);
        if (lostItem == null) {
            throw new BusinessException("失物招领不存在");
        }

        UserHolder.UserInfo userInfo = UserHolder.getUser();
        if (!lostItem.getUserId().equals(userId) && userInfo.getRole() != 2 && userInfo.getRole() != 3) {
            throw new BusinessException("无权限修改该信息");
        }

        lostItem.setStatus(dto.getStatus());
        lostItemMapper.updateById(lostItem);
    }

    @Override
    public List<LostItemVO> getLatestLostItems(Integer limit) {
        Page<LostItem> page = new Page<>(1, limit);

        LambdaQueryWrapper<LostItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(LostItem::getCreateTime);

        IPage<LostItem> lostItemPage = lostItemMapper.selectPage(page, wrapper);
        List<LostItem> records = lostItemPage.getRecords();

        if (records.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> userIds = records.stream()
                .map(LostItem::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        final Map<Long, String> userNicknameMap = userIds.isEmpty()
                ? Collections.emptyMap()
                : userMapper.selectBatchIds(userIds).stream()
                .filter(u -> u != null && u.getNickname() != null)
                .collect(Collectors.toMap(User::getId, User::getNickname));

        return records.stream().map(lostItem -> {
            LostItemVO vo = new LostItemVO();
            BeanUtils.copyProperties(lostItem, vo);
            vo.setUserNickname(userNicknameMap.get(lostItem.getUserId()));
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<LostItemVO> getUserLostItems(Long userId) {
        LambdaQueryWrapper<LostItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LostItem::getUserId, userId)
                .orderByDesc(LostItem::getCreateTime);

        List<LostItem> records = lostItemMapper.selectList(wrapper);
        if (records.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> userIds = records.stream()
                .map(LostItem::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        final Map<Long, String> userNicknameMap = userIds.isEmpty()
                ? Collections.emptyMap()
                : userMapper.selectBatchIds(userIds).stream()
                .filter(u -> u != null && u.getNickname() != null)
                .collect(Collectors.toMap(User::getId, User::getNickname));

        return records.stream().map(lostItem -> {
            LostItemVO vo = new LostItemVO();
            BeanUtils.copyProperties(lostItem, vo);
            vo.setUserNickname(userNicknameMap.get(lostItem.getUserId()));
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void claimLostItem(Long id) {
        Long userId = UserHolder.getUserId();

        LostItem lostItem = lostItemMapper.selectById(id);
        if (lostItem == null) {
            throw new BusinessException("失物招领不存在");
        }

        // 只有招领类型(type=1)才能被认领
        if (lostItem.getType() != null && lostItem.getType() == 0) {
            throw new BusinessException("寻物启事不能被认领");
        }

        // 不能认领自己发布的
        if (lostItem.getUserId().equals(userId)) {
            throw new BusinessException("不能认领自己发布的失物招领");
        }

        // 检查是否已被认领
        if (lostItem.getStatus() == 1) {
            throw new BusinessException("该失物已被认领");
        }

        // 更新状态为已认领
        lostItem.setStatus(1);
        lostItem.setClaimerId(userId);
        lostItemMapper.updateById(lostItem);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelClaim(Long id) {
        Long userId = UserHolder.getUserId();

        LostItem lostItem = lostItemMapper.selectById(id);
        if (lostItem == null) {
            throw new BusinessException("失物招领不存在");
        }

        // 检查是否是认领者
        if (!userId.equals(lostItem.getClaimerId())) {
            throw new BusinessException("您不是该失物的认领者");
        }

        // 恢复状态为待认领
        lostItem.setStatus(0);
        lostItem.setClaimerId(null);
        lostItemMapper.updateById(lostItem);
    }
}
