package com.ayushbhagat.airbnb.controller;


import com.ayushbhagat.airbnb.dto.HotelDto;
import com.ayushbhagat.airbnb.service.HotelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/hotels")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Admin Hotel Management")
public class HotelController {
    private final HotelService hotelService;

    @PostMapping
    @Operation(
            summary = "Create a new hotel",
            description = "Creates a new hotel with the provided details. The hotel will be created in an inactive state and must be activated separately."
    )
    public ResponseEntity<HotelDto> createNewHotel(@RequestBody HotelDto hotelDto) {
        log.info("Attempting to save hotel {}", hotelDto);
        HotelDto hotel = hotelService.createNewHotel(hotelDto);
        return new ResponseEntity<>(hotel, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get hotel by ID",
            description = "Retrieves the details of a hotel by its unique ID. Returns 404 if the hotel does not exist."
    )
    public ResponseEntity<HotelDto> getHotelById(@PathVariable String id) {
        log.info("Attempting to get hotel by id: {}", id);
        HotelDto hotel = hotelService.getHotelById(id);
        return new ResponseEntity<>(hotel, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update hotel by ID",
            description = "Updates the details of an existing hotel by its unique ID. All fields will be updated based on the provided HotelDto. Returns 404 if the hotel does not exist."
    )
    public ResponseEntity<HotelDto> updateHotelById(@PathVariable String id, @RequestBody HotelDto hotelDto) {
        log.info("Attempting to update hotel with id: {}", id);
        HotelDto hotel = hotelService.updateHotelById(id, hotelDto);
        return new ResponseEntity<>(hotel, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete hotel by ID",
            description = "Deletes a hotel by its unique ID. Returns 204 No Content if the deletion is successful, or 404 if the hotel does not exist."
    )
    public ResponseEntity<Void> deleteHotelById(@PathVariable String id) {
        log.info("Attempting to delete hotel by id: {}", id);
        hotelService.deleteHotelById(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}")
    @Operation(
            summary = "Activate hotel by ID",
            description = "Activates a hotel by its unique ID. An active hotel is available for booking. Returns 204 No Content if the activation is successful, or 404 if the hotel does not exist."
    )
    public ResponseEntity<Void> activateHotel(@PathVariable String id) {
        log.info("Attempting to activate hotel by id: {}", id);
        hotelService.activateHotelById(id);
        return ResponseEntity.noContent().build();
    }
}
