package br.com.casi.exceptions;

import java.time.OffsetDateTime;
import java.util.Map;

public record ApiErrorDTO(
    int status,
    String error,
    String message,
    OffsetDateTime timestamp,
    Map<String, String> fieldErrors
) {}
