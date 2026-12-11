package com.mailvela.platform.service;

import com.mailvela.platform.entity.UserAccount;
import com.mailvela.platform.mapper.UserMapper;
import com.mailvela.platform.vo.CurrentUser;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class LoginService {
    private final UserMapper userMapper;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public LoginService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public Optional<CurrentUser> authenticate(String username, String password) {
        UserAccount account = userMapper.findByUsername(username);
        if (account == null || !encoder.matches(password, account.passwordHash())) {
            return Optional.empty();
        }
        return Optional.of(new CurrentUser(account.id(), account.username()));
    }
}
