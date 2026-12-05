package tn.esprit.autoloc.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import jakarta.servlet.http.HttpServletRequest;
import tn.esprit.autoloc.exception.MultipleChoicesException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;

class ErrorHandlingTest {

    @Test
    void resourceNotFoundException_construitLeMessageAvecAttributEtValeur() {
        assertThat(new ResourceNotFoundException("Agence", "le nom", "Inconnue").getMessage())
                .contains("Agence", "le nom", "Inconnue");
    }

    @Test
    void multipleChoicesException_accepteUnMessageLibre() {
        assertThat(new MultipleChoicesException("message libre").getMessage())
                .isEqualTo("message libre");
    }

    @Test
    void errorResponse_sansDetails_initialiseUneListeVide() {
        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now(), 404, "Not Found", "introuvable", "/api/test");

        assertThat(response.details()).isEmpty();
    }

    @Test
    void handleGeneralException_retourne500() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/api/test");

        ResponseEntity<ErrorResponse> response = new GlobalExceptionHandler()
                .handleGeneralException(new RuntimeException("boom"), request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(500);
    }
}
