package com.example.taskmanagement.users.domain;

import com.example.taskmanagement.common.domain.ConflictException;

public class EmailAlreadyUsedException extends ConflictException {

    private static final String CODE = "EMAIL_ALREADY_USED";

    public EmailAlreadyUsedException(final String email) {
        super(CODE, String.format("Email '%s' is already used.", email));
    } 
}
