package com.ayushbhagat.airbnb.dto;

import com.ayushbhagat.airbnb.entity.HotelContactInfo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class HotelDto {

    private String id;

    @NotBlank(message = "Hotel name is required")
    @Size(min = 3, max = 100, message = "Hotel name must be between 3 and 100 characters")
    private String name;

    @NotBlank(message = "City is required")
    @Size(min = 2, max = 50, message = "City name must be between 2 and 50 characters")
    private String city;

    @NotEmpty(message = "At least one hotel photo is required")
    private String[] photos;

    @NotEmpty(message = "At least one amenity is required")
    private String[] amenities;

    @NotNull(message = "Contact information is required")
    @Valid
    private HotelContactInfo contactInfo;

    private Boolean active;
}