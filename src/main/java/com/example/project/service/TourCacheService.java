package com.example.project.service;


import com.example.project.entity.TourCacheModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;


@Slf4j
@Service
public class TourCacheService {

    private final Map<UUID, TourCacheModel> cache = new ConcurrentHashMap<>();

    public void save(UUID id, TourCacheModel model) {
        cache.put(id, model);
        log.info("✨ Tour saved in cache: {}", model.getName());
    }

    public TourCacheModel get(UUID id) {
        return cache.get(id);
    }

    public void remove(UUID id) {
        cache.remove(id);
        log.info("❌ Tour removed from cache: {}", id);
    }

    public boolean exists(UUID id) {
        return cache.containsKey(id);
    }
    public Optional<TourCacheModel> findById(UUID id) {
        return Optional.ofNullable(cache.get(id));
    }
}


