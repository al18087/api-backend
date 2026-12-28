package com.example.taskmanagement.users.domain;

import java.time.OffsetDateTime;

public record User(long id, String name, String email, OffsetDateTime createdAt, OffsetDateTime updatedAt) {
}
