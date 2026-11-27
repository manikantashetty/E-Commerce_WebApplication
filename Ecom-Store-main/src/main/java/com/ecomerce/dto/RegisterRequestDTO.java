package com.ecomerce.dto;

import lombok.Data;

@Data
public class RegisterRequestDTO {
    private String name;
    private String email;
    private String mobileNumber;
    private String password;
    private String address;
    private String city;
    private String state;
    private String pincode;
}
