package com.example.day1.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.*;

/**
 * 线程池配置
 * 用于异步处理非核心业务（浏览量刷新、日志记录等）
 */
@Configuration
public class ThreadPoolConfig {
    /**
     * 浏览量异步刷新线程池
     *
     * 参数设计说明：
     * - corePoolSize=2：日常只需要2个线程
     * - maxPoolSize=4：高峰期最多4个
     * - keepAliveTime=30秒：多余线程空闲30秒销毁
     * - 队列容量=1000：缓冲1000个任务
     * - 拒绝策略=CallerRunsPolicy：队列满时由提交线程执行，不会丢任务但会轻微阻塞
     */
    @Bean("viewCountExecutor")
    public ExecutorService viewCountExecutor() {
        return new ThreadPoolExecutor(
                2,
                4,
                30,
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(1000),
                r -> {
                    Thread t = new Thread(r);
                    t.setName("view-count-" + t.getId());
                    t.setDaemon(true);  // 守护线程，主程序退出时自动关闭
                    return t;
                },
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

    /**
     * 通用异步任务线程池
     * 用于评论通知、关注通知等非核心业务
     */
    @Bean("commonExecutor")
    public ExecutorService commonExecutor() {
        return new ThreadPoolExecutor(
                3,
                6,
                60, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(500),
                new ThreadFactory() {
                    private int count = 0;
                    @Override
                    public Thread newThread(Runnable r) {
                        return new Thread(r, "common-task-" + (++count));
                    }
                },
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }
}
