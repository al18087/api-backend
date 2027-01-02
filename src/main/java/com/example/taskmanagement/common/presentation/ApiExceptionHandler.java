package com.example.taskmanagement.common.presentation;

import com.example.taskmanagement.api.model.ErrorResponseDto;
import com.example.taskmanagement.api.model.FieldErrorDto;
import com.example.taskmanagement.common.domain.ConflictException;
import com.example.taskmanagement.common.domain.ResourceNotFoundException;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;

/** 例外を OpenAPI で定義した ErrorResponse に変換する。 */
@RestControllerAdvice
class ApiExceptionHandler {

    @ExceptionHandler
    @ResponseStatus(HttpStatus.NOT_FOUND)
    ErrorResponseDto handle(ResourceNotFoundException e) {
        return new ErrorResponseDto(e.getCode(), e.getMessage()).details(null);
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.CONFLICT)
    ErrorResponseDto handle(final ConflictException e) {
        return new ErrorResponseDto(e.getCode(), e.getMessage()).details(null);
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ErrorResponseDto handle(final MethodArgumentNotValidException e) {
        final List<FieldErrorDto> details = e.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldErrorDto(error.getField(), error.getDefaultMessage()))
                .toList();
        return new ErrorResponseDto("VALIDATION_ERROR", "入力内容に誤りがあります").details(details);
    }

    /** クエリパラメータやパスパラメータの制約違反。 */
    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ErrorResponseDto handle(final ConstraintViolationException e) {
        final List<FieldErrorDto> details = e.getConstraintViolations().stream()
                .map(violation -> new FieldErrorDto(parameterName(violation), violation.getMessage()))
                .toList();
        return new ErrorResponseDto("VALIDATION_ERROR", "入力内容に誤りがあります").details(details);
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ErrorResponseDto handle(final MethodArgumentTypeMismatchException e) {
        return new ErrorResponseDto("INVALID_PARAMETER", e.getName() + " の形式が正しくありません").details(null);
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ErrorResponseDto handle(final HttpMessageNotReadableException e) {
        return new ErrorResponseDto("INVALID_REQUEST_BODY", "リクエストボディの形式が正しくありません").details(null);
    }

    /** パス (例: listUsers.page) の末尾にあるパラメータ名を返す。 */
    private static String parameterName(final ConstraintViolation<?> violation) {
        String name = "";
        for (final Path.Node node : violation.getPropertyPath()) {
            name = node.getName();
        }
        return name;
    }
}
