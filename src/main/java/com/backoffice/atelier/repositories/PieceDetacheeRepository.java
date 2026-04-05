package com.backoffice.atelier.repositories;

import com.backoffice.atelier.entities.PieceDetachee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PieceDetacheeRepository extends JpaRepository<PieceDetachee, Long> {
}