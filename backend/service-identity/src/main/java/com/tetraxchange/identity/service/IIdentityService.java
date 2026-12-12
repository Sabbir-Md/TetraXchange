
package com.tetraxchange.identity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tetraxchange.common.Identity;

import com.tetraxchange.identity.dto.request.LoginRequest;
import com.tetraxchange.identity.dto.request.RegisterRequest;
import com.tetraxchange.identity.dto.request.ChangeUsernameRequest;

import com.tetraxchange.identity.dto.response.IdentityResponse;

public interface IIdentityService extends IService<Identity> {

    IdentityResponse register(
            RegisterRequest request
    );

    IdentityResponse login(
            LoginRequest request
    );

    IdentityResponse findById(
            Integer id
    );

    void changePassword(
            Integer id,
            String currentPassword,
            String newPassword
    );

    IdentityResponse changeUsername(
            Integer id,
            ChangeUsernameRequest request
    );
}
