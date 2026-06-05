package com.ayushbhagat.airbnb.service;

import com.ayushbhagat.airbnb.dto.HotelDto;

public interface HotelService {
    HotelDto createNewHotel(HotelDto hotelDto);

    HotelDto getHotelById(String id);

    HotelDto updateHotelById(String id, HotelDto hotelDto);

    Boolean deleteHotelById(String id);

    void activateHotelById(String id);
}
