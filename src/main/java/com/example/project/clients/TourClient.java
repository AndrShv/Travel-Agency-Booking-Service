package com.example.project.clients;



import com.example.project.dto.TourDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "tour-service", url = "${TOUR_SERVICE_URL}")
public interface TourClient {

    @GetMapping("/api/tours")
    List<TourDto> getAllTours();

    @GetMapping("/api/tours/{id}")
    TourDto getTourById(@PathVariable UUID id);

    @PostMapping("/api/tours")
    TourDto createTour(@RequestBody TourDto tourDto);

    @PutMapping("/api/tours/{id}")
    TourDto updateTour(@PathVariable UUID id, @RequestBody TourDto tourDto);

    @DeleteMapping("/api/tours/{id}")
    void deleteTour(@PathVariable UUID id);
}


