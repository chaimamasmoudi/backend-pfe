package com.backoffice.atelier.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Ligne de consommation / réservation de pièces pour une intervention (table intervention_piece).
 * La table {@code piece_detachee} est portée par le module stock (Ahmed) ; on référence par FK.
 */
@Entity
@Table(name = "intervention_piece")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InterventionPiece {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "intervention_id")
    private Intervention intervention;

    @ManyToOne(optional = false)
    @JoinColumn(name = "piece_id")
    private PieceDetachee piece;

    /** Quantité consommée ou réservée selon le flux métier */
    private Integer quantite;

    /** Prix unitaire figé au moment de l’usage (facturation / synchro) */
    private BigDecimal prixUnitaire;
}
