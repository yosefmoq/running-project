package com.yosefmoq.teammanagement.taskservice.exception;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class TaskServiceExceptionHandler {

  @ExceptionHandler(TaskNotFoundException.class)
  public ResponseEntity<ApiError> handleNotFound(TaskNotFoundException ex, HttpServletRequest request) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(ApiError.from(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI(), null));
  }

  @ExceptionHandler(AssignedUserNotFoundException.class)
  public ResponseEntity<ApiError> handleUserNotFound(AssignedUserNotFoundException ex, HttpServletRequest request) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(ApiError.from(HttpStatus.NOT_FOUND, "Assigned user not found", request.getRequestURI(), null));
  }

  @ExceptionHandler(UserServiceUnavailableException.class)
  public ResponseEntity<ApiError> handleUserServiceUnavailable(UserServiceUnavailableException ex,
                                                               HttpServletRequest request) {
    return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
        .body(ApiError.from(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), request.getRequestURI(), null));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
    Map<String, String> errors = new HashMap<>();
    for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
      errors.put(fieldError.getField(), fieldError.getDefaultMessage());
    }
    return ResponseEntity.badRequest()
        .body(ApiError.from(HttpStatus.BAD_REQUEST, "Validation failed", request.getRequestURI(), errors));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiError> handleGeneric(Exception ex, HttpServletRequest request) {
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(ApiError.from(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error", request.getRequestURI(), null));
  }

  private record ApiError(Instant timestamp, int status, String error, String message, String path,
                          Map<String, String> validationErrors) {

    private static ApiError from(HttpStatus status, String message, String path, Map<String, String> validationErrors) {
      return new ApiError(Instant.now(), status.value(), status.getReasonPhrase(), message, path, validationErrors);
    }
  }
}
