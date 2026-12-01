//package com.tetraxchange.user.service;
//
//import com.baomidou.mybatisplus.extension.service.IService;
//import com.tetraxchange.common.User;
//
//import java.util.List;
//
//public interface IUserService extends IService<User>{
//    User findById(Integer id);
//    List<User>findAll();
//}


package com.tetraxchange.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tetraxchange.common.User;
import com.tetraxchange.user.dto.request.CreateUserRequest;
import com.tetraxchange.user.dto.request.UpdateUserRequest;
import com.tetraxchange.user.dto.response.UserResponse;
import com.tetraxchange.user.dto.response.PublicUserResponse;

import java.util.List;

public interface IUserService extends IService<User> {

    PublicUserResponse findById(Integer id);

    List<PublicUserResponse> findAll();

    UserResponse createUser(CreateUserRequest request);

    UserResponse getUserProfile(Integer identityId);

    UserResponse updateUser(
            Integer identityId,
            UpdateUserRequest request
    );
}