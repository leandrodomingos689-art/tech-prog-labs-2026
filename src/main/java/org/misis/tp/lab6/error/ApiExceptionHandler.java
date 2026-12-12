package org.misis.tp.lab6.error;

import jakarta.servlet.http.HttpServletRequest;
import org.misis.tp.lab3.core.HeroAlreadyExistsException;
import org.misis.tp.lab3.core.HeroNotFoundException;
import org.misis.tp.lab3.core.InsufficientGoldException;
import org.misis.tp.lab6.dto.ApiError;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(HeroNotFoundException.class)
    public ResponseEntity<ApiError> heroNotFound(HeroNotFoundException error) {
        return response(HttpStatus.NOT_FOUND, "HERO_NOT_FOUND", error.getMessage());
    }

    @ExceptionHandler(HeroAlreadyExistsException.class)
    public ResponseEntity<ApiError> heroExists(HeroAlreadyExistsException error) {
        return response(HttpStatus.CONFLICT, "HERO_NAME_TAKEN", error.getMessage());
    }

    @ExceptionHandler(InsufficientGoldException.class)
    public ResponseEntity<ApiError> insufficientGold(InsufficientGoldException error) {
        return response(HttpStatus.CONFLICT, "INSUFFICIENT_GOLD", error.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> unknownCode(IllegalArgumentException error) {
        return response(HttpStatus.BAD_REQUEST, "UNKNOWN_CODE", error.getMessage());
    }

    @ExceptionHandler(InventoryIndexException.class)
    public ResponseEntity<ApiError> inventoryIndex(InventoryIndexException error) {
        return response(HttpStatus.BAD_REQUEST, "INVALID_INVENTORY_INDEX", error.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validation(MethodArgumentNotValidException error) {
        List<ApiError.FieldError> fields = error.getBindingResult().getFieldErrors().stream()
                .map(field -> new ApiError.FieldError(field.getField(), field.getDefaultMessage())).toList();
        return ResponseEntity.badRequest().body(new ApiError("VALIDATION_ERROR", "Проверьте поля запроса", fields));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiError> unexpected(RuntimeException error, HttpServletRequest request) {
        LOG.error("Возникла ошибка при обработке {} {}", request.getMethod(), request.getRequestURI(), error);
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Не удалось выполнить запрос");
    }

    private ResponseEntity<ApiError> response(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(new ApiError(code, message, List.of()));
    }

}
