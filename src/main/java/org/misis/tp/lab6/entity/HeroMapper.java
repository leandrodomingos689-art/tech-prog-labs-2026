package org.misis.tp.lab6.entity;

import org.misis.tp.lab3.hero.Hero;
import org.misis.tp.lab3.hero.HeroClass;
import org.misis.tp.lab3.item.*;
import org.misis.tp.lab3.progress.Achievement;
import org.misis.tp.lab6.entity.HeroItemEntity.Slot;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class HeroMapper {
    private final ItemCatalog catalog;

    public HeroMapper(ItemCatalog catalog) {
        this.catalog = catalog;
    }

    public HeroEntity toEntity(Hero hero, Long id) {
        HeroEntity entity = new HeroEntity(id);
        entity.setName(hero.getName());
        entity.setClassCode(hero.getHeroClass().getCode());
        entity.setHeroLevel(hero.getLevel());
        entity.setExperience(hero.getExperience());
        entity.setGold(hero.getGold());
        for (Achievement achievement : hero.getAchievements()) {
            entity.getAchievements().add(achievement.getCode());
        }
        entity.addItem(toItemEntity(hero.getWeapon(), Slot.WEAPON));
        entity.addItem(toItemEntity(hero.getArmor(), Slot.ARMOR));
        for (Item item : hero.getInventory()) {
            entity.addItem(toItemEntity(item, Slot.BACKPACK));
        }
        return entity;
    }

    private HeroItemEntity toItemEntity(Item item, Slot position) {
        HeroItemEntity itemEntity = new HeroItemEntity();
        itemEntity.setItemCode(item.getCode());
        itemEntity.setSlot(position);
        for (Enchantment enchantment : item.getEnchantments()) {
            itemEntity.getEnchantments().add(enchantment.code());
        }
        return itemEntity;
    }

    public Hero toHero(HeroEntity entity) {
        Hero.Builder builder = new Hero.Builder()
                .name(entity.getName())
                .heroClass(HeroClass.byCode(entity.getClassCode()))
                .level(entity.getHeroLevel())
                .experience(entity.getExperience())
                .gold(entity.getGold())
                .achievements(entity.getAchievements().stream().map(Achievement::byCode).toList());

        List<Item> inventory = new ArrayList<>();
        for (HeroItemEntity saved : entity.getItems()) {
            Item item = toItem(saved);
            if (saved.getSlot() == Slot.WEAPON && item instanceof Weapon weapon) {
                builder.weapon(weapon);
            } else if (saved.getSlot() == Slot.ARMOR && item instanceof Armor armor) {
                builder.armor(armor);
            } else if (saved.getSlot() == Slot.BACKPACK) {
                inventory.add(item);
            } else {
                throw new IllegalStateException("Предмет " + saved.getItemCode() + " не подходит для слота " + saved.getSlot());
            }
        }
        return builder.inventory(inventory).build();
    }

    private Item toItem(HeroItemEntity saved) {
        Item item = catalog.createItem(saved.getItemCode());
        for (String code : saved.getEnchantments()) {
            item.enchant(Enchantment.byCode(code));
        }
        return item;
    }
}
