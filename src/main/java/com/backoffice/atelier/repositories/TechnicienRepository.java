package com.backoffice.atelier.repositories;

import com.backoffice.atelier.entities.Technicien;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TechnicienRepository extends JpaRepository<Technicien, Long> {

    List<Technicien> findByDisponibleTrue();
    List<Technicien> findBySpecialiteContainingIgnoreCase(String specialite);
}