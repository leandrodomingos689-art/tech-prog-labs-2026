package org.misis.tp.lab6.entity;

import org.misis.tp.lab3.hero.Hero;
import org.misis.tp.lab3.storage.HeroRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@ConditionalOnProperty(name = "game.storage", havingValue = "spring-data")
public class SpringDataHeroRepository implements HeroRepository {
    private final HeroEntityRepository entityRepository;
    private final HeroMapper mapper;

    public SpringDataHeroRepository(HeroEntityRepository entityRepository, HeroMapper mapper) {
        this.entityRepository = entityRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Hero> findByName(String name) {
        return entityRepository.findByName(name).map(mapper::toHero);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Hero> findAll() {
        return entityRepository.findAll().stream().map(mapper::toHero).toList();
    }

    @Transactional
    @Override
    public void save(Hero hero) {
        Long id = entityRepository.findByName(hero.getName())
                .map(HeroEntity::getId)
                .orElse(null);
        entityRepository.save(mapper.toEntity(hero, id));
    }
}
