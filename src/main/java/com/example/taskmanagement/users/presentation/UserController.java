package com.example.taskmanagement.users.presentation;

import com.example.taskmanagement.api.UsersApi;
import com.example.taskmanagement.api.model.User;
import com.example.taskmanagement.users.application.UserService;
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
    public ResponseEntity<User> getUser(Long userId) {
        return ResponseEntity.ok(toResponse(userService.getUser(userId)));
    }

    private static User toResponse(com.example.taskmanagement.users.domain.User user) {
        return new User(user.id(), user.name(), user.email(), user.createdAt(), user.updatedAt());
    }
}
