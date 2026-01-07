package com.gym.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * JWT配置类
 */
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {

    /**
     * JWT密钥
     */
    private String secretKey = "gym-secret-key-2026";

    /**
     * 过期时间（天）
     */
    private long expireDays = 7;

    /**
     * 过期时间
     */
    private Duration expireTime = Duration.ofDays(expireDays);

    /**
     * 令牌前缀
     */
    private String tokenPrefix = "Bearer ";

    /**
     * 请求头名称
     */
    private String header = "Authorization";

    /**
     * 获取完整的令牌前缀
     */
    public String getFullTokenPrefix() {
        return tokenPrefix;
    }

}
