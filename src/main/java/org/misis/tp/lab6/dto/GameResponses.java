package org.misis.tp.lab6.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public class GameResponses {

    @Schema(requiredProperties = {"code", "name", "bonusDamage", "bonusDefense", "bonusPrice"})
    public record EnchantmentResponse(
            String code,
            String name,
            int bonusDamage,
            double bonusDefense,
            int bonusPrice
    ) {
    }

    @Schema(requiredProperties = {"code", "name", "type", "description", "price", "sellPrice", "damage", "minDamage", "maxDamage", "criticalChance", "defense", "enchantments"})
    public record ItemResponse(
            String code,
            String name,
            @Schema(allowableValues = {"weapon", "armor"})
            String type,
            String description,
            @Schema(description = "Цена покупки в золоте")
            int price,
            @Schema(description = "Сколько золота герой получит при продаже")
            int sellPrice,
            @Schema(description = "Базовый урон оружия", types = {"integer", "null"})
            Integer damage,
            @Schema(description = "Минимальный урон оружия при обычном ударе", types = {"integer", "null"})
            Integer minDamage,
            @Schema(description = "Максимальный урон оружия при обычном ударе", types = {"integer", "null"})
            Integer maxDamage,
            @Schema(description = "Вероятность критического удара для лука, от 0 до 1", types = {"number", "null"})
            Double criticalChance,
            @Schema(description = "Доля урона, которую поглощает броня, от 0 до 1", types = {"number", "null"})
            Double defense,
            List<EnchantmentResponse> enchantments
    ) {
    }

    @Schema(requiredProperties = {"inventoryIndex", "item"})
    public record InventoryEntryResponse(
            @Schema(description = "Позиция предмета в инвентаре, начиная с нуля")
            int inventoryIndex,
            ItemResponse item
    ) {
    }

    @Schema(requiredProperties = {"code", "name", "description"})
    public record AchievementResponse(
            String code,
            String name,
            String description
    ) {
    }

    @Schema(requiredProperties = {"name", "heroClassCode", "heroClassName", "level", "levelDamageBonus", "evasion", "barrier", "health", "maxHealth", "experience", "experienceToNextLevel", "gold", "weapon", "armor", "inventory", "achievements"})
    public record HeroResponse(
            @Schema(description = "Уникальное имя героя, по которому к нему обращаются в API")
            String name,
            @Schema(description = "Код класса героя из ответа GET /api/v1/hero-classes")
            String heroClassCode,
            String heroClassName,
            int level,
            @Schema(description = "Прибавка за уровень героя к урону оружия")
            int levelDamageBonus,
            @Schema(description = "Вероятность уклонения на текущем уровне, от 0 до 1")
            double evasion,
            @Schema(description = "Сколько урона барьер может поглотить за бой")
            int barrier,
            int health,
            int maxHealth,
            @Schema(description = "Опыт, накопленный на текущем уровне")
            int experience,
            @Schema(description = "Порог опыта для перехода на следующий уровень")
            int experienceToNextLevel,
            int gold,
            ItemResponse weapon,
            ItemResponse armor,
            List<InventoryEntryResponse> inventory,
            List<AchievementResponse> achievements
    ) {
    }

    @Schema(requiredProperties = {"code", "name", "baseHealth", "evasion", "barrier", "starterKit"})
    public record HeroClassResponse(
            @Schema(description = "Код класса для запроса создания героя")
            String code,
            String name,
            int baseHealth,
            @Schema(description = "Вероятность уклонения от удара, от 0 до 1")
            double evasion,
            @Schema(description = "Начальная прочность магического барьера")
            int barrier,
            List<ItemResponse> starterKit
    ) {
    }

    @Schema(requiredProperties = {"code", "name", "recommendedLevel"})
    public record LocationResponse(
            @Schema(description = "Код локации для запроса экспедиции")
            String code,
            String name,
            int recommendedLevel
    ) {
    }

    @Schema(requiredProperties = {"code", "name", "description"})
    public record TacticResponse(
            @Schema(description = "Код тактики для запроса экспедиции")
            String code,
            String name,
            String description
    ) {
    }

    @Schema(description = "Результат покупки или продажи предмета", requiredProperties = {"item", "goldChange", "hero"})
    public record TradeResponse(
            ItemResponse item,
            @Schema(description = "Изменение золота героя. При покупке отрицательное, при продаже положительное.")
            int goldChange,
            @Schema(description = "Состояние героя после сделки")
            HeroResponse hero
    ) {
    }

    @Schema(description = "Экипированный предмет и состояние героя после смены снаряжения", requiredProperties = {"item", "hero"})
    public record EquipmentChangeResponse(
            ItemResponse item,
            HeroResponse hero
    ) {
    }

    @Schema(description = "Участник сражения в отчете об экспедиции", requiredProperties = {"code", "name", "maxHealth"})
    public record ParticipantResponse(
            @Schema(description = "Код класса героя или вида противника")
            String code,
            String name,
            int maxHealth
    ) {
    }

    @Schema(description = "Одно событие сражения", requiredProperties = {"round", "type", "source", "target", "amount", "targetHealthAfter"})
    public record BattleEventResponse(
            int round,
            @Schema(allowableValues = {"hit", "critical_hit", "evade", "absorb", "power_strike", "defend", "death"})
            String type,
            @Schema(allowableValues = {"hero", "enemy"})
            String source,
            @Schema(allowableValues = {"hero", "enemy"})
            String target,
            @Schema(description = "Нанесенный урон для hit и critical_hit, поглощенный урон для absorb. Для остальных событий 0.")
            int amount,
            @Schema(description = "Здоровье цели после события. Для power_strike и defend поле не используется.")
            int targetHealthAfter
    ) {
    }

    @Schema(description = "Исход сражения и последовательность событий в ней", requiredProperties = {"hero", "enemy", "outcome", "events"})
    public record BattleResponse(
            ParticipantResponse hero,
            ParticipantResponse enemy,
            @Schema(description = "Результат сражения для героя", allowableValues = {"victory", "defeat"})
            String outcome,
            @Schema(description = "События в порядке их возникновения")
            List<BattleEventResponse> events
    ) {
    }

    @Schema(description = "Изменения по итогам экспедиции", requiredProperties = {"experience", "gold", "loot", "levelsGained"})
    public record RewardsResponse(
            int experience,
            @Schema(description = "Изменение золота за поход. При поражении герой может потерять золото.")
            int gold,
            @Schema(description = "Добыча за поход. Если предмет не выпал, список пуст.")
            List<ItemResponse> loot,
            int levelsGained
    ) {
    }

    @Schema(description = "Отчет о завершенной экспедиции", requiredProperties = {"seed", "locationCode", "tacticCode", "battle", "rewards"})
    public record ExpeditionResponse(
            @Schema(description = "Начальное значение генератора случайных чисел для этой экспедиции", example = "42")
            String seed,
            String locationCode,
            String tacticCode,
            BattleResponse battle,
            RewardsResponse rewards
    ) {
    }

    @Schema(description = "Отчет об экспедиции и состояние героя после нее", requiredProperties = {"expedition", "hero"})
    public record ExpeditionResultResponse(
            ExpeditionResponse expedition,
            HeroResponse hero
    ) {
    }

}
