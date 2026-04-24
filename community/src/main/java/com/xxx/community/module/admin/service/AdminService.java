package com.xxx.community.module.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xxx.community.module.admin.dto.ActivityAuditDTO;
import com.xxx.community.module.admin.dto.VolunteerAuditDTO;
import com.xxx.community.module.admin.vo.ActivityAuditVO;
import com.xxx.community.module.admin.vo.DashboardStatsVO;
import com.xxx.community.module.admin.vo.VolunteerAuditVO;
import com.xxx.community.module.post.vo.PostVO;

public interface AdminService {

    DashboardStatsVO getDashboardStats();

    IPage<ActivityAuditVO> getPendingActivities(Long current, Long size);

    IPage<ActivityAuditVO> getActivityAuditList(Integer auditStatus, Long current, Long size);

    void auditActivity(Long activityId, ActivityAuditDTO dto);

    IPage<VolunteerAuditVO> getPendingVolunteers(Long current, Long size);

    IPage<VolunteerAuditVO> getVolunteerList(Integer status, Long current, Long size);

    void auditVolunteer(Long userId, VolunteerAuditDTO dto);

    IPage<PostVO> getPostList(Long current, Long size, String keyword);

    void topPost(Long postId);

    void untopPost(Long postId);

    void deletePost(Long postId);
}
