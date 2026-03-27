package com.crm.websys.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "crm.jwt")
public class JwtProperties {

    /**
     * HS256 用秘密鍵（UTF-8 字节建议 ≥ 32 字符以满足 256 bit）
     */
    private String secret = "change-this-secret-to-at-least-256-bits-for-production-use-please";

    private long expirationMs = 86_400_000L;

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public long getExpirationMs() {
        return expirationMs;
    }

    public void setExpirationMs(long expirationMs) {
        this.expirationMs = expirationMs;
    }
}
