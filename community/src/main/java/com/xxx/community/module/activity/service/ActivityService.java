package com.xxx.community.module.activity.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xxx.community.module.activity.dto.ActivityPublishDTO;
import com.xxx.community.module.activity.dto.ActivitySignupDTO;
import com.xxx.community.module.activity.vo.ActivityVO;

import java.util.List;

public interface ActivityService {

    IPage<ActivityVO> getActivityPage(Long categoryId, Integer status, Long current, Long size, String keyword);

    ActivityVO getActivityDetail(Long id);

    void publishActivity(ActivityPublishDTO dto);

    void signupActivity(ActivitySignupDTO dto);

    void cancelSignup(Long activityId);

    List<ActivityVO> getLatestActivities(Integer limit);

    List<ActivityVO> getUserActivities(Long userId);
}
