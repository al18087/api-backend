package com.example.taskmanagement.users.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.taskmanagement.common.domain.Page;
import com.example.taskmanagement.users.domain.User;
import com.example.taskmanagement.users.domain.UserNotFoundException;
import com.example.taskmanagement.users.domain.UserRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class UserServiceTest {

    private static final OffsetDateTime NOW = OffsetDateTime.parse("2026-01-01T00:00:00Z");
    private static final User TARO = new User(1, "Taro", "taro@example.com", NOW, NOW);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final UserService service = new UserService(userRepository);

    @Test
    void ユーザーを作成できる() {
        when(userRepository.create("Taro", "taro@example.com")).thenReturn(TARO);
        assertThat(service.createUser("Taro", "taro@example.com")).isEqualTo(TARO);
    }

    @Test
    void 存在するユーザーを取得できる() {
        when(userRepository.findById(1)).thenReturn(Optional.of(TARO));
        assertThat(service.getUser(1)).isEqualTo(TARO);
    }

    @Test
    void 存在しないユーザーは例外になる() {
        when(userRepository.findById(99)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getUser(99)).isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void ユーザーを更新できる() {
        when(userRepository.update(1, "Taro", "taro@example.com")).thenReturn(Optional.of(TARO));
        assertThat(service.updateUser(1, "Taro", "taro@example.com")).isEqualTo(TARO);
    }

    @Test
    void 存在しないユーザーを更新すると例外になる() {
        when(userRepository.update(99, "Taro", "taro@example.com")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.updateUser(99, "Taro", "taro@example.com"))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void ユーザー一覧を総件数とあわせて取得できる() {
        when(userRepository.listUsers(1, 20)).thenReturn(List.of(TARO));
        when(userRepository.count()).thenReturn(21L);
        assertThat(service.listUsers(1, 20)).isEqualTo(new Page<>(List.of(TARO), 1, 20, 21));
    }
}
