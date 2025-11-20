package com.example.project.service;

import com.example.project.entity.UserCacheModel;
import com.example.project.events.AuthBookingEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class UserCacheService {

    private final Map<UUID, UserCacheModel> cache = new ConcurrentHashMap<>();

    public void save(AuthBookingEvent event) {
        UserCacheModel model = new UserCacheModel(
                event.getUserId(),
                event.getUsername(),
                event.getEmail()
        );

        cache.put(event.getUserId(), model);

        log.info("User cached: {} ({})", model.getUsername(), model.getUserId());
    }

    public Optional<UserCacheModel> findById(UUID id) {
        return Optional.ofNullable(cache.get(id));
    }
}
