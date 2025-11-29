package com.example.project.service;

import com.example.project.entity.TourCacheModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class TourCacheServiceImpl {

    private final ConcurrentHashMap<UUID, TourCacheModel> cache = new ConcurrentHashMap<>();

    public void save(TourCacheModel model) {
        if (model == null || model.getTourId() == null) {
            log.warn("Попытка сохранить пустой TourCacheModel");
            return;
        }

        cache.put(model.getTourId(), model);
        log.info("💾 TourCache: сохранён {}", model);
    }

    public Optional<TourCacheModel> findById(UUID id) {
        return Optional.ofNullable(cache.get(id));
    }

    public boolean exists(UUID id) {
        return cache.containsKey(id);
    }

    public void delete(UUID id) {
        cache.remove(id);
        log.info("🗑 TourCache: удалён id={}", id);
    }

    public void clear() {
        cache.clear();
        log.info("🧹 TourCache очищен");
    }


}

