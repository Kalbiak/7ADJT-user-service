package br.com.hackathon.userservice.adapters.in.web.handler;

import br.com.hackathon.userservice.domain.exception.BusinessException;
import br.com.hackathon.userservice.domain.exception.NotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // --------- 400: Bad Request ---------
    @ExceptionHandler({HttpMessageNotReadableException.class, IllegalArgumentException.class})
    public ResponseEntity<ApiError> handleBadRequest(Exception ex, HttpServletRequest req) {
        logWarn(HttpStatus.BAD_REQUEST, ex, req);
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiError.of(HttpStatus.BAD_REQUEST, ex.getMessage(), req.getRequestURI()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        var msg = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse("Validation error");
        logWarn(HttpStatus.BAD_REQUEST, ex, req, msg);
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiError.of(HttpStatus.BAD_REQUEST, msg, req.getRequestURI()));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraint(ConstraintViolationException ex, HttpServletRequest req) {
        logWarn(HttpStatus.BAD_REQUEST, ex, req);
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiError.of(HttpStatus.BAD_REQUEST, ex.getMessage(), req.getRequestURI()));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiError> handleMissingParam(MissingServletRequestParameterException ex, HttpServletRequest req) {
        var msg = "Missing required parameter: " + ex.getParameterName();
        logWarn(HttpStatus.BAD_REQUEST, ex, req, msg);
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiError.of(HttpStatus.BAD_REQUEST, msg, req.getRequestURI()));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
        var msg = "Invalid value for parameter '%s'".formatted(ex.getName());
        logWarn(HttpStatus.BAD_REQUEST, ex, req, msg);
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiError.of(HttpStatus.BAD_REQUEST, msg, req.getRequestURI()));
    }

    // --------- 404: Not Found (rotas e recursos estáticos) ---------
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ApiError> handleNoHandler(NoHandlerFoundException ex, HttpServletRequest req) {
        // ex.getMessage() costuma ser "No static resource ...", vamos normalizar:
        var msg = "Resource not found";
        logWarn(HttpStatus.NOT_FOUND, ex, req, msg);
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiError.of(HttpStatus.NOT_FOUND, msg, req.getRequestURI()));
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(NotFoundException ex, HttpServletRequest req) {
        logWarn(HttpStatus.NOT_FOUND, ex, req);
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiError.of(HttpStatus.NOT_FOUND, ex.getMessage(), req.getRequestURI()));
    }

    // --------- 405: Method Not Allowed ---------
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex, HttpServletRequest req) {
        var msg = "HTTP method not allowed";
        logWarn(HttpStatus.METHOD_NOT_ALLOWED, ex, req, msg);
        return ResponseEntity
                .status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(ApiError.of(HttpStatus.METHOD_NOT_ALLOWED, msg, req.getRequestURI()));
    }

    // --------- 409: Conflict / Unique constraint ---------
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDup(DataIntegrityViolationException ex, HttpServletRequest req) {
        var root = ex.getMostSpecificCause() != null ? ex.getMostSpecificCause().getMessage() : ex.getMessage();
        String msg;
        if (root != null && root.toLowerCase().contains("document")) {
            msg = "Document already in use";
        } else if (root != null && root.toLowerCase().contains("email")) {
            msg = "Email already in use";
        } else {
            msg = "Data integrity violation";
        }
        logWarn(HttpStatus.CONFLICT, ex, req, msg);
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ApiError.of(HttpStatus.CONFLICT, msg, req.getRequestURI()));
    }

    // --------- 422: Business rule ---------
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> handleBusiness(BusinessException ex, HttpServletRequest req) {
        logWarn(HttpStatus.UNPROCESSABLE_ENTITY, ex, req);
        return ResponseEntity
                .status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(ApiError.of(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage(), req.getRequestURI()));
    }

    // --------- 500: Unexpected ---------
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception ex, HttpServletRequest req) {
        // Erros não mapeados: log como ERROR com stack trace completo
        logError(HttpStatus.INTERNAL_SERVER_ERROR, ex, req);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiError.of(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), req.getRequestURI()));
    }

    // --------- helpers de log ---------
    private void logWarn(HttpStatus status, Exception ex, HttpServletRequest req) {
        logWarn(status, ex, req, ex.getMessage());
    }

    private void logWarn(HttpStatus status, Exception ex, HttpServletRequest req, String msg) {
        log.warn("[{} {}] {} -> {} - {}",
                req.getMethod(),
                req.getRequestURI(),
                status.value(),
                status.getReasonPhrase(),
                msg);
    }

    private void logError(HttpStatus status, Exception ex, HttpServletRequest req) {
        log.error("[{} {}] {} -> {} - {}",
                req.getMethod(),
                req.getRequestURI(),
                status.value(),
                status.getReasonPhrase(),
                ex.getMessage(), ex);
    }
}
