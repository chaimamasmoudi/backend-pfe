package com.backoffice.atelier.services;

import com.backoffice.atelier.DTO.PlanningDTO;
import com.backoffice.atelier.entities.Planification;
import com.backoffice.atelier.entities.Technicien;
import com.backoffice.atelier.entities.Vehicule;
import com.backoffice.atelier.repositories.PlanificationRepository;
import com.backoffice.atelier.repositories.TechnicienRepository;
import com.backoffice.atelier.repositories.VehiculeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PlanningService {

    private final PlanificationRepository planificationRepository;
    private final VehiculeRepository vehiculeRepository;
    private final TechnicienRepository technicienRepository;

    public PlanningService(PlanificationRepository planificationRepository,
                           VehiculeRepository vehiculeRepository,
                           TechnicienRepository technicienRepository) {
        this.planificationRepository = planificationRepository;
        this.vehiculeRepository = vehiculeRepository;
        this.technicienRepository = technicienRepository;
    }

    public List<PlanningDTO> findAll() {
        return planificationRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public PlanningDTO findById(Long id) {
        Planification p = planificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Planification introuvable : " + id));
        return toDTO(p);
    }

    public PlanningDTO create(PlanningDTO dto) {
        Vehicule vehicule = vehiculeRepository.findById(dto.getVehiculeId())
                .orElseThrow(() -> new RuntimeException("Vehicule introuvable : " + dto.getVehiculeId()));
        Technicien technicien = technicienRepository.findById(dto.getTechnicienId())
                .orElseThrow(() -> new RuntimeException("Technicien introuvable : " + dto.getTechnicienId()));

        Planification plan = new Planification();
        plan.setDateHeure(dto.getDateHeure());
        plan.setType(dto.getType());
        plan.setVehicule(vehicule);
        plan.setTechnicien(technicien);
        return toDTO(planificationRepository.save(plan));
    }

    public void delete(Long id) {
        planificationRepository.deleteById(id);
    }

    private PlanningDTO toDTO(Planification p) {
        PlanningDTO dto = new PlanningDTO();
        dto.setId(p.getId());
        dto.setDateHeure(p.getDateHeure());
        dto.setType(p.getType());
        dto.setVehiculeId(p.getVehicule() != null ? p.getVehicule().getId() : null);
        dto.setTechnicienId(p.getTechnicien() != null ? p.getTechnicien().getId() : null);
        return dto;
    }
}
