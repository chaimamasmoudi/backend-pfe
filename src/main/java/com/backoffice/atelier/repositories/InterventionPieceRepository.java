package com.backoffice.atelier.repositories;

import com.backoffice.atelier.entities.InterventionPiece;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterventionPieceRepository extends JpaRepository<InterventionPiece, Long> {

    List<InterventionPiece> findByInterventionId(Long interventionId);
}
