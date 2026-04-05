package com.backoffice.atelier.DTO;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class InterventionResponse {
    private Long id;
    private String type;
    private String description;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;
    private String statut;
    private BigDecimal coutTotal;

    /** Données utiles pour l’intégration (API exposée vers le module stock) */
    private Long vehiculeId;
    private String immatriculation;
    private String vin;
    private Long technicienId;
}
