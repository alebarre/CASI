package br.com.casi.exceptions;

import java.util.Map;

public class FieldErrorException extends RuntimeException {
  private final Map<String, String> fieldErrors;

  public FieldErrorException(String message, Map<String, String> fieldErrors) {
    super(message);
    this.fieldErrors = fieldErrors;
  }

  public Map<String, String> getFieldErrors() {
    return fieldErrors;
  }
}
