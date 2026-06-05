package com.ayushbhagat.airbnb.dto;

import com.ayushbhagat.airbnb.entity.HotelContactInfo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RoomDto {

    private String id;

    @NotBlank(message = "Room type is required")
    @Size(min = 2, max = 50, message = "Room type must be between 2 and 50 characters")
    private String type;

    @NotNull(message = "Base price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Base price must be greater than 0")
    private BigDecimal bassPrice;

    @NotEmpty(message = "At least one room photo is required")
    private String[] photos;

    @NotEmpty(message = "At least one amenity is required")
    private String[] amenities;

    @NotNull(message = "Contact information is required")
    @Valid
    private HotelContactInfo contactInfo;

    @NotNull(message = "Total room count is required")
    @Min(value = 1, message = "Total count must be at least 1")
    private Integer totalCount;

    @NotNull(message = "Room capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    @Max(value = 20, message = "Capacity cannot exceed 20")
    private Integer capacity;
}