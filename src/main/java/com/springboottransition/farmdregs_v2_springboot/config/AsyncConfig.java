package com.springboottransition.farmdregs_v2_springboot.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import java.util.concurrent.Executor;

@Configuration
public class AsyncConfig {

    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        //Core Threads: Active background threads waiting for job
        executor.setCorePoolSize(5);

        //Max Threads: Peak burst threads if the queue overflows
        executor.setMaxPoolSize(10);

        //Queue Capacity: Maximum tasks held in RAM without blocking new calls
        executor.setQueueCapacity(500);

        executor.setThreadNamePrefix("AgriMailThread-");
        executor.initialize();
        return executor;
    }
}
