package com.ayushbhagat.airbnb.service;

import com.ayushbhagat.airbnb.dto.RoomDto;


import java.util.List;

public interface RoomService {
    RoomDto createNewRoom(RoomDto roomDto);

    List<RoomDto> getAllRoomsInHotel(String id);

    RoomDto getRoomById(String id);

    void deleteRoomById(String roomId);
}
