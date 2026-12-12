package org.misis.tp.lab6;

import org.misis.tp.lab3.combat.BattleEvent;
import org.misis.tp.lab3.combat.BattleReport;
import org.misis.tp.lab3.combat.Participant;
import org.misis.tp.lab3.game.GameFacade;
import org.misis.tp.lab3.hero.Hero;
import org.misis.tp.lab3.hero.HeroClass;
import org.misis.tp.lab3.item.Armor;
import org.misis.tp.lab3.item.Bow;
import org.misis.tp.lab3.item.Enchantment;
import org.misis.tp.lab3.item.Item;
import org.misis.tp.lab3.item.Staff;
import org.misis.tp.lab3.item.Weapon;
import org.misis.tp.lab3.location.ExpeditionReport;
import org.misis.tp.lab3.location.Location;
import org.misis.tp.lab3.location.Rewards;
import org.misis.tp.lab3.progress.Achievement;
import org.misis.tp.lab3.tactic.Tactic;
import org.misis.tp.lab6.dto.GameResponses.AchievementResponse;
import org.misis.tp.lab6.dto.GameResponses.BattleEventResponse;
import org.misis.tp.lab6.dto.GameResponses.BattleResponse;
import org.misis.tp.lab6.dto.GameResponses.EnchantmentResponse;
import org.misis.tp.lab6.dto.GameResponses.EquipmentChangeResponse;
import org.misis.tp.lab6.dto.GameResponses.ExpeditionResponse;
import org.misis.tp.lab6.dto.GameResponses.ExpeditionResultResponse;
import org.misis.tp.lab6.dto.GameResponses.HeroClassResponse;
import org.misis.tp.lab6.dto.GameResponses.HeroResponse;
import org.misis.tp.lab6.dto.GameResponses.InventoryEntryResponse;
import org.misis.tp.lab6.dto.GameResponses.ItemResponse;
import org.misis.tp.lab6.dto.GameResponses.LocationResponse;
import org.misis.tp.lab6.dto.GameResponses.ParticipantResponse;
import org.misis.tp.lab6.dto.GameResponses.RewardsResponse;
import org.misis.tp.lab6.dto.GameResponses.TacticResponse;
import org.misis.tp.lab6.dto.GameResponses.TradeResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ApiMapper {

    private final GameFacade game;

    public ApiMapper(GameFacade game) {
        this.game = game;
    }

    public HeroClassResponse toHeroClassResponse(HeroClass heroClass) {
        var starterKit = game.getStarterKit(heroClass.getCode()).stream().map(this::toItemResponse).toList();
        return new HeroClassResponse(
                heroClass.getCode(), heroClass.getDisplayName(), heroClass.getBaseHealth(),
                heroClass.getEvasion(), heroClass.getBarrier(), starterKit
        );
    }

    public LocationResponse toLocationResponse(Location location) {
        return new LocationResponse(location.getCode(), location.getDisplayName(), location.getRecommendedLevel());
    }

    public TacticResponse toTacticResponse(Tactic tactic) {
        return new TacticResponse(tactic.getCode(), tactic.getDisplayName(), tactic.getDescription());
    }

    public HeroResponse toHeroResponse(Hero hero) {
        var heroClass = hero.getHeroClass();
        var achievements = hero.getAchievements().stream().map(this::toAchievementResponse).toList();

        return new HeroResponse(
                hero.getName(), heroClass.getCode(), heroClass.getDisplayName(),
                hero.getLevel(), (hero.getLevel() - 1) * 3, heroClass.getEvasion(hero.getLevel()),
                heroClass.getBarrier(hero.getLevel()), hero.getHealth(), hero.getMaxHealth(),
                hero.getExperience(), hero.getExperienceToNextLevel(), hero.getGold(),
                toItemResponse(hero.getWeapon()), toItemResponse(hero.getArmor()),
                toInventoryEntries(hero.getInventory()), achievements
        );
    }

    private List<InventoryEntryResponse> toInventoryEntries(List<Item> items) {
        List<InventoryEntryResponse> entries = new ArrayList<>();
        for (int index = 0; index < items.size(); index++) {
            entries.add(new InventoryEntryResponse(index, toItemResponse(items.get(index))));
        }
        return List.copyOf(entries);
    }

    private AchievementResponse toAchievementResponse(Achievement achievement) {
        return new AchievementResponse(
                achievement.getCode(), achievement.getDisplayName(), achievement.getDescription()
        );
    }

    public ItemResponse toItemResponse(Item item) {
        if (item == null) {
            return null;
        }

        Integer damage = null;
        if (item instanceof Weapon weapon) {
            damage = weapon.getDamage();
        }
        Integer minDamage = damage;
        Integer maxDamage = damage;
        if (item instanceof Staff staff) {
            minDamage = staff.getMinDamage();
            maxDamage = staff.getMaxDamage();
        }

        String type = item instanceof Weapon ? "weapon" : "armor";
        Double criticalChance = item instanceof Bow bow ? bow.getCriticalChance() : null;
        Double defense = item instanceof Armor armor ? armor.getDefense() : null;
        var enchantments = item.getEnchantments().stream().map(this::toEnchantmentResponse).toList();

        return new ItemResponse(
                item.getCode(), item.getName(), type, item.getDescription(),
                item.getPrice(), game.getSellPrice(item),
                damage, minDamage, maxDamage, criticalChance, defense, enchantments
        );
    }

    private EnchantmentResponse toEnchantmentResponse(Enchantment enchantment) {
        return new EnchantmentResponse(
                enchantment.code(), enchantment.name(), enchantment.bonusDamage(),
                enchantment.bonusDefense(), enchantment.bonusPrice()
        );
    }

    public TradeResponse toTradeResponse(Item tradedItem, int goldChange, HeroResponse hero) {
        return new TradeResponse(toItemResponse(tradedItem), goldChange, hero);
    }

    public EquipmentChangeResponse toEquipmentChangeResponse(Item equippedItem, HeroResponse hero) {
        return new EquipmentChangeResponse(toItemResponse(equippedItem), hero);
    }

    public ExpeditionResultResponse toExpeditionResultResponse(ExpeditionReport report, HeroResponse hero) {
        return new ExpeditionResultResponse(toExpeditionResponse(report), hero);
    }

    public ExpeditionResponse toExpeditionResponse(ExpeditionReport report) {
        return new ExpeditionResponse(
                Long.toString(report.seed()), report.locationCode(), report.tacticCode(),
                toBattleResponse(report.battle()), toRewardsResponse(report.rewards())
        );
    }

    private BattleResponse toBattleResponse(BattleReport battle) {
        var events = battle.events().stream().map(this::toBattleEventResponse).toList();
        return new BattleResponse(
                toParticipantResponse(battle.hero()), toParticipantResponse(battle.enemy()), toApiCode(battle.outcome()), events
        );
    }

    private ParticipantResponse toParticipantResponse(Participant participant) {
        return new ParticipantResponse(participant.code(), participant.name(), participant.maxHealth());
    }

    private BattleEventResponse toBattleEventResponse(BattleEvent event) {
        return new BattleEventResponse(
                event.round(),
                toApiCode(event.type()),
                toApiCode(event.source()),
                toApiCode(event.target()),
                event.amount(),
                event.targetHealthAfter()
        );
    }

    private RewardsResponse toRewardsResponse(Rewards rewards) {
        List<ItemResponse> loot = rewards.loot() == null
                ? List.of()
                : List.of(toItemResponse(rewards.loot()));
        return new RewardsResponse(
                rewards.experience(),
                rewards.gold(),
                loot,
                rewards.levelsGained()
        );
    }

    private String toApiCode(Enum<?> value) {
        return value.name().toLowerCase(Locale.ROOT);
    }

}
