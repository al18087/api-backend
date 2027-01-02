package com.example.taskmanagement.users.presentation;

import com.example.taskmanagement.api.UsersApi;
import com.example.taskmanagement.api.model.CreateUserRequestDto;
import com.example.taskmanagement.api.model.PageInfoDto;
import com.example.taskmanagement.api.model.UpdateUserRequestDto;
import com.example.taskmanagement.api.model.UserDto;
import com.example.taskmanagement.api.model.UserListResponseDto;
import com.example.taskmanagement.common.domain.Page;
import com.example.taskmanagement.users.application.UserService;
import com.example.taskmanagement.users.domain.User;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

/** 生成された UsersApi の実装。オーバーライドしていない操作は 501 を返す。 */
@RestController
class UserController implements UsersApi {

    private final UserService userService;

    UserController(UserService userService) {
        this.userService = userService;
    }

    @Override
    public ResponseEntity<UserDto> createUser(final CreateUserRequestDto createUserRequestDto) {
        final User user = userService.createUser(createUserRequestDto.getName(), createUserRequestDto.getEmail());
        return ResponseEntity.created(URI.create("/users/" + user.id())).body(toResponse(user));
    }

    @Override
    public ResponseEntity<UserDto> getUser(Long userId) {
        return ResponseEntity.ok(toResponse(userService.getUser(userId)));
    }

    @Override
    public ResponseEntity<UserDto> updateUser(final Long userId, final UpdateUserRequestDto updateUserRequestDto) {
        return ResponseEntity.ok(toResponse(userService.updateUser(userId, updateUserRequestDto.getName(), updateUserRequestDto.getEmail())));
    }

    @Override
    public ResponseEntity<UserListResponseDto> listUsers(final Integer page, final Integer size) {
        return ResponseEntity.ok(toResponseList(userService.listUsers(page, size)));
    }

    private static UserDto toResponse(User user) {
        return new UserDto(user.id(), user.name(), user.email(), user.createdAt(), user.updatedAt());
    }

    private static UserListResponseDto toResponseList(final Page<User> users) {
        final List<UserDto> items = users.items().stream().map(UserController::toResponse).toList();
        final PageInfoDto pageInfo = new PageInfoDto(
                users.page(), users.size(), users.totalElements(), users.totalPages());
        return new UserListResponseDto(items, pageInfo);
    }
}
