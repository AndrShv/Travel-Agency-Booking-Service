package com.example.project.service;

import com.example.project.entity.UserCacheModel;
import com.example.project.interfaces.UserCacheService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class UserCacheServiceImpl implements UserCacheService {

    private final ConcurrentHashMap<UUID, UserCacheModel> cache = new ConcurrentHashMap<>();

    @Override
    public void save(UserCacheModel model) {
        if (model == null || model.getUserId() == null) {
            log.warn("Попытка сохранить пустой UserCacheModel");
            return;
        }

        cache.put(model.getUserId(), model);
        log.info("💾 UserCache: сохранён {}", model);
    }

    @Override
    public Optional<UserCacheModel> findById(UUID id) {
        return Optional.ofNullable(cache.get(id));
    }

    @Override
    public boolean exists(UUID id) {
        return cache.containsKey(id);
    }

    @Override
    public void delete(UUID id) {
        cache.remove(id);
        log.info("🗑 UserCache: удалён id={}", id);
    }

    @Override
    public void clear() {
        cache.clear();
        log.info("🧹 UserCache очищен");
    }
}
