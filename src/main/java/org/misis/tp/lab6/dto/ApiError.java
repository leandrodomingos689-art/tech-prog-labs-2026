package org.misis.tp.lab6.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Тело ответа при ошибке запроса", requiredProperties = {"code", "message", "fields"})
public record ApiError(
        @Schema(description = "Код причины ошибки для фронтенд-клиента", example = "INSUFFICIENT_GOLD")
        String code,
        @Schema(description = "Сообщение об ошибке для игрока")
        String message,
        @Schema(description = "Нарушения ограничений полей при ошибке с кодом VALIDATION_ERROR. При любом другом коде сервер возвращает пустой массив.")
        List<FieldError> fields
) {

    @Schema(requiredProperties = {"field", "message"})
    public record FieldError(
            @Schema(description = "Имя поля в JSON-запросе", example = "name")
            String field,
            @Schema(description = "Какое требование валидации нарушено для этого поля")
            String message
    ) {
    }

}
