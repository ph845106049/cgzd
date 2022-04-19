package com.cgzd.domain.account.config;

import com.cgzd.domain.account.constants.PoolBeanNameKey;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

@Slf4j
@Configuration
@EnableAsync(proxyTargetClass = true)
public class ExecutorConfig {

    @Bean("default")
    public ThreadPoolTaskExecutor initDefault() {
        int processorsCount = Runtime.getRuntime().availableProcessors() * 2 + 1;
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(processorsCount);
        executor.setMaxPoolSize(processorsCount);
        executor.setQueueCapacity(50);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setThreadNamePrefix(String.format("default-{core:%s,max:%s}-", executor.getCorePoolSize(), executor.getMaxPoolSize()));
        executor.initialize();
        return executor;
    }

    @Bean(PoolBeanNameKey.KTS_SMS_POOL)
    public Executor ktsSmsPool() {
        int processorsCount = Runtime.getRuntime().availableProcessors() * 2 + 1;
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(processorsCount);
        executor.setMaxPoolSize(processorsCount);
        executor.setQueueCapacity(100);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setThreadNamePrefix(String.format("教育心理云短信通知-{core:%s,max:%s}-", executor.getCorePoolSize(), executor.getMaxPoolSize()));
        executor.initialize();
        return executor;
    }

    @Bean(PoolBeanNameKey.KTS_NOTIFY_POOL)
    public Executor ktsNotifyPool() {
        int processorsCount = Runtime.getRuntime().availableProcessors() * 2 + 1;
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(processorsCount);
        executor.setMaxPoolSize(processorsCount);
        executor.setQueueCapacity(100);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setThreadNamePrefix(String.format("教育站内通知-{core:%s,max:%s}-", executor.getCorePoolSize(), executor.getMaxPoolSize()));
        executor.initialize();
        return executor;
    }



}
