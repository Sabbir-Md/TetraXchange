package com.tetraxchange.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tetraxchange.common.entity.User;

import java.util.List;

public interface IUserService extends IService<User>{
    User findById(Integer id);
    List<User>findAll();
}