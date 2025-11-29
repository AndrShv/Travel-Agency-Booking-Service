package com.example.project.entity;

import lombok.Data;
import java.util.UUID;

@Data
public class UserCacheModel {
    private UUID userId;
    private String username;
    private String email;
}

