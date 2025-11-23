package com.example.project.interfaces;


import com.example.project.entity.UserCacheModel;

import java.util.Optional;
import java.util.UUID;

public interface UserCacheService {

    void save(UserCacheModel model);

    Optional<UserCacheModel> findById(UUID id);

    boolean exists(UUID id);

    void delete(UUID id);

    void clear();
}

