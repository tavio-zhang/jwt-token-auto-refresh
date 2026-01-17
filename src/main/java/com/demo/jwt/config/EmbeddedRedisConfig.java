package com.demo.jwt.config;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import redis.embedded.RedisServer;

import java.io.IOException;

@Slf4j
@Configuration
public class EmbeddedRedisConfig {

    private RedisServer redisServer;

    @Value("${spring.data.redis.port:6379}")
    private int redisPort;

    // 应用启动时启动内嵌 Redis
    @PostConstruct
    public void startRedis() throws IOException {
        log.info("Starting embedded Redis on port {}", redisPort);
        redisServer = new RedisServer(redisPort);
        redisServer.start();
        log.info("Embedded Redis started successfully");
    }

    // 应用关闭时停止内嵌 Redis
    @PreDestroy
    public void stopRedis() throws IOException {
        if (redisServer != null && redisServer.isActive()) {
            log.info("Stopping embedded Redis...");
            redisServer.stop();
            log.info("Embedded Redis stopped");
        }
    }
}