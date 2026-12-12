package org.misis.tp.lab6.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.misis.tp.lab6.GameApiService;
import org.misis.tp.lab6.dto.ApiError;
import org.misis.tp.lab6.dto.GameRequests.CreateHeroRequest;
import org.misis.tp.lab6.dto.GameResponses.HeroResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/heroes")
@Tag(name = "Герои")
@ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера",
        content = @Content(schema = @Schema(implementation = ApiError.class)))
public class HeroController {

    private final GameApiService game;

    public HeroController(GameApiService game) {
        this.game = game;
    }

    @GetMapping
    @Operation(summary = "Список героев")
    @ApiResponse(responseCode = "200", description = "Список героев", useReturnTypeSchema = true)
    public List<HeroResponse> getHeroes() {
        return game.getHeroes();
    }

    @GetMapping("/{heroName}")
    @Operation(summary = "Герой, инвентарь, экипировка и достижения")
    @ApiResponse(responseCode = "200", description = "Данные героя", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "Герой не найден",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public HeroResponse getHero(@PathVariable String heroName) {
        return game.getHero(heroName);
    }

    @PostMapping
    @Operation(summary = "Создать героя")
    @ApiResponse(responseCode = "201", description = "Герой создан", useReturnTypeSchema = true,
            headers = @Header(name = "Location", description = "Адрес созданного героя", schema = @Schema(type = "string")))
    @ApiResponse(responseCode = "400", description = "Некорректный запрос или неизвестный класс героя",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "HERO_NAME_TAKEN — имя уже занято",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<HeroResponse> createHero(@Valid @RequestBody CreateHeroRequest request) {
        HeroResponse hero = game.createHero(request);
        URI location = UriComponentsBuilder.fromPath("/api/v1/heroes/{name}")
                .buildAndExpand(hero.name()).encode().toUri();
        return ResponseEntity.created(location).body(hero);
    }

}
