package com.example.taskmanagement.common.domain;

/**
 * 既存のデータと衝突する場合にスローされる例外。HTTP ステータスコード 409 に対応する。
 */
public abstract class ConflictException extends RuntimeException {

    private final String code;

    protected ConflictException(final String code, final String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
