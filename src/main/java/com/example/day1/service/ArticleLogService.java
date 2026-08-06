package com.example.day1.service;

import com.example.day1.entity.ArticleLog;
import com.example.day1.mapper.ArticleLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArticleLogService {
    @Autowired
    private ArticleLogMapper articleLogMapper;

    public void save(Integer articleId, String action, String title, String operator) {
        ArticleLog log = new ArticleLog();
        log.setArticleId(articleId);
        log.setAction(action);
        log.setTitle(title);
        log.setOperator(operator);
        articleLogMapper.insert(log);
    }

    public List<ArticleLog> selectRecent() {
        return articleLogMapper.selectRecent();
    }
}
