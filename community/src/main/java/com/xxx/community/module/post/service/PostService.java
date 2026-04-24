package com.xxx.community.module.post.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xxx.community.module.post.dto.PostPublishDTO;
import com.xxx.community.module.post.vo.PostVO;

import java.util.List;

public interface PostService {

    IPage<PostVO> getPostPage(Long categoryId, Long current, Long size, String sortBy);

    PostVO getPostDetail(Long id);

    void publishPost(PostPublishDTO dto);

    void likePost(Long postId);

    void unlikePost(Long postId);

    List<PostVO> getHotPosts(Integer limit);

    List<PostVO> getLatestPosts(Integer limit);

    List<PostVO> getUserPosts(Long userId);
}
