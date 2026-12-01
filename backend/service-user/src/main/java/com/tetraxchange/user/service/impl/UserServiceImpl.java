//package com.tetraxchange.user.service.impl;
//
//import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
//import com.tetraxchange.user.mapper.UserMapper;
//import com.tetraxchange.common.User;
//import com.tetraxchange.user.service.IUserService;
//import org.springframework.cache.annotation.Cacheable;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//
//@Service
//public class UserServiceImpl extends ServiceImpl<UserMapper, User>
//        implements IUserService {
//    @Override
//    @Cacheable(value = "user", key ="#id", unless = "#result == null")
//    public User findById(Integer id) {
//        return baseMapper.selectById(id);
//    }
//
//    @Override
//    public List<User> findAll() {
//        return baseMapper.selectList( null);
//    }
//
//}

package com.tetraxchange.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tetraxchange.common.User;
import com.tetraxchange.user.dto.request.CreateUserRequest;
import com.tetraxchange.user.dto.request.UpdateUserRequest;
import com.tetraxchange.user.dto.response.UserResponse;
import com.tetraxchange.user.dto.response.PublicUserResponse;
import com.tetraxchange.user.mapper.UserMapper;
import com.tetraxchange.user.service.IUserService;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UserServiceImpl
        extends ServiceImpl<UserMapper, User>
        implements IUserService {

    // ========================================
    // Create User
    // ========================================

    @Override
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {

        User user = new User();

        user.setUsername(request.getUsername().trim());
        user.setIdentityId(request.getIdentityId());
        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());
        user.setEmail(request.getEmail().trim());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setBio(request.getBio());

        try {
            if (!save(user)) {
                throw new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Failed to create user profile"
                );
            }
        } catch (DuplicateKeyException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User profile already exists"
            );
        }

        return toUserResponse(user);
    }

    // ========================================
    // Get Private User Profile
    // ========================================

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserProfile(Integer identityId) {

        User user = findByIdentityId(identityId);

        return toUserResponse(user);
    }

    // ========================================
    // Get Public User Profile
    // ========================================

    @Override
    @Transactional(readOnly = true)
    public PublicUserResponse findById(Integer id) {

        User user = baseMapper.selectById(id);

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found"
            );
        }

        return toPublicUserResponse(user);
    }

    // ========================================
    // Update User Profile
    // ========================================

    @Override
    @Transactional
    public UserResponse updateUser(
            Integer identityId,
            UpdateUserRequest request
    ) {

        User user = findByIdentityId(identityId);

        boolean updated = lambdaUpdate()
                .eq(User::getId, user.getId())

                .set(
                        request.getFirstName() != null,
                        User::getFirstName,
                        request.getFirstName()
                )

                .set(
                        request.getLastName() != null,
                        User::getLastName,
                        request.getLastName()
                )

                .set(
                        request.getPhoneNumber() != null,
                        User::getPhoneNumber,
                        request.getPhoneNumber()
                )

                .set(
                        request.getBio() != null,
                        User::getBio,
                        request.getBio()
                )

                .set(
                        request.getAvatarUrl() != null,
                        User::getAvatarUrl,
                        request.getAvatarUrl()
                )

                .set(
                        User::getIdentityId,
                        identityId
                )

                .update();

        if (!updated) {
            // Verify that the profile still exists.
            findByIdentityId(identityId);
        }

        return toUserResponse(
                findByIdentityId(identityId)
        );
    }

    // ========================================
    // Find User by Identity ID
    // ========================================

    private User findByIdentityId(Integer identityId) {

        User user = lambdaQuery()
                .eq(User::getIdentityId, identityId)
                .one();

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User profile not found"
            );
        }

        return user;
    }

    // ========================================
    // Convert Entity to Private Response DTO
    // ========================================

    private UserResponse toUserResponse(User user) {

        UserResponse response = new UserResponse();

        response.setUsername(user.getUsername());
        response.setId(user.getId());
        response.setIdentityId(user.getIdentityId());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setEmail(user.getEmail());
        response.setPhoneNumber(user.getPhoneNumber());
        response.setBio(user.getBio());
        response.setAvatarUrl(user.getAvatarUrl());

        return response;
    }

    // ========================================
    // Convert Entity to Public Response DTO
    // ========================================

    private PublicUserResponse toPublicUserResponse(User user) {

        PublicUserResponse response = new PublicUserResponse();

        response.setUsername(user.getUsername());
        response.setId(user.getId());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setBio(user.getBio());
        response.setAvatarUrl(user.getAvatarUrl());

        return response;
    }


    @Override
    @Transactional(readOnly = true)
    public List<PublicUserResponse> findAll() {

        return baseMapper.selectList(null)
                .stream()
                .map(this::toPublicUserResponse)
                .toList();
    }
}