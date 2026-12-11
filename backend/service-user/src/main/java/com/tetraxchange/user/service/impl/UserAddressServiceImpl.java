package com.tetraxchange.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.tetraxchange.common.User;
import com.tetraxchange.user.dto.request.UserAddressRequest;
import com.tetraxchange.user.dto.response.UserAddressResponse;
import com.tetraxchange.user.entity.UserAddress;
import com.tetraxchange.user.mapper.UserAddressMapper;
import com.tetraxchange.user.mapper.UserMapper;
import com.tetraxchange.user.service.IUserAddressService;
import com.tetraxchange.user.service.IUserService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UserAddressServiceImpl implements IUserAddressService {

    @Resource
    private UserAddressMapper addressMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private IUserService userService;

    @Override
    @Transactional
    public UserAddressResponse create(Integer identityId, UserAddressRequest request) {
        UserAddress address = validate(request);
        Integer userId = lockProfile(identityId);
        address.setUserId(userId);
        address.setIsDefault(addressMapper.selectCount(ownedBy(userId)) == 0);
        addressMapper.insert(address);
        return toResponse(findOwned(userId, address.getId()));
    }

    @Override
    public List<UserAddressResponse> findAll(Integer identityId) {
        Integer userId = userService.getUserProfile(identityId).getId();
        return addressMapper.selectList(ownedBy(userId)
                        .orderByDesc(UserAddress::getIsDefault)
                        .orderByAsc(UserAddress::getId))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public UserAddressResponse find(Integer identityId, Long addressId) {
        Integer userId = userService.getUserProfile(identityId).getId();
        return toResponse(findOwned(userId, addressId));
    }

    @Override
    @Transactional
    public UserAddressResponse update(
            Integer identityId, Long addressId, UserAddressRequest request) {
        UserAddress values = validate(request);
        Integer userId = lockProfile(identityId);
        findOwned(userId, addressId);

        addressMapper.update(null, Wrappers.<UserAddress>lambdaUpdate()
                .eq(UserAddress::getUserId, userId)
                .eq(UserAddress::getId, addressId)
                .set(UserAddress::getRecipientName, values.getRecipientName())
                .set(UserAddress::getPhoneNumber, values.getPhoneNumber())
                .set(UserAddress::getCountry, values.getCountry())
                .set(UserAddress::getProvince, values.getProvince())
                .set(UserAddress::getCity, values.getCity())
                .set(UserAddress::getDistrict, values.getDistrict())
                .set(UserAddress::getStreetAddress, values.getStreetAddress())
                .set(UserAddress::getPostalCode, values.getPostalCode()));

        return toResponse(findOwned(userId, addressId));
    }

    @Override
    @Transactional
    public void delete(Integer identityId, Long addressId) {
        Integer userId = lockProfile(identityId);
        UserAddress address = findOwned(userId, addressId);
        addressMapper.delete(ownedBy(userId).eq(UserAddress::getId, addressId));

        if (Boolean.TRUE.equals(address.getIsDefault())) {
            UserAddress next = addressMapper.selectOne(ownedBy(userId)
                    .orderByAsc(UserAddress::getId)
                    .last("LIMIT 1"));
            if (next != null) {
                markDefault(userId, next.getId());
            }
        }
    }

    @Override
    @Transactional
    public UserAddressResponse setDefault(Integer identityId, Long addressId) {
        Integer userId = lockProfile(identityId);
        UserAddress address = findOwned(userId, addressId);
        if (Boolean.TRUE.equals(address.getIsDefault())) {
            return toResponse(address);
        }

        addressMapper.update(null, Wrappers.<UserAddress>lambdaUpdate()
                .eq(UserAddress::getUserId, userId)
                .eq(UserAddress::getIsDefault, true)
                .set(UserAddress::getIsDefault, false));
        markDefault(userId, addressId);
        return toResponse(findOwned(userId, addressId));
    }

    private Integer lockProfile(Integer identityId) {
        User user = userMapper.selectOne(Wrappers.<User>lambdaQuery()
                .eq(User::getIdentityId, identityId)
                .last("FOR UPDATE"));
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User profile not found");
        }
        return user.getId();
    }

    private LambdaQueryWrapper<UserAddress> ownedBy(Integer userId) {
        return Wrappers.<UserAddress>lambdaQuery().eq(UserAddress::getUserId, userId);
    }

    private UserAddress findOwned(Integer userId, Long addressId) {
        if (addressId == null || addressId <= 0) {
            throw badRequest("Invalid address ID");
        }

        UserAddress address = addressMapper.selectOne(
                ownedBy(userId).eq(UserAddress::getId, addressId));
        if (address == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Address not found");
        }
        return address;
    }

    private void markDefault(Integer userId, Long addressId) {
        addressMapper.update(null, Wrappers.<UserAddress>lambdaUpdate()
                .eq(UserAddress::getUserId, userId)
                .eq(UserAddress::getId, addressId)
                .set(UserAddress::getIsDefault, true));
    }

    private UserAddress validate(UserAddressRequest request) {
        if (request == null) {
            throw badRequest("Address details are required");
        }

        UserAddress address = new UserAddress();
        address.setRecipientName(text(request.getRecipientName(), "recipientName", 100, true));

        String phone = text(request.getPhoneNumber(), "phoneNumber", 32, true);
        long digitCount = phone.chars().filter(c -> c >= '0' && c <= '9').count();
        if (!phone.matches("\\+?[0-9() -]+") || digitCount < 5 || digitCount > 20) {
            throw badRequest("Enter a valid phone number");
        }
        address.setPhoneNumber(phone);

        address.setCountry(text(request.getCountry(), "country", 100, true));
        address.setProvince(text(request.getProvince(), "province", 100, false));
        address.setCity(text(request.getCity(), "city", 100, true));
        address.setDistrict(text(request.getDistrict(), "district", 100, false));
        address.setStreetAddress(text(request.getStreetAddress(), "streetAddress", 255, true));
        address.setPostalCode(text(request.getPostalCode(), "postalCode", 20, false));
        return address;
    }

    private String text(String value, String field, int maxLength, boolean required) {
        String cleaned = value == null ? "" : value.strip();
        if (cleaned.isEmpty()) {
            if (required) {
                throw badRequest(field + " is required");
            }
            return null;
        }
        if (cleaned.length() > maxLength) {
            throw badRequest(field + " must be at most " + maxLength + " characters");
        }
        return cleaned;
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private UserAddressResponse toResponse(UserAddress address) {
        UserAddressResponse response = new UserAddressResponse();
        BeanUtils.copyProperties(address, response);
        return response;
    }
}