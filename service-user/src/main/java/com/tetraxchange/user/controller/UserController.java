package com.tetraxchange.user.controller;

import com.tetraxchange.common.entity.Result;
import com.tetraxchange.common.entity.User;
import com.tetraxchange.user.service.IUserService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/user")
public class UserController {
    @Resource
    private IUserService userService;

    @GetMapping("/Find/{id}")
    public Result<User>findById(@PathVariable Integer id){
        return Result.success(userService.findById(id));
    }

    @GetMapping("/FindAll")
    public Result<List<User>> findAll(){
        return Result.success(userService.findAll());
    }

    @GetMapping("/port")
    public Result<Integer> port(@Value("${server.port}")int port){
        return Result.success(port);
    }
}
