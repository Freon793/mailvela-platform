package com.mailvela.platform.mapper;

import com.mailvela.platform.entity.NewUserAccount;
import com.mailvela.platform.entity.UserAccount;
import com.mailvela.platform.mapper.projection.AccountAccess;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class UserMapperTest {

    private static final String TEST_PASSWORD = "TestOnly-2026!";
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Autowired
    private UserMapper userMapper;

    @Test
    void shouldInsertUserAndReturnGeneratedId() {
        NewUserAccount account = newAccount();
        assertNull(account.getId());
        assertFalse(userMapper.existsByUsername(account.getUsername()));
        assertFalse(userMapper.existsByEmail(account.getEmail()));

        int rows = userMapper.insert(account);

        assertEquals(1, rows);
        assertNotNull(account.getId());
        assertTrue(userMapper.existsByUsername(account.getUsername()));
        assertTrue(userMapper.existsByEmail(account.getEmail()));

        // 重新查库，验证回填的主键和登录时实际读取的密码散列。
        UserAccount saved = userMapper.findByUsername(account.getUsername());
        assertNotNull(saved);
        assertEquals(account.getId().longValue(), saved.id());
        assertTrue(encoder.matches(TEST_PASSWORD, saved.passwordHash()));
        assertEquals(new AccountAccess("user", true, true), userMapper.findAccessById(saved.id()));
    }

    @ParameterizedTest
    @CsvSource({"true, false", "false, true"})
    void shouldPersistExplicitAccountFlags(boolean active, boolean mustChangePassword) {
        NewUserAccount account = newAccount();
        account.setActive(active);
        account.setMustChangePassword(mustChangePassword);
        userMapper.insert(account);

        assertEquals(new AccountAccess("user", active, mustChangePassword), userMapper.findAccessById(account.getId()));
    }

    @Test
    void shouldRejectDuplicateUsername() {
        NewUserAccount existing = newAccount();
        userMapper.insert(existing);
        NewUserAccount duplicate = newAccount();
        duplicate.setUsername(existing.getUsername());

        assertThrows(DuplicateKeyException.class, () -> userMapper.insert(duplicate));
    }

    @Test
    void shouldRejectDuplicateEmail() {
        NewUserAccount existing = newAccount();
        userMapper.insert(existing);
        NewUserAccount duplicate = newAccount();
        duplicate.setEmail(existing.getEmail());

        assertThrows(DuplicateKeyException.class, () -> userMapper.insert(duplicate));
    }

    private NewUserAccount newAccount() {
        String username = "testuser" + UUID.randomUUID().toString().replace("-", "");
        NewUserAccount account = new NewUserAccount();
        account.setUsername(username);
        account.setEmail(username + "@example.com");
        account.setDisplayName("测试员工");
        account.setRole("user");
        account.setPasswordHash(encoder.encode(TEST_PASSWORD));
        return account;
    }
}
