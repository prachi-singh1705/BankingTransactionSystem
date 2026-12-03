
package com.banking.system.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.validation.method.ParameterValidationResult;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

private MessageSourceResolvable createResolvable(String message) {

    MessageSourceResolvable resolvable =
            mock(MessageSourceResolvable.class);

    when(resolvable.getDefaultMessage()).thenReturn(message);

    return resolvable;
}

    @Test
    void handleIllegalArgumentShouldReturnBadRequest() {

        IllegalArgumentException exception =
                new IllegalArgumentException("Invalid amount");

        ResponseEntity<Map<String, String>> response =
                handler.handleIllegalArgument(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("FAILED", response.getBody().get("status"));
        assertEquals("Invalid amount", response.getBody().get("message"));
    }

    @Test
    void handleIllegalArgumentShouldReturnConflictForDuplicateTransaction() {

        IllegalArgumentException exception =
                new IllegalArgumentException("Duplicate transaction ID");

        ResponseEntity<Map<String, String>> response =
                handler.handleIllegalArgument(exception);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("FAILED", response.getBody().get("status"));
        assertEquals("Duplicate transaction ID",
                response.getBody().get("message"));
    }

    @Test
    void handleValidationErrorsShouldReturnDistinctMessages()
            throws Exception {

        BindingResult bindingResult = mock(BindingResult.class);

        FieldError error1 = new FieldError(
                "request", "amount", "Amount is required");

        FieldError error2 = new FieldError(
                "request", "name", "Name is required");

        FieldError error3 = new FieldError(
                "request", "anotherAmount", "Amount is required");

        when(bindingResult.getFieldErrors())
                .thenReturn(List.of(error1, error2, error3));

        MethodArgumentNotValidException exception =
                mock(MethodArgumentNotValidException.class);

        when(exception.getBindingResult()).thenReturn(bindingResult);

        ResponseEntity<Map<String, String>> response =
                handler.handleValidationErrors(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("FAILED", response.getBody().get("status"));
        assertEquals(
                "Amount is required, Name is required",
                response.getBody().get("message")
        );
    }

    @Test
    void handleValidationErrorsShouldReturnEmptyMessageWhenNoFieldErrors()
            throws Exception {

        BindingResult bindingResult = mock(BindingResult.class);

        when(bindingResult.getFieldErrors()).thenReturn(List.of());

        MethodArgumentNotValidException exception =
                mock(MethodArgumentNotValidException.class);

        when(exception.getBindingResult()).thenReturn(bindingResult);

        ResponseEntity<Map<String, String>> response =
                handler.handleValidationErrors(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("", response.getBody().get("message"));
    }

    @Test
    void handleConstraintViolationShouldReturnDistinctMessages() {

        @SuppressWarnings("unchecked")
        ConstraintViolation<Object> violation1 =
                mock(ConstraintViolation.class);

        @SuppressWarnings("unchecked")
        ConstraintViolation<Object> violation2 =
                mock(ConstraintViolation.class);

        @SuppressWarnings("unchecked")
        ConstraintViolation<Object> violation3 =
                mock(ConstraintViolation.class);

        when(violation1.getMessage()).thenReturn("Invalid account ID");
        when(violation2.getMessage()).thenReturn("Invalid amount");
        when(violation3.getMessage()).thenReturn("Invalid account ID");

        ConstraintViolationException exception =
                new ConstraintViolationException(
                        "Validation failed",
                        Set.of(violation1, violation2, violation3)
                );

        ResponseEntity<Map<String, String>> response =
                handler.handleConstraintViolation(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("FAILED", response.getBody().get("status"));
        assertEquals(
        Set.of("Invalid account ID", "Invalid amount"),
        Set.of(response.getBody().get("message").split(", "))
);
    }

    @Test
    void handleConstraintViolationShouldReturnEmptyMessageWhenNoViolations() {

        ConstraintViolationException exception =
                new ConstraintViolationException(
                        "Validation failed",
                        Set.of()
                );

        ResponseEntity<Map<String, String>> response =
                handler.handleConstraintViolation(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("", response.getBody().get("message"));
    }

    @Test
    void handleMethodValidationShouldReturnValidationMessages() {

        MessageSourceResolvable error1 =
        createResolvable("Invalid account ID");

        MessageSourceResolvable error2 =
        createResolvable("Invalid amount");

        MessageSourceResolvable error3 =
        createResolvable("Invalid account ID");
        ParameterValidationResult result1 =
                mock(ParameterValidationResult.class);

        ParameterValidationResult result2 =
                mock(ParameterValidationResult.class);

        when(result1.getResolvableErrors())
                .thenReturn(List.of(error1, error2));

        when(result2.getResolvableErrors())
                .thenReturn(List.of(error3));

        HandlerMethodValidationException exception =
                mock(HandlerMethodValidationException.class);

        when(exception.getParameterValidationResults())
                .thenReturn(List.of(result1, result2));

        ResponseEntity<Map<String, String>> response =
                handler.handleMethodValidation(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(
                "Invalid account ID, Invalid amount",
                response.getBody().get("message")
        );
    }

    @Test
    void handleMethodValidationShouldReturnDefaultMessageWhenEmpty() {

        HandlerMethodValidationException exception =
                mock(HandlerMethodValidationException.class);

        when(exception.getParameterValidationResults())
                .thenReturn(List.of());

        ResponseEntity<Map<String, String>> response =
                handler.handleMethodValidation(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(
                "Request validation failed",
                response.getBody().get("message")
        );
    }

    @Test
    void handleMethodValidationShouldIgnoreNullAndBlankMessages() {

        MessageSourceResolvable error1 = createResolvable(null);
        MessageSourceResolvable error2 = createResolvable(" ");
        MessageSourceResolvable error3 = createResolvable("Invalid amount");
        ParameterValidationResult result =
                mock(ParameterValidationResult.class);

        when(result.getResolvableErrors())
                .thenReturn(List.of(error1, error2, error3));

        HandlerMethodValidationException exception =
                mock(HandlerMethodValidationException.class);

        when(exception.getParameterValidationResults())
                .thenReturn(List.of(result));

        ResponseEntity<Map<String, String>> response =
                handler.handleMethodValidation(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid amount", response.getBody().get("message"));
    }
}
