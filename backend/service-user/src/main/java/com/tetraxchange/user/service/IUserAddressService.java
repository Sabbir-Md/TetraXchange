package com.tetraxchange.user.service;

import com.tetraxchange.user.dto.request.UserAddressRequest;
import com.tetraxchange.user.dto.response.UserAddressResponse;

import java.util.List;

public interface IUserAddressService {

    UserAddressResponse create(Integer identityId, UserAddressRequest request);

    List<UserAddressResponse> findAll(Integer identityId);

    UserAddressResponse find(Integer identityId, Long addressId);

    UserAddressResponse update(Integer identityId, Long addressId, UserAddressRequest request);

    void delete(Integer identityId, Long addressId);

    UserAddressResponse setDefault(Integer identityId, Long addressId);
}