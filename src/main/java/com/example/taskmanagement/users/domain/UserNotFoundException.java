package com.example.taskmanagement.users.domain;

import com.example.taskmanagement.common.domain.ResourceNotFoundException;

public class UserNotFoundException extends ResourceNotFoundException {

    public UserNotFoundException(long id) {
        super("USER_NOT_FOUND", "ユーザーが見つかりません: id=" + id);
    }
}
