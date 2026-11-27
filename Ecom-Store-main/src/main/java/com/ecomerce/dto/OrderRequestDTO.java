package com.ecomerce.dto;

import com.ecomerce.model.OrderRequest;
import lombok.Data;

@Data
public class OrderRequestDTO {
    private String firstName;
    private String lastName;
    private String email;
    private String mobileNo;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String paymentType;
    private String paymentMode;


    public OrderRequest toEntity() {
        OrderRequest req = new OrderRequest();
        req.setFirstName(firstName);
        req.setLastName(lastName);
        req.setEmail(email);
        req.setMobileNo(mobileNo);
        req.setAddress(address);
        req.setCity(city);
        req.setState(state);
        req.setPincode(pincode);
        req.setPaymentType(paymentType);
        req.setPaymentMode(paymentMode); // ✅ new line
        return req;
    }

}
