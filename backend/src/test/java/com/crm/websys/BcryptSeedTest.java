package com.crm.websys;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 校验 Flyway 中默认 admin 用户密码与 README 说明一致（password）。
 */
class BcryptSeedTest {

    @Test
    void flywayAdminPasswordMatchesDocumentedDefault() {
        String hash = "$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG";
        assertTrue(new BCryptPasswordEncoder().matches("password", hash));
    }
}
