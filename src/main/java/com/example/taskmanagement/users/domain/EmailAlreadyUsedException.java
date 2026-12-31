package com.example.taskmanagement.users.domain;

import com.example.taskmanagement.common.domain.ConflictException;

public class EmailAlreadyUsedException extends ConflictException {

    private static final String CODE = "email_already_used";

    public EmailAlreadyUsedException(final String email) {
        super(CODE, String.format("Email '%s' is already used.", email));
    } 
}
