package pu.fmi.modelrent.web;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pu.fmi.modelrent.exception.ModelRentException;

/**
 * Превежда изключенията от бизнес логиката в HTTP статус кодове.
 *
 * <p>Без този клас всяка ModelRentException би стигнала до клиента като 500 Internal Server
 * Error, т.е. „сървърът се счупи“, дори когато просто моделът не съществува.
 *
 * <ul>
 *   <li>404 Not Found: търсеното го няма;</li>
 *   <li>400 Bad Request: заявката е грешна сама по себе си;</li>
 *   <li>409 Conflict: заявката е правилна, но текущото състояние не я позволява
 *       (квота, зает модел, грешен статус, отказана карта).</li>
 * </ul>
 */
@RestControllerAdvice
public class ApiExceptionHandler {

  @ExceptionHandler(ModelRentException.class)
  public ResponseEntity<Map<String, Object>> handle(ModelRentException e) {
    HttpStatus status = switch (e.getMessage()) {
      case "Model not found", "Job not found", "Client not found" -> HttpStatus.NOT_FOUND;
      case "Tokens must be positive", "Client is required", "Role is required",
           "Model is required" -> HttpStatus.BAD_REQUEST;
      default -> HttpStatus.CONFLICT;
    };
    // {"status": 404, "error": "Model not found"}
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("status", status.value());
    body.put("error", e.getMessage());
    return ResponseEntity.status(status).body(body);
  }
}
