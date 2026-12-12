package org.misis.tp.lab6.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.misis.tp.lab6.GameApiService;
import org.misis.tp.lab6.dto.ApiError;
import org.misis.tp.lab6.dto.GameResponses.HeroClassResponse;
import org.misis.tp.lab6.dto.GameResponses.ItemResponse;
import org.misis.tp.lab6.dto.GameResponses.LocationResponse;
import org.misis.tp.lab6.dto.GameResponses.TacticResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Игровой каталог", description = "Классы героев, локации, тактики и товары в магазине")
@ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера",
        content = @Content(schema = @Schema(implementation = ApiError.class)))
public class CatalogController {

    private final GameApiService game;

    public CatalogController(GameApiService game) {
        this.game = game;
    }

    @GetMapping("/hero-classes")
    @Operation(summary = "Классы героев и стартовое снаряжение")
    @ApiResponse(responseCode = "200", description = "Список классов", useReturnTypeSchema = true)
    public List<HeroClassResponse> getHeroClasses() {
        return game.getHeroClasses();
    }

    @GetMapping("/locations")
    @Operation(summary = "Локации и рекомендуемые уровни")
    @ApiResponse(responseCode = "200", description = "Список локаций", useReturnTypeSchema = true)
    public List<LocationResponse> getLocations() {
        return game.getLocations();
    }

    @GetMapping("/tactics")
    @Operation(summary = "Тактики боя")
    @ApiResponse(responseCode = "200", description = "Список тактик", useReturnTypeSchema = true)
    public List<TacticResponse> getTactics() {
        return game.getTactics();
    }

    @GetMapping("/shop/items")
    @Operation(summary = "Ассортимент магазина")
    @ApiResponse(responseCode = "200", description = "Товары в магазине", useReturnTypeSchema = true)
    public List<ItemResponse> getShop() {
        return game.getShop();
    }

}
