package com.nabdia.protocols.repository;

import com.nabdia.protocols.entity.FicheReflexe;
import com.nabdia.protocols.entity.StatutFiche;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FicheReflexeRepository extends JpaRepository<FicheReflexe, Long> {

    Optional<FicheReflexe> findFirstByScenarioAndLangueOrderByVersionDesc(String scenario, String langue);

    Optional<FicheReflexe> findFirstByScenarioAndLangueAndStatutOrderByVersionDesc(
            String scenario, String langue, StatutFiche statut);
}