package com.tetraxchange.identity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tetraxchange.common.Identity; // Import from common
import com.tetraxchange.identity.dto.request.LoginRequest;
import com.tetraxchange.identity.dto.request.RegisterRequest;
import com.tetraxchange.identity.dto.response.IdentityResponse;
import com.tetraxchange.identity.mapper.IdentityMapper;
import com.tetraxchange.identity.service.IIdentityService;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
public class IdentityServiceImpl
        extends ServiceImpl<IdentityMapper, Identity>
        implements IIdentityService {

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    @Transactional
    public IdentityResponse register(RegisterRequest request) {
        Identity identity = new Identity();

        identity.setUsername(request.getUsername().trim());
        identity.setEmail(request.getEmail().trim().toLowerCase());
        identity.setPassword(passwordEncoder.encode(request.getPassword()));
        identity.setRole(request.getRole() != null ? request.getRole() : "BUYER");
        identity.setIsActive(true);
        identity.setCreatedAt(LocalDateTime.now());

        try {
            if (!save(identity)) {
                throw new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Failed to register identity"
                );
            }
        } catch (DuplicateKeyException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username or Email already exists"
            );
        }

        return toIdentityResponse(identity);
    }

    @Override
    @Transactional(readOnly = true)
    public IdentityResponse login(LoginRequest request) {
        Identity identity = lambdaQuery()
                .eq(Identity::getUsername, request.getUsernameOrEmail().trim())
                .or()
                .eq(Identity::getEmail, request.getUsernameOrEmail().trim().toLowerCase())
                .one();

        if (identity == null || !passwordEncoder.matches(request.getPassword(), identity.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid username/email or password"
            );
        }

        if (!identity.getIsActive()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Account is disabled"
            );
        }

        return toIdentityResponse(identity);
    }

    @Override
    @Transactional(readOnly = true)
    public IdentityResponse findById(Integer id) {
        Identity identity = baseMapper.selectById(id);

        if (identity == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Identity not found"
            );
        }

        return toIdentityResponse(identity);
    }

    private IdentityResponse toIdentityResponse(Identity identity) {
        IdentityResponse response = new IdentityResponse();
        response.setId(identity.getId());
        response.setUsername(identity.getUsername());
        response.setEmail(identity.getEmail());
        response.setRole(identity.getRole());
        return response;
    }
}