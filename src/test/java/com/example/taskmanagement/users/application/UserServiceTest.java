package com.example.taskmanagement.users.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.taskmanagement.users.domain.User;
import com.example.taskmanagement.users.domain.UserNotFoundException;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class UserServiceTest {

    private static final OffsetDateTime NOW = OffsetDateTime.parse("2026-01-01T00:00:00Z");
    private static final User TARO = new User(1, "Taro", "taro@example.com", NOW, NOW);

    private final UserService service =
            new UserService(id -> id == TARO.id() ? Optional.of(TARO) : Optional.empty());

    @Test
    void 存在するユーザーを取得できる() {
        assertThat(service.getUser(1)).isEqualTo(TARO);
    }

    @Test
    void 存在しないユーザーは例外になる() {
        assertThatThrownBy(() -> service.getUser(99)).isInstanceOf(UserNotFoundException.class);
    }
}
