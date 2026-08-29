package com.example.day1.service;

import com.example.day1.entity.Article;
import com.example.day1.entity.Comment;
import com.example.day1.mapper.ArticleMapper;
import com.example.day1.mapper.CommentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.List;

@Service
public class CommentService {
    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private ArticleService articleService;


    /**
     * 获取文章评论（楼中楼结构）
     * 先查顶级评论，再查每个顶级评论的回复
     */
    public List<Comment> getComments(Integer articleId) {
        List<Comment> topComments = commentMapper.findTopLevelComments(articleId);
        for (Comment top : topComments) {
            List<Comment> replies = commentMapper.findReplies(top.getId());
            top.setReplies(replies);
        }
        return topComments;
    }

    /**
     * 发布评论
     */
    public Integer addComment(Integer articleId, Integer userId, Integer parentId, String content) {
        Comment comment = new Comment();
        comment.setArticleId(articleId);
        comment.setUserId(userId);
        comment.setParentId(parentId);
        comment.setContent(content);
        commentMapper.insert(comment);
        // 原子更新文章评论数
        articleMapper.incrementCommentCount(articleId);
        return comment.getId();
    }

    /**
     * 删除评论（带权限校验）
     * 权限规则：
     * - 文章作者可以删任何评论
     * - 顶级评论作者（楼主）删除自己评论时，整个楼消失
     * - 普通用户只能删自己的评论
     */

    public boolean deleteComment(Integer commentId, Integer userId) {
        Comment comment = commentMapper.findById(commentId);
        if (comment == null) {
            return false;
        }

        // 查文章归属
        Article article = articleMapper.findById(comment.getArticleId());
        if (article == null) {
            return false;
        }

        boolean isArticleOwner = article.getUserId().equals(userId);
        boolean isCommentOwner = comment.getUserId().equals(userId);

        // 文章作者可以删任何评论
        if (isArticleOwner) {
            commentMapper.deleteWithReplies(commentId);
            articleService.decrementCommentCount(comment.getArticleId());
            return true;
        }

        // 评论作者只能删自己的
        if (isCommentOwner) {
            commentMapper.deleteWithReplies(commentId);
            articleService.decrementCommentCount(comment.getArticleId());
            return true;
        }

        return false;
    }
}
