package org.misis.tp.lab6.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.misis.tp.lab6.GameApiService;
import org.misis.tp.lab6.dto.ApiError;
import org.misis.tp.lab6.dto.GameRequests.ExpeditionRequest;
import org.misis.tp.lab6.dto.GameRequests.InventoryRequest;
import org.misis.tp.lab6.dto.GameRequests.PurchaseRequest;
import org.misis.tp.lab6.dto.GameResponses.EquipmentChangeResponse;
import org.misis.tp.lab6.dto.GameResponses.ExpeditionResponse;
import org.misis.tp.lab6.dto.GameResponses.ExpeditionResultResponse;
import org.misis.tp.lab6.dto.GameResponses.TradeResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/heroes/{heroName}")
@Tag(name = "Игра")
@ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера",
        content = @Content(schema = @Schema(implementation = ApiError.class)))
@ApiResponse(responseCode = "404", description = "Герой не найден",
        content = @Content(schema = @Schema(implementation = ApiError.class)))
public class GameplayController {

    private final GameApiService game;

    public GameplayController(GameApiService game) {
        this.game = game;
    }

    @PostMapping("/purchases")
    @Operation(summary = "Купить предмет")
    @ApiResponse(responseCode = "200", description = "Предмет куплен", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "409", description = "INSUFFICIENT_GOLD — недостаточно золота",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public TradeResponse buy(
            @PathVariable String heroName,
            @Valid @RequestBody PurchaseRequest request
    ) {
        return game.buy(heroName, request);
    }

    @PostMapping("/sales")
    @Operation(summary = "Продать предмет из инвентаря")
    @ApiResponse(responseCode = "200", description = "Предмет продан", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некорректный запрос или индекс предмета",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public TradeResponse sell(
            @PathVariable String heroName,
            @Valid @RequestBody InventoryRequest request
    ) {
        return game.sell(heroName, request);
    }

    @PostMapping("/equipment-changes")
    @Operation(summary = "Экипировать предмет", description = "Предыдущий экипированный предмет возвращается в инвентарь.")
    @ApiResponse(responseCode = "200", description = "Предмет экипирован", useReturnTypeSchema = true)
    public EquipmentChangeResponse equip(
            @PathVariable String heroName,
            @Valid @RequestBody InventoryRequest request
    ) {
        return game.equip(heroName, request);
    }

    @PostMapping("/expeditions")
    @Operation(summary = "Провести экспедицию")
    @ApiResponse(responseCode = "200", description = "Экспедиция завершена", useReturnTypeSchema = true)
    public ExpeditionResultResponse explore(
            @PathVariable String heroName,
            @Valid @RequestBody ExpeditionRequest request
    ) {
        return game.explore(heroName, request);
    }

    @GetMapping("/expeditions")
    @Operation(summary = "Журнал экспедиций")
    @ApiResponse(responseCode = "200", description = "Журнал экспедиций", useReturnTypeSchema = true)
    public List<ExpeditionResponse> getJournal(@PathVariable String heroName) {
        return game.getJournal(heroName);
    }

}
