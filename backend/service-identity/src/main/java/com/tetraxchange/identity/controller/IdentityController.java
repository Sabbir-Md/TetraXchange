package com.tetraxchange.identity.controller;

import com.tetraxchange.common.Result;
import com.tetraxchange.identity.dto.request.LoginRequest;
import com.tetraxchange.identity.dto.request.RegisterRequest;
import com.tetraxchange.identity.dto.response.IdentityResponse;
import com.tetraxchange.identity.service.IIdentityService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("/identity")
public class IdentityController {

    @Resource
    private IIdentityService identityService;

    @PostMapping("/Register")
    public Result<IdentityResponse> register(@RequestBody RegisterRequest request) {
        return Result.success(identityService.register(request));
    }

    @PostMapping("/Login")
    public Result<IdentityResponse> login(@RequestBody LoginRequest request) {
        return Result.success(identityService.login(request));
    }

    @GetMapping("/Find/{id}")
    public Result<IdentityResponse> findById(@PathVariable Integer id) {
        return Result.success(identityService.findById(id));
    }
}