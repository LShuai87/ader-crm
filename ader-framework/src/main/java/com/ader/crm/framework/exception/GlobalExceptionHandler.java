package com.ader.crm.framework.exception;

import com.ader.crm.common.api.Result;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.AccountExpiredException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BadCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<String> handleBadCredentialsException(BadCredentialsException ex) {
        return Result.error(401, "Invalid username or password");
    }

    @ExceptionHandler({LockedException.class, DisabledException.class, AccountExpiredException.class})
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<String> handleAccountExceptions(RuntimeException ex) {
        return Result.error(401, ex.getMessage());
    }

    @ExceptionHandler(RuntimeException.class)
    public Result<String> handleRuntimeException(RuntimeException ex) {
        return Result.error(ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> 
            errors.put(error.getField(), error.getDefaultMessage()));
        return Result.error(400, "Validation Failed");
    }

    @ExceptionHandler(Exception.class)
    public Result<String> handleGlobalException(Exception ex) {
        return Result.error(500, "An unexpected error occurred: " + ex.getMessage());
    }
}
