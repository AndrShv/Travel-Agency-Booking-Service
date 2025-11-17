package com.example.project.repository;

import com.example.project.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;


@Repository
public interface BookingRepository extends JpaRepository<Booking, UUID> {
}
