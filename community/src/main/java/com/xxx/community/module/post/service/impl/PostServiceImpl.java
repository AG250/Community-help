package com.xxx.community.module.post.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xxx.community.common.exception.BusinessException;
import com.xxx.community.common.utils.PageResult;
import com.xxx.community.interceptor.UserHolder;
import com.xxx.community.module.category.entity.Category;
import com.xxx.community.module.category.mapper.CategoryMapper;
import com.xxx.community.module.comment.entity.Comment;
import com.xxx.community.module.comment.mapper.CommentMapper;
import com.xxx.community.module.comment.service.CommentService;
import com.xxx.community.module.comment.vo.CommentVO;
import com.xxx.community.module.post.dto.PostPublishDTO;
import com.xxx.community.module.post.entity.Post;
import com.xxx.community.module.post.entity.PostLike;
import com.xxx.community.module.post.mapper.PostLikeMapper;
import com.xxx.community.module.post.mapper.PostMapper;
import com.xxx.community.module.post.service.PostService;
import com.xxx.community.module.post.vo.PostVO;
import com.xxx.community.module.user.entity.User;
import com.xxx.community.module.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final PostMapper postMapper;
    private final PostLikeMapper postLikeMapper;
    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;
    private final CommentMapper commentMapper;
    @Lazy
    private final CommentService commentService;
    public IPage<PostVO> getPostPage(Long categoryId, Long current, Long size, String sortBy) {
        // 先查询所有符合条件的帖子（用于排序）
        LambdaQueryWrapper<Post> countWrapper = new LambdaQueryWrapper<>();
        if (categoryId != null) {
            countWrapper.eq(Post::getCategoryId, categoryId);
        }
        countWrapper.orderByDesc(Post::getIsTop).orderByDesc(Post::getCreateTime);
        List<Post> allPosts = postMapper.selectList(countWrapper);

        if (allPosts.isEmpty()) {
            Page<PostVO> emptyPage = new Page<>(current, size);
            emptyPage.setTotal(0);
            emptyPage.setRecords(Collections.emptyList());
            return emptyPage;
        }

        // 获取所有帖子ID
        List<Long> allPostIds = allPosts.stream()
                .map(Post::getId)
                .collect(Collectors.toList());

        // 实时统计点赞数
        Map<Long, Long> likeCountMap = postLikeMapper.selectList(
                new LambdaQueryWrapper<PostLike>()
                        .in(PostLike::getPostId, allPostIds)
        ).stream().collect(Collectors.groupingBy(
                PostLike::getPostId,
                Collectors.counting()
        ));

        // 实时统计评论数
        Map<Long, Long> commentCountMap = allPostIds.stream().collect(Collectors.toMap(
                id -> id,
                id -> commentMapper.selectCount(
                        new LambdaQueryWrapper<com.xxx.community.module.comment.entity.Comment>()
                                .eq(com.xxx.community.module.comment.entity.Comment::getPostId, id)
                )
        ));

        // 根据排序方式排序
        List<Post> sortedPosts = allPosts.stream()
                .sorted((p1, p2) -> {
                    // 先按置顶排序
                    int topCompare = p2.getIsTop().compareTo(p1.getIsTop());
                    if (topCompare != 0) return topCompare;

                    // 再按指定字段排序
                    if ("hot".equals(sortBy)) {
                        // 最多回复
                        int c1 = commentCountMap.getOrDefault(p1.getId(), 0L).intValue();
                        int c2 = commentCountMap.getOrDefault(p2.getId(), 0L).intValue();
                        if (c1 != c2) return c2 - c1;
                    } else if ("likes".equals(sortBy)) {
                        // 最多点赞
                        int l1 = likeCountMap.getOrDefault(p1.getId(), 0L).intValue();
                        int l2 = likeCountMap.getOrDefault(p2.getId(), 0L).intValue();
                        if (l1 != l2) return l2 - l1;
                    }
                    // 默认按时间排序，处理null值
                    LocalDateTime time1 = p1.getCreateTime();
                    LocalDateTime time2 = p2.getCreateTime();
                    if (time1 == null && time2 == null) return 0;
                    if (time1 == null) return 1;
                    if (time2 == null) return -1;
                    return time2.compareTo(time1);
                })
                .collect(Collectors.toList());

//        // ✅ 就放在这里
//        sortedPosts.forEach(p -> {
//            System.out.println(
//                    p.getId() +
//                            " top=" + p.getIsTop() +
//                            " like=" + likeCountMap.getOrDefault(p.getId(), 0L) +
//                            " comment=" + commentCountMap.getOrDefault(p.getId(), 0L)
//            );
//        });

        // 手动分页
        long total = sortedPosts.size();
        int start = (int) ((current - 1) * size);
        int end = (int) Math.min(start + size, total);

        List<Post> records = start < total ? sortedPosts.subList(start, end) : Collections.emptyList();

        if (records.isEmpty()) {
            Page<PostVO> emptyPage = new Page<>(current, size);
            emptyPage.setTotal(total);
            emptyPage.setRecords(Collections.emptyList());
            return emptyPage;
        }

        // ========================
        // 1. 用户信息
        // ========================
        Set<Long> userIds = records.stream()
                .map(Post::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        final Map<Long, String> userNicknameMap;
        final Map<Long, String> userAvatarMap;

        if (!userIds.isEmpty()) {
            List<User> users = userMapper.selectBatchIds(userIds);

            userNicknameMap = users.stream()
                    .filter(u -> u != null && u.getNickname() != null)
                    .collect(Collectors.toMap(User::getId, User::getNickname));

            userAvatarMap = users.stream()
                    .filter(u -> u != null && u.getAvatarUrl() != null)
                    .collect(Collectors.toMap(User::getId, User::getAvatarUrl));
        } else {
            userNicknameMap = Collections.emptyMap();
            userAvatarMap = Collections.emptyMap();
        }

        // ========================
        // 2. 分类信息
        // ========================
        Set<Long> categoryIds = records.stream()
                .map(Post::getCategoryId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        final Map<Long, String> categoryMap = categoryIds.isEmpty()
                ? Collections.emptyMap()
                : categoryMapper.selectBatchIds(categoryIds).stream()
                .filter(c -> c != null && c.getName() != null)
                .collect(Collectors.toMap(Category::getId, Category::getName));

        // ========================
        // 3. 是否点赞
        // ========================
        final Long currentUserId = UserHolder.getUserId();
        final Map<Long, Boolean> likeStatusMap;
        List<Long> recordsPostIds = records.stream()
                .map(Post::getId)
                .collect(Collectors.toList());

        if (currentUserId != null && !recordsPostIds.isEmpty()) {
            Set<Long> likedSet = postLikeMapper.selectList(
                    new LambdaQueryWrapper<PostLike>()
                            .in(PostLike::getPostId, recordsPostIds)
                            .eq(PostLike::getUserId, currentUserId)
            ).stream().map(PostLike::getPostId).collect(Collectors.toSet());

            likeStatusMap = records.stream()
                    .collect(Collectors.toMap(
                            Post::getId,
                            p -> likedSet.contains(p.getId())
                    ));
        } else {
            likeStatusMap = Collections.emptyMap();
        }

        // ========================
        // 4. 转 VO
        // ========================
        List<PostVO> voList = records.stream().map(post -> {
            PostVO vo = new PostVO();
            BeanUtils.copyProperties(post, vo);

            vo.setUserNickname(userNicknameMap.get(post.getUserId()));
            vo.setUserAvatarUrl(userAvatarMap.get(post.getUserId()));
            vo.setCategoryName(categoryMap.get(post.getCategoryId()));
            vo.setLikeCount(likeCountMap.getOrDefault(post.getId(), 0L).intValue());
            vo.setCommentCount(commentCountMap.getOrDefault(post.getId(), 0L).intValue());
            vo.setLiked(likeStatusMap.getOrDefault(post.getId(), false));

            return vo;
        }).collect(Collectors.toList());

        Page<PostVO> resultPage = new Page<>(current, size);
        resultPage.setTotal(total);
        resultPage.setRecords(voList);
        return resultPage;
    }

    @Override
    public PostVO getPostDetail(Long id) {
        Post post = postMapper.selectById(id);
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }

        post.setViewCount(post.getViewCount() + 1);
        postMapper.updateById(post);

        PostVO vo = new PostVO();
        BeanUtils.copyProperties(post, vo);

        User user = userMapper.selectById(post.getUserId());
        if (user != null) {
            vo.setUserNickname(user.getNickname());
            vo.setUserAvatarUrl(user.getAvatarUrl());
        }

        Category category = categoryMapper.selectById(post.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }

        Long likeCount = postLikeMapper.selectCount(
                new LambdaQueryWrapper<PostLike>().eq(PostLike::getPostId, id)
        );
        vo.setLikeCount(likeCount.intValue());

        final Long currentUserId = UserHolder.getUserId();
        if (currentUserId != null) {
            Long count = postLikeMapper.selectCount(
                    new LambdaQueryWrapper<PostLike>()
                            .eq(PostLike::getPostId, id)
                            .eq(PostLike::getUserId, currentUserId)
            );
            vo.setLiked(count > 0);
        }

        IPage<CommentVO> commentPage = commentService.getCommentPage(id, 1L, 100L);
        vo.setComments(commentPage.getRecords());

        // 计算总评论数（包含子评论）
        int totalCommentCount = calculateTotalCommentCount(commentPage.getRecords());
        vo.setCommentCount(totalCommentCount);

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishPost(PostPublishDTO dto) {
        Long userId = UserHolder.getUserId();

        // 检查是否实名认证
        User currentUser = userMapper.selectById(userId);
        if (currentUser == null || currentUser.getRealName() == null || currentUser.getIdCard() == null) {
            throw new BusinessException("请先完成实名认证才能发布帖子");
        }

        Post post = new Post();
        post.setUserId(userId);
        post.setTitle(dto.getTitle());
        post.setContent(dto.getContent());
        post.setCategoryId(dto.getCategoryId());
        post.setCoverImage(dto.getCoverImage());
        post.setViewCount(0);
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setIsTop(0);

        postMapper.insert(post);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void likePost(Long postId) {
        Long userId = UserHolder.getUserId();

        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }

        Long count = postLikeMapper.selectCount(
                new LambdaQueryWrapper<PostLike>()
                        .eq(PostLike::getPostId, postId)
                        .eq(PostLike::getUserId, userId)
        );
        if (count > 0) {
            throw new BusinessException("您已经点赞过该帖子");
        }

        PostLike like = new PostLike();
        like.setUserId(userId);
        like.setPostId(postId);
        postLikeMapper.insert(like);

        post.setLikeCount(post.getLikeCount() + 1);
        postMapper.updateById(post);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlikePost(Long postId) {
        Long userId = UserHolder.getUserId();

        LambdaQueryWrapper<PostLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PostLike::getPostId, postId)
                .eq(PostLike::getUserId, userId);

        PostLike like = postLikeMapper.selectOne(wrapper);
        if (like == null) {
            throw new BusinessException("您未点赞过该帖子");
        }

        postLikeMapper.deleteById(like.getId());

        Post post = postMapper.selectById(postId);
        post.setLikeCount(Math.max(0, post.getLikeCount() - 1));
        postMapper.updateById(post);
    }

    @Override
    public List<PostVO> getHotPosts(Integer limit) {
        Page<Post> page = new Page<>(1, limit);

        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Post::getLikeCount)
                .orderByDesc(Post::getCreateTime);

        IPage<Post> postPage = postMapper.selectPage(page, wrapper);
        return convertToPostVOList(postPage.getRecords());
    }

    @Override
    public List<PostVO> getLatestPosts(Integer limit) {
        Page<Post> page = new Page<>(1, limit);

        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Post::getCreateTime);

        IPage<Post> postPage = postMapper.selectPage(page, wrapper);
        return convertToPostVOList(postPage.getRecords());
    }

    private List<PostVO> convertToPostVOList(List<Post> records) {
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> userIds = records.stream()
                .map(Post::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        final Map<Long, String> userNicknameMap;
        final Map<Long, String> userAvatarMap;

        if (!userIds.isEmpty()) {
            List<User> users = userMapper.selectBatchIds(userIds);

            userNicknameMap = users.stream()
                    .filter(u -> u != null && u.getNickname() != null)
                    .collect(Collectors.toMap(User::getId, User::getNickname));

            userAvatarMap = users.stream()
                    .filter(u -> u != null && u.getAvatarUrl() != null)
                    .collect(Collectors.toMap(User::getId, User::getAvatarUrl));
        } else {
            userNicknameMap = Collections.emptyMap();
            userAvatarMap = Collections.emptyMap();
        }

        Set<Long> categoryIds = records.stream()
                .map(Post::getCategoryId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        final Map<Long, String> categoryMap = categoryIds.isEmpty()
                ? Collections.emptyMap()
                : categoryMapper.selectBatchIds(categoryIds).stream()
                .filter(c -> c != null && c.getName() != null)
                .collect(Collectors.toMap(Category::getId, Category::getName));

        List<Long> postIds = records.stream()
                .map(Post::getId)
                .collect(Collectors.toList());

        final Map<Long, Long> likeCountMap;

        if (!postIds.isEmpty()) {
            List<PostLike> likes = postLikeMapper.selectList(
                    new LambdaQueryWrapper<PostLike>()
                            .in(PostLike::getPostId, postIds)
            );

            likeCountMap = likes.stream()
                    .collect(Collectors.groupingBy(
                            PostLike::getPostId,
                            Collectors.counting()
                    ));
        } else {
            likeCountMap = Collections.emptyMap();
        }

        return records.stream().map(post -> {
            PostVO vo = new PostVO();
            BeanUtils.copyProperties(post, vo);

            vo.setUserNickname(userNicknameMap.get(post.getUserId()));
            vo.setUserAvatarUrl(userAvatarMap.get(post.getUserId()));
            vo.setCategoryName(categoryMap.get(post.getCategoryId()));
            vo.setLikeCount(likeCountMap.getOrDefault(post.getId(), 0L).intValue());

            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<PostVO> getUserPosts(Long userId) {
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Post::getUserId, userId)
                .orderByDesc(Post::getCreateTime);

        List<Post> records = postMapper.selectList(wrapper);
        return convertToPostVOList(records);
    }

    /**
     * 计算总评论数（包含子评论）
     */
    private int calculateTotalCommentCount(List<CommentVO> comments) {
        if (comments == null || comments.isEmpty()) {
            return 0;
        }
        int count = comments.size();
        for (CommentVO comment : comments) {
            if (comment.getChildren() != null && !comment.getChildren().isEmpty()) {
                count += comment.getChildren().size();
            }
        }
        return count;
    }
}
