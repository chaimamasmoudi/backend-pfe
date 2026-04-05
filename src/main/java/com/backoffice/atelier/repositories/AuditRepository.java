package com.backoffice.atelier.repositories;

import com.backoffice.atelier.entities.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditRepository extends JpaRepository<AuditLog, Long> {
    
    List<AuditLog> findByUtilisateurIdOrderByDateDesc(Long utilisateurId);
    
    List<AuditLog> findAllByOrderByDateDesc();
}