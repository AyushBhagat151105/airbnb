package com.ayushbhagat.airbnb.service.Impl;

import com.ayushbhagat.airbnb.dto.RoomDto;
import com.ayushbhagat.airbnb.repository.RoomRepository;
import com.ayushbhagat.airbnb.service.RoomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final ModelMapper modelMapper;

    @Override
    public RoomDto createNewRoom(RoomDto roomDto) {
        return null;
    }

    @Override
    public List<RoomDto> getAllRoomsInHotel(String id) {
        return List.of();
    }

    @Override
    public RoomDto getRoomById(String id) {
        return null;
    }

    @Override
    public void deleteRoomById(String roomId) {

    }
}
