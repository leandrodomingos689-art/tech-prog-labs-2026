package org.misis.tp.lab3.hero;

import org.misis.tp.lab3.defense.ArmorHandler;
import org.misis.tp.lab3.defense.BarrierHandler;
import org.misis.tp.lab3.defense.DamageHandler;
import org.misis.tp.lab3.defense.EvasionHandler;
import org.misis.tp.lab3.item.Armor;
import org.misis.tp.lab3.item.ItemCatalog;
import org.misis.tp.lab3.kit.MageKitFactory;
import org.misis.tp.lab3.kit.RangerKitFactory;
import org.misis.tp.lab3.kit.StarterKitFactory;
import org.misis.tp.lab3.kit.WarriorKitFactory;

import java.util.function.Function;

public enum HeroClass {

    WARRIOR("warrior", "Воин", 120, WarriorKitFactory::new, 0, 0),
    RANGER("ranger", "Следопыт", 100, RangerKitFactory::new, 0.15, 0),
    MAGE("mage", "Маг", 85, MageKitFactory::new, 0, 30);

    private final String code;
    private final String displayName;
    private final int baseHealth;
    private final Function<ItemCatalog, StarterKitFactory> starterKit;
    private final double evasion;
    private final int barrier;

    HeroClass(
            String code, String displayName, int baseHealth,
            Function<ItemCatalog, StarterKitFactory> starterKit,
            double evasion, int barrier
    ) {
        this.code = code;
        this.displayName = displayName;
        this.baseHealth = baseHealth;
        this.starterKit = starterKit;
        this.evasion = evasion;
        this.barrier = barrier;
    }

    public StarterKitFactory starterKit(ItemCatalog catalog) {
        return starterKit.apply(catalog);
    }

    public StarterKitFactory getStarterKit(ItemCatalog catalog) {
        return starterKit.apply(catalog);
    }

    public double getEvasion(int level) {
        return this == MAGE && level >= 3 ? 0.10 : evasion;
    }

    public int getBarrier(int level) {
        if (this == WARRIOR && level >= 3) return 20;
        if (this == RANGER && level >= 5) return 15;
        return barrier;
    }

    public DamageHandler createDefense(Armor armor, int level) {
        double evasion = getEvasion(level);
        int barrier = getBarrier(level);

        DamageHandler armorHandler = new ArmorHandler(armor.getDefense());
        DamageHandler first = armorHandler;

        if (evasion > 0) {
            first = new EvasionHandler(evasion);
            first.setNext(armorHandler);
        }
        if (barrier > 0) {
            armorHandler.setNext(new BarrierHandler(barrier));
        }

        return first;
    }

    public static HeroClass byCode(String code) {
        for (HeroClass heroClass : values()) {
            if (heroClass.code.equals(code)) {
                return heroClass;
            }
        }

        throw new IllegalArgumentException("Неизвестный класс героя: " + code);
    }

    public String getCode() {
        return code;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getBaseHealth() {
        return baseHealth;
    }

    public double getEvasion() {
        return evasion;
    }

    public int getBarrier() {
        return barrier;
    }

}
