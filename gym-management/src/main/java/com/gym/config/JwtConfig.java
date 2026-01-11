package com.gym.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * JWT配置类
 */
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

    public String getSecretKey() {
        return secretKey;
    }

    public long getExpireDays() {
        return expireDays;
    }

    public Duration getExpireTime() {
        return expireTime;
    }

    public String getTokenPrefix() {
        return tokenPrefix;
    }

    public String getHeader() {
        return header;
    }

    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }

    public void setExpireDays(long expireDays) {
        this.expireDays = expireDays;
        this.expireTime = Duration.ofDays(expireDays);
    }

    public void setExpireTime(Duration expireTime) {
        this.expireTime = expireTime;
    }

    public void setTokenPrefix(String tokenPrefix) {
        this.tokenPrefix = tokenPrefix;
    }

    public void setHeader(String header) {
        this.header = header;
    }
}
