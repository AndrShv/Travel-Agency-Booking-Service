package com.example.project.entity;

import com.example.project.enums.HotelType;
import com.example.project.enums.TourType;
import com.example.project.enums.TransferType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TourCacheModel {
    private UUID tourId;
    private String correlationId;
    private String name;
    private TourType tourType;
    private TransferType transferType;
    private HotelType hotelType;
    private BigDecimal price;
    private boolean exists;
}

