package com.tetraxchange.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tetraxchange.user.mapper.UserMapper;
import com.tetraxchange.common.entity.User;
import com.tetraxchange.user.service.IUserService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
        implements IUserService {
    @Override
    @Cacheable(value = "user", key ="#id", unless = "#result == null")
    public User findById(Integer id) {
        return baseMapper.selectById(id);
    }

    @Override
    public List<User> findAll() {
        return baseMapper.selectList( null);
    }

}

