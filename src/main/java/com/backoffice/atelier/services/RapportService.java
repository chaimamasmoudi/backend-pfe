package com.backoffice.atelier.services;

import com.backoffice.atelier.DTO.RapportResponse;
import com.backoffice.atelier.entities.Rapport;
import com.backoffice.atelier.repositories.RapportRepository;
import org.springframework.stereotype.Service;

@Service
public class RapportService {

    private final RapportRepository rapportRepository;

    public RapportService(RapportRepository rapportRepository) {
        this.rapportRepository = rapportRepository;
    }

    public RapportResponse findById(Long id) {
        Rapport r = rapportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rapport introuvable : " + id));
        return toResponse(r);
    }

    public RapportResponse findByInterventionId(Long interventionId) {
        Rapport r = rapportRepository.findByInterventionId(interventionId)
                .orElseThrow(() -> new RuntimeException(
                        "Aucun rapport pour l'intervention : " + interventionId));
        return toResponse(r);
    }

    private RapportResponse toResponse(Rapport r) {
        RapportResponse dto = new RapportResponse();
        dto.setId(r.getId());
        dto.setContenu(r.getContenu());
        dto.setDate(r.getDate());
        dto.setInterventionId(r.getIntervention() != null ? r.getIntervention().getId() : null);
        return dto;
    }
}
