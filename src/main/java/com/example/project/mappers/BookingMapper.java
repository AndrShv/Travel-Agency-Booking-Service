package com.example.project.mappers;



import com.example.project.dto.BookingDto;
import com.example.project.entity.Booking;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface BookingMapper {

    @Mapping(source = "id", target = "id", qualifiedByName = "uuidToString")
    BookingDto toDto(Booking booking);

    @Mapping(source = "id", target = "id", qualifiedByName = "stringToUuid")
    Booking toEntity(BookingDto dto);

    @Named("uuidToString")
    static String uuidToString(UUID uuid) {
        return uuid != null ? uuid.toString() : null;
    }

    @Named("stringToUuid")
    static UUID stringToUuid(String id) {
        return id != null ? UUID.fromString(id) : null;
    }
}


