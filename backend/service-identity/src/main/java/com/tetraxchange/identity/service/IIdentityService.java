package com.tetraxchange.identity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tetraxchange.common.Identity; // Import from common
import com.tetraxchange.identity.dto.request.LoginRequest;
import com.tetraxchange.identity.dto.request.RegisterRequest;
import com.tetraxchange.identity.dto.response.IdentityResponse;

public interface IIdentityService extends IService<Identity> {
    IdentityResponse register(RegisterRequest request);
    IdentityResponse login(LoginRequest request);
    IdentityResponse findById(Integer id);
}