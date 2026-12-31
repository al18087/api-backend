package com.example.taskmanagement.users.domain;

import com.example.taskmanagement.common.domain.ConflictException;

public class EmailAlreadyUsedException extends ConflictException {

    private static final String CODE = "EMAIL_ALREADY_USED";

    public EmailAlreadyUsedException() {
        super(CODE, "このメールアドレスは既に使用されています");
    } 
}
