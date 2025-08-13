package com.future.config;

import java.util.concurrent.*;

import org.jetbrains.annotations.NotNull;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class ThreadPoolConfig {
    /**
     * 群聊消息专用线程池
     */
    @Bean("chatMessagePool")
    public ExecutorService chatMessgePool(){
        //核心线程数
        int corePoolThread= Runtime.getRuntime().availableProcessors()*2;
        //最大线程数
        int maximumPoolSize=50;
        //空闲线程最大存活时间
        Long keepAliveTime=60L;
        //任务队列：缓冲待执行的发送任务
        BlockingQueue<Runnable> workQueue=new LinkedBlockingDeque<>(1000);
        //拒绝策略
        RejectedExecutionHandler handler =new ThreadPoolExecutor.CallerRunsPolicy();
        //线程命名规则
        ThreadFactory factory=new ThreadFactory(){
            private int count=0;
            @Override
            public Thread newThread(@NotNull Runnable r) {
                Thread thread=new Thread();
                thread.setName("chat-sender-"+count++);
                return thread;
            }
        };
        return new ThreadPoolExecutor(
                corePoolThread,
                maximumPoolSize,
                keepAliveTime,
                TimeUnit.SECONDS,
                workQueue,
                factory,
                handler
        );
    }
}
