package com.example.taskmanagement.common.domain;

/** 対象が存在しないことを表す。presentation 層で 404 に変換される。 */
public abstract class ResourceNotFoundException extends RuntimeException {

    private final String code;

    protected ResourceNotFoundException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
