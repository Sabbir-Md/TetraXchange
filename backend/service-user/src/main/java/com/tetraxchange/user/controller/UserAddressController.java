package com.tetraxchange.user.controller;

import com.tetraxchange.common.Result;
import com.tetraxchange.user.dto.request.UserAddressRequest;
import com.tetraxchange.user.dto.response.UserAddressResponse;
import com.tetraxchange.user.service.IUserAddressService;
import jakarta.annotation.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user/addresses")
public class UserAddressController {

    @Resource
    private IUserAddressService addressService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Result<UserAddressResponse> create(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody UserAddressRequest request) {
        return Result.success(addressService.create(identityId(jwt), request));
    }

    @GetMapping
    public Result<List<UserAddressResponse>> findAll(@AuthenticationPrincipal Jwt jwt) {
        return Result.success(addressService.findAll(identityId(jwt)));
    }

    @GetMapping("/{id}")
    public Result<UserAddressResponse> find(
            @AuthenticationPrincipal Jwt jwt, @PathVariable("id") Long id) {
        return Result.success(addressService.find(identityId(jwt), id));
    }

    @PutMapping("/{id}")
    public Result<UserAddressResponse> update(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("id") Long id,
            @RequestBody UserAddressRequest request) {
        return Result.success(addressService.update(identityId(jwt), id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @AuthenticationPrincipal Jwt jwt, @PathVariable("id") Long id) {
        addressService.delete(identityId(jwt), id);
        return Result.success(null);
    }

    @PutMapping("/{id}/default")
    public Result<UserAddressResponse> setDefault(
            @AuthenticationPrincipal Jwt jwt, @PathVariable("id") Long id) {
        return Result.success(addressService.setDefault(identityId(jwt), id));
    }

    private Integer identityId(Jwt jwt) {
        return Integer.valueOf(jwt.getSubject());
    }
}