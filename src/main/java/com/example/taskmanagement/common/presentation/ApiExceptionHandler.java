package com.example.taskmanagement.common.presentation;

import com.example.taskmanagement.api.model.ErrorResponseDto;
import com.example.taskmanagement.common.domain.ConflictException;
import com.example.taskmanagement.common.domain.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** 例外を OpenAPI で定義した ErrorResponse に変換する。 */
@RestControllerAdvice
class ApiExceptionHandler {

    @ExceptionHandler
    @ResponseStatus(HttpStatus.NOT_FOUND)
    ErrorResponseDto handle(ResourceNotFoundException e) {
        return new ErrorResponseDto(e.getCode(), e.getMessage());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.CONFLICT)
    ErrorResponseDto handle(final ConflictException e) {
        return new ErrorResponseDto(e.getCode(), e.getMessage());
    }
}
