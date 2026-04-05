package com.backoffice.atelier.repositories;

import com.backoffice.atelier.entities.Vehicule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehiculeRepository extends JpaRepository<Vehicule, Long> {

    Optional<Vehicule> findByVin(String vin);
    List<Vehicule> findByImmatriculationContainingIgnoreCase(String immatriculation);
    List<Vehicule> findByMarqueContainingIgnoreCase(String marque);
}