package com.yupi.usercenter.config;

import lombok.Data;
import lombok.Value;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Redisson 配置
 */
@Configuration
@EnableConfigurationProperties(RedisProperties.class)
public class RedissonConfig {


    //private String host;

    //private int port;

    private  final RedisProperties redisProperties;

    public RedissonConfig(RedisProperties redisProperties) {
        this.redisProperties = redisProperties;
    }

    @Bean
    public RedissonClient redissonClient() {

        System.out.println("===> Redis host: " + redisProperties.getHost());
        System.out.println("===> Redis port: " + redisProperties.getPort());
        System.out.println("===> Redis database: " + redisProperties.getDatabase());
        String redisAddress = String.format("redis://%s:%s", redisProperties.getHost(), redisProperties.getPort());
        // 1. 创建配置
        Config config = new Config();
        //String redisAddress = String.format("redis://%s:%s", redisProperties.getHost(), redisProperties.getPort());
        System.out.println("===> Redis 地址: " + redisAddress);
        //  使用单个Redis，没有开集群 useClusterServers()  设置地址和使用库
        config.useSingleServer().setAddress(redisAddress).setDatabase(redisProperties.getDatabase());
        // 2. 创建实例
        RedissonClient redisson = Redisson.create(config);
        return redisson;
    }
}
