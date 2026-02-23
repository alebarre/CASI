package br.com.casi.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

  @ExceptionHandler(EntityNotFoundException.class)
  public ResponseEntity<ApiErrorDTO> handleNotFound(EntityNotFoundException e) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErrorDTO(
        404, "NOT_FOUND", e.getMessage(), OffsetDateTime.now(), null
    ));
  }

  @ExceptionHandler(FieldErrorException.class)
  public ResponseEntity<ApiErrorDTO> handleField(FieldErrorException e) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiErrorDTO(
        400, "BAD_REQUEST", e.getMessage(), OffsetDateTime.now(), e.getFieldErrors()
    ));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiErrorDTO> handleBeanValidation(MethodArgumentNotValidException e) {
    Map<String, String> fieldErrors = new LinkedHashMap<>();
    for (FieldError fe : e.getBindingResult().getFieldErrors()) {
      fieldErrors.put(fe.getField(), fe.getDefaultMessage());
    }
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiErrorDTO(
        400, "BAD_REQUEST", "Erro de validação", OffsetDateTime.now(), fieldErrors
    ));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ApiErrorDTO> handleIllegal(IllegalArgumentException e) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiErrorDTO(
        400, "BAD_REQUEST", e.getMessage(), OffsetDateTime.now(), null
    ));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiErrorDTO> handleGeneric(Exception e) {
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiErrorDTO(
        500, "INTERNAL_SERVER_ERROR", e.getMessage(), OffsetDateTime.now(), null
    ));
  }
}
