package com.crm.websys.service;

import com.crm.websys.dto.LoginRequest;
import com.crm.websys.dto.LoginResponse;
import com.crm.websys.entity.User;
import com.crm.websys.mapper.UserMapper;
import com.crm.websys.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserMapper userMapper;
    private final JwtService jwtService;

    public AuthService(
            AuthenticationManager authenticationManager,
            UserMapper userMapper,
            JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.userMapper = userMapper;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        User user = userMapper.findByUsername(request.getUsername());
        String token = jwtService.generateToken(user.getUsername(), user.getRole());
        return new LoginResponse(token, user.getUsername());
    }
}
