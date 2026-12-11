package com.tetraxchange.user.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserAddressResponse {

    private Long id;
    private String recipientName;
    private String phoneNumber;
    private String country;
    private String province;
    private String city;
    private String district;
    private String streetAddress;
    private String postalCode;
    private Boolean isDefault;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}