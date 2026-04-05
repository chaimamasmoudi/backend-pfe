package com.backoffice.atelier.repositories;

import com.backoffice.atelier.entities.Planification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PlanificationRepository extends JpaRepository<Planification, Long> {

    List<Planification> findByTechnicienId(Long technicienId);

    // Fixed: Planification entity has 'dateHeure', not 'dateDebut'
    List<Planification> findByDateHeureBetween(LocalDateTime debut, LocalDateTime fin);

    List<Planification> findByDateHeureGreaterThanEqual(LocalDateTime date);
}