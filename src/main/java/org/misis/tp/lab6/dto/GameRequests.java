package org.misis.tp.lab6.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class GameRequests {

    public record CreateHeroRequest(
            @NotBlank @Size(max = 20)
            @Pattern(regexp = "[\\p{L}\\p{N} _-]+", message = "допустимы буквы, цифры, пробел, дефис и подчеркивание")
            @Schema(example = "Артур", requiredMode = Schema.RequiredMode.REQUIRED)
            String name,
            @NotBlank
            @Schema(description = "Код класса", example = "warrior", requiredMode = Schema.RequiredMode.REQUIRED)
            String heroClassCode
    ) {
    }

    public record PurchaseRequest(
            @NotBlank
            @Schema(description = "Код предмета", example = "iron-sword", requiredMode = Schema.RequiredMode.REQUIRED)
            String itemCode
    ) {
    }

    public record InventoryRequest(
            @NotNull @Min(0)
            @Schema(description = "Индекс предмета в полученном инвентаре, начиная с нуля", example = "0", requiredMode = Schema.RequiredMode.REQUIRED)
            Integer inventoryIndex
    ) {
    }

    public record ExpeditionRequest(
            @NotBlank
            @Schema(description = "Код локации", example = "forest", requiredMode = Schema.RequiredMode.REQUIRED)
            String locationCode,
            @NotBlank
            @Schema(description = "Код тактики", example = "cautious", requiredMode = Schema.RequiredMode.REQUIRED)
            String tacticCode
    ) {
    }

}
