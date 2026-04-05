package com.backoffice.atelier.services;

import com.backoffice.atelier.DTO.TechnicienDTO;
import com.backoffice.atelier.entities.Technicien;
import com.backoffice.atelier.repositories.TechnicienRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TechnicienService {

    private final TechnicienRepository technicienRepository;

    public TechnicienService(TechnicienRepository technicienRepository) {
        this.technicienRepository = technicienRepository;
    }

    public List<TechnicienDTO> findAll() {
        return technicienRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public TechnicienDTO findById(Long id) {
        Technicien t = technicienRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Technicien introuvable : " + id));
        return toDTO(t);
    }

    public TechnicienDTO create(TechnicienDTO dto) {
        Technicien t = new Technicien();
        t.setSpecialite(dto.getSpecialite());
        t.setDisponible(dto.isDisponible());
        return toDTO(technicienRepository.save(t));
    }

    public void delete(Long id) {
        technicienRepository.deleteById(id);
    }

    private TechnicienDTO toDTO(Technicien t) {
        TechnicienDTO dto = new TechnicienDTO();
        dto.setId(t.getId());
        dto.setSpecialite(t.getSpecialite());
        dto.setDisponible(t.isDisponible());
        dto.setUtilisateurId(t.getUtilisateur() != null ? t.getUtilisateur().getId() : null);
        return dto;
    }
}
