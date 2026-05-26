package com.alaminhossainrifat.fraud_investigator_backend.dto;

import com.alaminhossainrifat.fraud_investigator_backend.entity.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank
    private String name;

    @Email
    @NotBlank
    private String email;

    @NotBlank
    private String password;

    private User.Role role;
}