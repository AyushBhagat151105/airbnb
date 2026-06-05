package com.ayushbhagat.airbnb.service.Impl;

import com.ayushbhagat.airbnb.dto.HotelDto;
import com.ayushbhagat.airbnb.entity.Hotel;
import com.ayushbhagat.airbnb.exceptions.ResourceNotFoundException;
import com.ayushbhagat.airbnb.repository.HotelRepository;
import com.ayushbhagat.airbnb.service.HotelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class HotelServiceImpl implements HotelService {

    private final HotelRepository hotelRepository;
    private final ModelMapper modelMapper;

    @Override
    public HotelDto createNewHotel(HotelDto hotelDto) {
        log.info("Create New Hotel with name: {}", hotelDto.getName());
        Hotel hotel = modelMapper.map(hotelDto, Hotel.class);
        hotel.setActive(false);
        hotel = hotelRepository.save(hotel);
        log.info("Hotel with ID: {} has been created", hotel.getId());
        return modelMapper.map(hotel, HotelDto.class);
    }

    @Override
    public HotelDto getHotelById(String id) {
        log.info("Get Hotel with ID: {}", id);
        Hotel hotel = hotelRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: " + id));
        return modelMapper.map(hotel, HotelDto.class);
    }

    @Override
    public HotelDto updateHotelById(String id, HotelDto hotelDto) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Hotel not found with ID: " + id));

        String existingId = hotel.getId();

        modelMapper.map(hotelDto, hotel);

        hotel.setId(existingId);

        hotel = hotelRepository.save(hotel);

        return modelMapper.map(hotel, HotelDto.class);
    }

    @Override
    public Boolean deleteHotelById(String id) {
        boolean exists = hotelRepository.existsById(id);
        if (!exists)
            throw new ResourceNotFoundException("Hotel not found with ID: " + id);

        hotelRepository.deleteById(id);
        // TODO: delete the future inventories for this hotel

        return true;
    }

    @Override
    public void activateHotelById(String id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Hotel not found with ID: " + id));

        hotel.setActive(true);
//        TODO: Create inventory for all the rooms for this hotel
        hotelRepository.save(hotel);
    }
}
