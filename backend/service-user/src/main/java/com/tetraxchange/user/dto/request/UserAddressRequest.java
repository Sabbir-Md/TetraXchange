package com.tetraxchange.user.dto.request;

import lombok.Data;

@Data
public class UserAddressRequest {

    private String recipientName;
    private String phoneNumber;
    private String country;
    private String province;
    private String city;
    private String district;
    private String streetAddress;
    private String postalCode;
}