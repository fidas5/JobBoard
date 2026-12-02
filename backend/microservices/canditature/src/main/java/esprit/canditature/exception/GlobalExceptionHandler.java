
package esprit.canditature.exception;

import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 404 : candidat ou job introuvable
    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<Map<String, String>> handleNotFound(
            FeignException.NotFound ex) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "error", "Not Found",
                        "message", "Candidat ou job introuvable"
                ));
    }

    // 503 : service indisponible
    @ExceptionHandler(RetryableException.class)
    public ResponseEntity<Map<String, String>> handleUnavailable(
            RetryableException ex) {

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of(
                        "error", "Service Unavailable",
                        "message", "Service distant indisponible"
                ));
    }

    // 502 : erreur de conversion JSON
    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<Map<String, String>> handleDecode(
            DecodeException ex) {

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(Map.of(
                        "error", "Bad Gateway",
                        "message", "Erreur de conversion de la réponse JSON"
                ));
    }

    // Autres erreurs HTTP provenant des services distants
    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Map<String, String>> handleFeign(
            FeignException ex) {

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of(
                        "error", "Service Unavailable",
                        "message", "Erreur lors de l'appel du microservice distant"
                ));
    }
}
