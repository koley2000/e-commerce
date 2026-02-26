package com.pravat.e_commerce.dto;

import com.pravat.e_commerce.enums.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;


@Data
public class UserDto {

    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Email should be valid")
    String email;
    
    @NotBlank(message = "Name cannot be blank")
    String name;
    
    @NotNull(message = "Phone number cannot be null")
    Long phone;
    
    @NotNull(message = "Role cannot be null")
    Role role;
    
    @NotBlank(message = "Password cannot be blank")
    @Size(min = 8, message = "Password must be at least 8 characters")
    String password;
}
