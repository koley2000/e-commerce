package com.pravat.e_commerce.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddressResponse {
    private UUID id;

    @NotBlank(message = "Street cannot be blank")
    private String street;
    
    @NotBlank(message = "City cannot be blank")
    private String city;
    
    @NotBlank(message = "State cannot be blank")
    private String state;
    
    @NotNull(message = "Zip code cannot be null")
    @Positive(message = "Zip code must be positive")
    private Long zipCode;
    
    @NotBlank(message = "Country cannot be blank")
    private String country;

    // Useful to expose ownership without serializing the full User entity
    private UUID userId;
}
