package com.backoffice.atelier.DTO;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class InterventionPieceRequest {
    private Long pieceId;
    private Integer quantite;
    /** Si absent, le prix catalogue de la pièce ({@code piece_detachee.prix_unitaire}) est utilisé */
    private BigDecimal prixUnitaire;
}
