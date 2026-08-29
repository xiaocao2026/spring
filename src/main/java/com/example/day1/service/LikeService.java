package com.example.day1.service;

import com.example.day1.mapper.LikeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class LikeService {
    @Autowired
    private LikeMapper likeMapper;

    @Autowired
    private ArticleService articleService;

    /**
     * 点赞/取消点赞
     * 利用唯一索引防止重复点赞，利用原子UPDATE保证计数正确
     * @return true=当前已点赞，false=当前未点赞
     */
    @Transactional
    public boolean toggleLike(Integer articleId, Integer userId) {
        boolean alreadyLiked = likeMapper.exists(articleId, userId);

        if (alreadyLiked) {
            // 已点赞 → 取消
            likeMapper.delete(articleId, userId);
            articleService.decrementLikeCount(articleId);
            return false;
        } else {
            // 未点赞 → 点赞
            likeMapper.insertIgnore(articleId, userId);
            articleService.incrementLikeCount(articleId);
            return true;
        }
    }

    /**
     * 检查当前用户是否已点赞
     */
    public boolean isLiked(Integer articleId, Integer userId) {
        if (userId == null) return false;
        return likeMapper.exists(articleId, userId);
    }
}
