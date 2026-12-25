package org.misis.tp.lab6.entity;

import org.junit.jupiter.api.Test;
import org.misis.tp.lab3.hero.Hero;
import org.misis.tp.lab3.hero.HeroClass;
import org.misis.tp.lab3.item.DefaultCatalog;
import org.misis.tp.lab3.storage.HeroRepository;
import org.misis.tp.lab6.ApiApplication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ActiveProfiles("orm")
@SpringBootTest(
        classes = ApiApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "game.storage=spring-data",
                "spring.datasource.url=jdbc:h2:mem:hero_repository_test"
        }
)
class HeroRepositoryTest {

    @Autowired
    private HeroRepository repository;

    @Test
    void savesHeroWithEquipment() {
        HeroClass mage = HeroClass.MAGE;
        Hero hero = new Hero.Builder()
                .name("Лина")
                .heroClass(mage)
                .starterKit(mage.starterKit(DefaultCatalog.create()))
                .gold(17)
                .build();

        repository.save(hero);
        Hero loaded = repository.findByName("Лина").orElseThrow();

        assertEquals(17, loaded.getGold());
        assertEquals(DefaultCatalog.APPRENTICE_STAFF, loaded.getWeapon().getCode());
        assertEquals(DefaultCatalog.LINEN_ROBE, loaded.getArmor().getCode());
        assertEquals(1, repository.findAll().size());
    }
}
