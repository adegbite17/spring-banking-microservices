package com.bankingapp.userservice.exception;

import java.time.Instant;
import java.util.List;

// The client only ever sees this shape. No stack traces, no exception class
// names, no SQL fragments, no internal file paths, ever.
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        List<String> details
) {
}
