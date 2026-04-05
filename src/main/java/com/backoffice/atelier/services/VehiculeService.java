package com.backoffice.atelier.services;

import com.backoffice.atelier.DTO.VehiculeDTO;
import com.backoffice.atelier.entities.Vehicule;
import com.backoffice.atelier.repositories.VehiculeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class VehiculeService {

    private final VehiculeRepository vehiculeRepository;

    public VehiculeService(VehiculeRepository vehiculeRepository) {
        this.vehiculeRepository = vehiculeRepository;
    }

    public List<VehiculeDTO> findAll() {
        return vehiculeRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public VehiculeDTO findById(Long id) {
        Vehicule v = vehiculeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vehicule introuvable : " + id));
        return toDTO(v);
    }

    public VehiculeDTO create(VehiculeDTO dto) {
        Vehicule v = new Vehicule();
        v.setVin(dto.getVin());
        v.setImmatriculation(dto.getImmatriculation());
        v.setMarque(dto.getMarque() != null ? dto.getMarque() : "Mercedes-Benz");
        v.setModele(dto.getModele());
        v.setKilometrage(dto.getKilometrage());
        v.setProprietaire(dto.getProprietaire());
        return toDTO(vehiculeRepository.save(v));
    }

    public void delete(Long id) {
        vehiculeRepository.deleteById(id);
    }

    private VehiculeDTO toDTO(Vehicule v) {
        VehiculeDTO dto = new VehiculeDTO();
        dto.setId(v.getId());
        dto.setVin(v.getVin());
        dto.setImmatriculation(v.getImmatriculation());
        dto.setMarque(v.getMarque());
        dto.setModele(v.getModele());
        dto.setKilometrage(v.getKilometrage());
        dto.setProprietaire(v.getProprietaire());
        return dto;
    }
}
