package org.misis.tp.lab6.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "hero_items")
public class HeroItemEntity {

    public enum Slot { WEAPON, ARMOR, BACKPACK }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "hero_id")
    private HeroEntity hero;

    @Column(nullable = false)
    private String itemCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Slot slot;

    @ElementCollection
    @Fetch(FetchMode.SUBSELECT)
    @CollectionTable(name = "item_enchantments", joinColumns = @JoinColumn(name = "item_id"))
    @OrderColumn(name = "enchantment_index")
    @Column(name = "code", nullable = false)
    private List<String> enchantments = new ArrayList<>();

    public HeroItemEntity() {
    }

    public Long getId() { return id; }
    public HeroEntity getHero() { return hero; }
    public void setHero(HeroEntity hero) { this.hero = hero; }
    public String getItemCode() { return itemCode; }
    public void setItemCode(String itemCode) { this.itemCode = itemCode; }
    public Slot getSlot() { return slot; }
    public void setSlot(Slot slot) { this.slot = slot; }
    public List<String> getEnchantments() { return enchantments; }
}
