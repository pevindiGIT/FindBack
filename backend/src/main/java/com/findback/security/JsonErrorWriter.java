package com.findback.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.findback.exception.ErrorResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;

// 401 / 403 produced inside the security filter chain use the same JSON
// shape as the controller errors.
@Component
public class JsonErrorWriter {

    private final ObjectMapper mapper;

    public JsonErrorWriter(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public void write(HttpServletResponse response, HttpStatus status,
                      String message) throws IOException {

        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        if (status == HttpStatus.UNAUTHORIZED) {
            response.setHeader("WWW-Authenticate", "Bearer");
        }

        mapper.writeValue(response.getOutputStream(), new ErrorResponse(
                Instant.now(), status.value(), status.getReasonPhrase(),
                message, null));
    }
}
