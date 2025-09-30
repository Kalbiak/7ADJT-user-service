package br.com.hackathon.userservice.adapters.in.web.handler;

import br.com.hackathon.userservice.domain.exception.BusinessException;
import br.com.hackathon.userservice.domain.exception.NotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private MockHttpServletRequest request;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        request = new MockHttpServletRequest();
        request.setMethod("GET");
        request.setRequestURI("/users/42");
    }

    @Test
    void handleBadRequest_httpMessageNotReadable() {
        HttpMessageNotReadableException ex = new HttpMessageNotReadableException("malformed json", (HttpInputMessage) null);
        ResponseEntity<ApiError> resp = handler.handleBadRequest(ex, request);
        assertEquals(400, resp.getStatusCode().value());
        assertNotNull(resp.getBody());
    }

    @Test
    void handleBadRequest_illegalArgument() {
        IllegalArgumentException ex = new IllegalArgumentException("invalid arg");
        ResponseEntity<ApiError> resp = handler.handleBadRequest(ex, request);
        assertEquals(400, resp.getStatusCode().value());
        assertNotNull(resp.getBody());
    }

    @Test
    void handleValidation_methodArgumentNotValid() {
        BindingResult binding = Mockito.mock(BindingResult.class);
        List<FieldError> fieldErrors = List.of(
                new FieldError("user", "name", "must not be blank"),
                new FieldError("user", "email", "must be a well-formed email address")
        );
        Mockito.when(binding.getFieldErrors()).thenReturn(fieldErrors);

        MethodArgumentNotValidException ex = Mockito.mock(MethodArgumentNotValidException.class);
        Mockito.when(ex.getBindingResult()).thenReturn(binding);

        ResponseEntity<ApiError> resp = handler.handleValidation(ex, request);
        assertEquals(400, resp.getStatusCode().value());
        assertNotNull(resp.getBody());
    }

    @Test
    void handleConstraint_constraintViolation() {
        ConstraintViolationException ex = new ConstraintViolationException("constraint violated", Collections.emptySet());
        ResponseEntity<ApiError> resp = handler.handleConstraint(ex, request);
        assertEquals(400, resp.getStatusCode().value());
        assertNotNull(resp.getBody());
    }

    @Test
    void handleMissingParam_missingParam() throws Exception {
        MissingServletRequestParameterException ex =
                new MissingServletRequestParameterException("page", "int");
        ResponseEntity<ApiError> resp = handler.handleMissingParam(ex, request);
        assertEquals(400, resp.getStatusCode().value());
        assertNotNull(resp.getBody());
    }

    @Test
    void handleTypeMismatch_typeMismatch() {
        MethodArgumentTypeMismatchException ex =
                new MethodArgumentTypeMismatchException("abc", Integer.class, "page", null, null);
        ResponseEntity<ApiError> resp = handler.handleTypeMismatch(ex, request);
        assertEquals(400, resp.getStatusCode().value());
        assertNotNull(resp.getBody());
    }

    @Test
    void handleNoHandler_notFoundStatic() throws Exception {
        NoHandlerFoundException ex = new NoHandlerFoundException("GET", "/static/file.css", HttpHeaders.EMPTY);
        ResponseEntity<ApiError> resp = handler.handleNoHandler(ex, request);
        assertEquals(404, resp.getStatusCode().value());
        assertNotNull(resp.getBody());
    }

    @Test
    void handleNotFound_domainNotFound() {
        NotFoundException ex = new NotFoundException("User not found");
        ResponseEntity<ApiError> resp = handler.handleNotFound(ex, request);
        assertEquals(404, resp.getStatusCode().value());
        assertNotNull(resp.getBody());
    }

    @Test
    void handleMethodNotAllowed() {
        HttpRequestMethodNotSupportedException ex = new HttpRequestMethodNotSupportedException("PATCH");
        ResponseEntity<ApiError> resp = handler.handleMethodNotAllowed(ex, request);
        assertEquals(405, resp.getStatusCode().value());
        assertNotNull(resp.getBody());
    }

    @Test
    void handleDup_documentConflictBranch() {
        Throwable mostSpecific = new RuntimeException("duplicate key value violates unique constraint on DOCUMENT column");
        DataIntegrityViolationException ex = new DataIntegrityViolationException("conflict", mostSpecific);
        ResponseEntity<ApiError> resp = handler.handleDup(ex, request);
        assertEquals(409, resp.getStatusCode().value());
        assertNotNull(resp.getBody());
    }

    @Test
    void handleDup_emailConflictBranch() {
        Throwable mostSpecific = new RuntimeException(" Unique index on EMAIL already exists ");
        DataIntegrityViolationException ex = new DataIntegrityViolationException("conflict", mostSpecific);
        ResponseEntity<ApiError> resp = handler.handleDup(ex, request);
        assertEquals(409, resp.getStatusCode().value());
        assertNotNull(resp.getBody());
    }

    @Test
    void handleDup_defaultConflictBranch() {
        Throwable mostSpecific = new RuntimeException("some other constraint");
        DataIntegrityViolationException ex = new DataIntegrityViolationException("conflict", mostSpecific);
        ResponseEntity<ApiError> resp = handler.handleDup(ex, request);
        assertEquals(409, resp.getStatusCode().value());
        assertNotNull(resp.getBody());
    }

    @Test
    void handleBusiness_unprocessable() {
        BusinessException ex = new BusinessException("Business rule violated");
        ResponseEntity<ApiError> resp = handler.handleBusiness(ex, request);
        assertEquals(422, resp.getStatusCode().value());
        assertNotNull(resp.getBody());
    }

    @Test
    void handleUnexpected_internalServerError() {
        Exception ex = new Exception("Unexpected");
        ResponseEntity<ApiError> resp = handler.handleUnexpected(ex, request);
        assertEquals(500, resp.getStatusCode().value());
        assertNotNull(resp.getBody());
    }

    @Test
    void handleDup_shouldReturnDefaultMessage_whenRootIsNull() {
        DataIntegrityViolationException ex = new DataIntegrityViolationException(null, null);

        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/users");
        ResponseEntity<ApiError> resp = new GlobalExceptionHandler().handleDup(ex, req);

        assertEquals(409, resp.getStatusCode().value());
        assertNotNull(resp.getBody());
    }

}
