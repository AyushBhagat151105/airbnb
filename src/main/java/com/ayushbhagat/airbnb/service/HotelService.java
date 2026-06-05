package com.ayushbhagat.airbnb.service;

import com.ayushbhagat.airbnb.dto.HotelDto;
import com.ayushbhagat.airbnb.entity.Hotel;

public interface HotelService {
    HotelDto createNewHotel(HotelDto hotelDto);

    HotelDto getHotelById(String id);
}
