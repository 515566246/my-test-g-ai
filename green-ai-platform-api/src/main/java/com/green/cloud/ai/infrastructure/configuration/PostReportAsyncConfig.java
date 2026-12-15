package com.green.cloud.ai.infrastructure.configuration;

import com.green.cloud.ai.service.postReport.PostReportProcessService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 后评价全流程异步执行线程池配置。
 */
@Configuration
@EnableAsync
@Slf4j
public class PostReportAsyncConfig {

    @Bean("postReportExecutor")
    public Executor postReportExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(50);
        executor.setKeepAliveSeconds(120);
        executor.setThreadNamePrefix("post-report-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }

    @Bean("scadaSaveExecutor")
    public Executor scadaSaveExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(20);
        executor.setKeepAliveSeconds(120);
        executor.setThreadNamePrefix("scada-save-");
        executor.setRejectedExecutionHandler((runnable, pool) ->
                log.warn("Scada异步入库队列已满，任务被拒绝, active={}, queueSize={}",
                        pool.getActiveCount(), pool.getQueue().size()));
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(120);
        executor.initialize();
        return executor;
    }

    @Bean
    public PostReportAsyncExecutor postReportAsyncExecutor() {
        return new PostReportAsyncExecutor();
    }

    /**
     * 异步执行器：独立 Bean，避免同类内部调用 @Async 不生效。
     */
    @Slf4j
    public static class PostReportAsyncExecutor {

        @Lazy
        @Resource
        private PostReportProcessService processService;

        @Async("postReportExecutor")
        public void execute(Long postReviewId) {
            try {
                processService.executeAll(postReviewId);
            } catch (Exception e) {
                log.error("[全流程-异步] 执行异常, postReviewId={}", postReviewId, e);
            }
        }
    }
}