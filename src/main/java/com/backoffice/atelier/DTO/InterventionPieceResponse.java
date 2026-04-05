package com.backoffice.atelier.DTO;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class InterventionPieceResponse {
    private Long pieceId;
    private String reference;
    private String nom;
    private Integer quantite;
    private BigDecimal prixUnitaire;
}
