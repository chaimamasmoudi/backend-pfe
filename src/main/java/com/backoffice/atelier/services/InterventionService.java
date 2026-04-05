package com.backoffice.atelier.services;

import com.backoffice.atelier.DTO.InterventionPieceRequest;
import com.backoffice.atelier.DTO.InterventionPieceResponse;
import com.backoffice.atelier.DTO.InterventionRequest;
import com.backoffice.atelier.DTO.InterventionResponse;
import com.backoffice.atelier.entities.Intervention;
import com.backoffice.atelier.entities.InterventionPiece;
import com.backoffice.atelier.entities.PieceDetachee;
import com.backoffice.atelier.entities.StatutIntervention;
import com.backoffice.atelier.entities.Technicien;
import com.backoffice.atelier.entities.Vehicule;
import com.backoffice.atelier.repositories.InterventionPieceRepository;
import com.backoffice.atelier.repositories.InterventionRepository;
import com.backoffice.atelier.repositories.PieceDetacheeRepository;
import com.backoffice.atelier.repositories.TechnicienRepository;
import com.backoffice.atelier.repositories.VehiculeRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class InterventionService {

    private final InterventionRepository interventionRepository;
    private final InterventionPieceRepository interventionPieceRepository;
    private final PieceDetacheeRepository pieceDetacheeRepository;
    private final VehiculeRepository vehiculeRepository;
    private final TechnicienRepository technicienRepository;

    public InterventionService(InterventionRepository interventionRepository,
                               InterventionPieceRepository interventionPieceRepository,
                               PieceDetacheeRepository pieceDetacheeRepository,
                               VehiculeRepository vehiculeRepository,
                               TechnicienRepository technicienRepository) {
        this.interventionRepository = interventionRepository;
        this.interventionPieceRepository = interventionPieceRepository;
        this.pieceDetacheeRepository = pieceDetacheeRepository;
        this.vehiculeRepository = vehiculeRepository;
        this.technicienRepository = technicienRepository;
    }

    public List<InterventionResponse> findAll() {
        return interventionRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public InterventionResponse findById(Long id) {
        Intervention i = interventionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Intervention introuvable : " + id));
        return toResponse(i);
    }

    public InterventionResponse create(InterventionRequest req) {
        Vehicule vehicule = vehiculeRepository.findById(req.getVehiculeId())
                .orElseThrow(() -> new RuntimeException("Vehicule introuvable : " + req.getVehiculeId()));

        Intervention intervention = new Intervention();
        intervention.setVehicule(vehicule);
        if (req.getTechnicienId() != null) {
            Technicien technicien = technicienRepository.findById(req.getTechnicienId())
                    .orElseThrow(() -> new RuntimeException("Technicien introuvable : " + req.getTechnicienId()));
            intervention.setTechnicien(technicien);
        }
        intervention.setType(req.getType());
        intervention.setDescription(req.getDescription());
        intervention.setStatut(StatutIntervention.OUVERT);

        return toResponse(interventionRepository.save(intervention));
    }

    /**
     * Clôture métier (chef d’atelier) — statut final pour facturation / synchro stock (Ahmed).
     * Contrat : {@code POST /api/interventions/{id}/cloture} (alias {@code /cloturee}).
     */
    public InterventionResponse cloture(Long id) {
        Intervention i = interventionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Intervention introuvable : " + id));
        if (i.getStatut() == StatutIntervention.CLOTURE) {
            return toResponse(i);
        }
        if (i.getStatut() != StatutIntervention.TERMINE) {
            throw new IllegalStateException(
                    "L'intervention doit être au statut TERMINE avant clôture (actuel : " + i.getStatut() + ")");
        }
        i.setStatut(StatutIntervention.CLOTURE);
        i.setDateFin(LocalDateTime.now());
        return toResponse(interventionRepository.save(i));
    }

    public List<InterventionPieceResponse> findPiecesByInterventionId(Long interventionId) {
        interventionRepository.findById(interventionId)
                .orElseThrow(() -> new RuntimeException("Intervention introuvable : " + interventionId));
        return interventionPieceRepository.findByInterventionId(interventionId).stream()
                .map(this::toPieceResponse)
                .collect(Collectors.toList());
    }

    /**
     * Ajoute une ligne de pièce (consommation / réservation) sur une intervention ouverte ou en cours.
     */
    public InterventionPieceResponse addPieceLine(Long interventionId, InterventionPieceRequest req) {
        if (req.getPieceId() == null || req.getQuantite() == null || req.getQuantite() <= 0) {
            throw new IllegalArgumentException("pieceId et quantite (> 0) sont requis");
        }
        Intervention intervention = interventionRepository.findById(interventionId)
                .orElseThrow(() -> new RuntimeException("Intervention introuvable : " + interventionId));
        if (intervention.getStatut() == StatutIntervention.CLOTURE) {
            throw new IllegalStateException("Impossible d'ajouter des pièces sur une intervention clôturée");
        }
        PieceDetachee piece = pieceDetacheeRepository.findById(req.getPieceId())
                .orElseThrow(() -> new RuntimeException("Pièce introuvable : " + req.getPieceId()));

        BigDecimal prix = req.getPrixUnitaire() != null ? req.getPrixUnitaire() : piece.getPrixUnitaire();

        InterventionPiece line = new InterventionPiece();
        line.setIntervention(intervention);
        line.setPiece(piece);
        line.setQuantite(req.getQuantite());
        line.setPrixUnitaire(prix);

        return toPieceResponse(interventionPieceRepository.save(line));
    }

    public void delete(Long id) {
        interventionRepository.deleteById(id);
    }

    private InterventionPieceResponse toPieceResponse(InterventionPiece line) {
        InterventionPieceResponse r = new InterventionPieceResponse();
        if (line.getPiece() != null) {
            r.setPieceId(line.getPiece().getId());
            r.setReference(line.getPiece().getReference());
            r.setNom(line.getPiece().getNom());
        }
        r.setQuantite(line.getQuantite());
        r.setPrixUnitaire(line.getPrixUnitaire());
        return r;
    }

    private InterventionResponse toResponse(Intervention i) {
        InterventionResponse resp = new InterventionResponse();
        resp.setId(i.getId());
        resp.setType(i.getType());
        resp.setDescription(i.getDescription());
        resp.setDateDebut(i.getDateDebut());
        resp.setDateFin(i.getDateFin());
        resp.setStatut(i.getStatut() != null ? i.getStatut().name() : null);
        resp.setCoutTotal(i.getCoutTotal());
        if (i.getVehicule() != null) {
            resp.setVehiculeId(i.getVehicule().getId());
            resp.setImmatriculation(i.getVehicule().getImmatriculation());
            resp.setVin(i.getVehicule().getVin());
        }
        if (i.getTechnicien() != null) {
            resp.setTechnicienId(i.getTechnicien().getId());
        }
        return resp;
    }
}
