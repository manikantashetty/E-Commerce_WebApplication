package com.ecomerce.model;

import java.time.LocalDateTime;
import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
public class UserDtls {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	private String name;

	private String mobileNumber;

	private String email;

	private String address;

	private String city;

	private String state;

	private String pincode;

	private String password;
	
	private String profileImage;
	
	private String role;
	
	private boolean isEnabled;
	
	private Boolean accountNonLocked;

	private Integer failedAttempt;

	private Date lockTime;
	
	private String token;
	
	@Column(name = "created_at")
	private LocalDateTime createdAt = LocalDateTime.now();

}
