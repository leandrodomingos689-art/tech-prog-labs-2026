package org.misis.tp.lab6.entity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface HeroEntityRepository extends JpaRepository<HeroEntity, Long> {
    Optional<HeroEntity> findByName(String name);

    @Query("select h from HeroEntity h left join fetch h.items order by h.id")
    @Override
    List<HeroEntity> findAll();
}
