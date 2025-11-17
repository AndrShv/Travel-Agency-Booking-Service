package com.example.project.entity;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class UserCacheModel {
    private UUID userId;
    private String username;
    private String email;
}

