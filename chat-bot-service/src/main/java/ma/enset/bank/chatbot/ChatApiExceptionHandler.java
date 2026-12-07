package ma.enset.bank.chatbot;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.io.IOException;
import java.net.ConnectException;
import java.util.Map;

@RestControllerAdvice
public class ChatApiExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,String>> validation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream().findFirst()
                .map(error -> error.getField() + " : " + error.getDefaultMessage())
                .orElse("La requête de conversation est invalide.");
        return ResponseEntity.badRequest().body(Map.of("error", message));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String,String>> handle(Exception ex) {
        if (hasCause(ex, McpServicesUnavailableException.class))
            return error(HttpStatus.SERVICE_UNAVAILABLE, "Les services métier MCP sont indisponibles. Vérifiez qu'ils sont démarrés et réessayez.");
        Throwable cause = rootCause(ex);
        if (cause instanceof RestClientResponseException responseException) {
            HttpStatusCode status = responseException.getStatusCode();
            if (status.value() == 401 || status.value() == 403)
                return error(HttpStatus.UNAUTHORIZED, "La clé OpenAI est invalide ou n'est pas autorisée.");
            if (status.value() == 429)
                return error(HttpStatus.TOO_MANY_REQUESTS, "Le quota ou la limite de requêtes OpenAI est dépassé.");
        }
        if (isMcpUnavailable(cause))
            return error(HttpStatus.SERVICE_UNAVAILABLE, "Les services métier MCP sont indisponibles. Vérifiez qu'ils sont démarrés et réessayez.");
        return error(HttpStatus.BAD_GATEWAY, "Le service de conversation n'a pas pu traiter la demande. Réessayez plus tard.");
    }

    private boolean isMcpUnavailable(Throwable cause) {
        for (Throwable current = cause; current != null; current = current.getCause()) {
            if (current instanceof ConnectException || current instanceof IOException) return true;
            String name = current.getClass().getSimpleName().toLowerCase();
            String message = current.getMessage() == null ? "" : current.getMessage().toLowerCase();
            if (name.contains("mcp") || message.contains("connection refused") || message.contains("mcp server")) return true;
        }
        return false;
    }

    private Throwable rootCause(Throwable exception) {
        Throwable current = exception;
        while (current.getCause() != null && current.getCause() != current) current = current.getCause();
        return current;
    }

    private boolean hasCause(Throwable exception, Class<? extends Throwable> type) {
        for (Throwable current = exception; current != null; current = current.getCause()) {
            if (type.isInstance(current)) return true;
        }
        return false;
    }

    private ResponseEntity<Map<String,String>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("error", message));
    }
}
