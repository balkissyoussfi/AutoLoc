package tn.esprit.autoloc.web;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import tn.esprit.autoloc.exception.MultipleChoicesException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final ZoneId ZONE = ZoneId.of("Africa/Tunis");

    @ExceptionHandler({ResourceNotFoundException.class, NoSuchElementException.class})
    public ResponseEntity<ErrorResponse> handleResourceNotFound(RuntimeException ex,
                                                                HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage(), request);
    }

    @ExceptionHandler(MultipleChoicesException.class)
    public ResponseEntity<ErrorResponse> handleMultipleChoices(MultipleChoicesException ex,
                                                               HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, "Conflict", ex.getMessage(), request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(IllegalArgumentException ex,
                                                          HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage(), request);
    }

    /**
     * Renvoie à l'appelant le détail des violations de validation (étape 17)
     * afin qu'elles puissent être affichées côté client.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex,
                                                          HttpServletRequest request) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> fieldError.getField() + " : " + fieldError.getDefaultMessage())
                .toList();
        String message = details.isEmpty()
                ? "Les données envoyées sont invalides."
                : String.join(" | ", details);
        return build(HttpStatus.BAD_REQUEST, "Bad Request", message, details, request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleMalformedJson(HttpMessageNotReadableException ex,
                                                             HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "Bad Request",
                "Le corps de la requête est mal formé ou contient une valeur invalide.", request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneralException(Exception ex,
                                                                HttpServletRequest request) {
        log.error("Unhandled exception on {}", request.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error",
                "Une erreur interne est survenue.", request);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String reason,
                                                String message, HttpServletRequest request) {
        return build(status, reason, message, List.of(), request);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String reason, String message,
                                                List<String> details, HttpServletRequest request) {
        ErrorResponse error = new ErrorResponse(LocalDateTime.now(ZONE), status.value(),
                reason, message, request.getRequestURI(), details);
        return new ResponseEntity<>(error, status);
    }
}
