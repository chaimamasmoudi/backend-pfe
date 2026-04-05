package com.backoffice.atelier.repositories;

import com.backoffice.atelier.entities.Intervention;
import com.backoffice.atelier.entities.StatutIntervention;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterventionRepository extends JpaRepository<Intervention, Long> {

    List<Intervention> findByVehiculeId(Long vehiculeId);

    List<Intervention> findByTechnicienId(Long technicienId);

    // Fixed: statut is StatutIntervention enum, not String
    List<Intervention> findByStatut(StatutIntervention statut);

    // Fixed: use dateDebut which exists in Intervention entity
    List<Intervention> findByDateDebutGreaterThanEqual(java.time.LocalDateTime date);
}