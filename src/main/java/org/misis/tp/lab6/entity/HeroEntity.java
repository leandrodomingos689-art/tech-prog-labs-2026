package org.misis.tp.lab6.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "heroes")
public class HeroEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private String classCode;

    private int heroLevel;
    private int experience;
    private int gold;

    @OneToMany(mappedBy = "hero", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private Set<HeroItemEntity> items = new LinkedHashSet<>();

    @ElementCollection
    @Fetch(FetchMode.SUBSELECT)
    @CollectionTable(name = "hero_achievements", joinColumns = @JoinColumn(name = "hero_id"))
    @Column(name = "code", nullable = false)
    private Set<String> achievements = new LinkedHashSet<>();

    protected HeroEntity() {
    }

    public HeroEntity(Long id) {
        this.id = id;
    }

    public void addItem(HeroItemEntity item) {
        item.setHero(this);
        items.add(item);
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getClassCode() { return classCode; }
    public void setClassCode(String classCode) { this.classCode = classCode; }
    public int getHeroLevel() { return heroLevel; }
    public void setHeroLevel(int heroLevel) { this.heroLevel = heroLevel; }
    public int getExperience() { return experience; }
    public void setExperience(int experience) { this.experience = experience; }
    public int getGold() { return gold; }
    public void setGold(int gold) { this.gold = gold; }
    public Set<HeroItemEntity> getItems() { return items; }
    public Set<String> getAchievements() { return achievements; }
}
