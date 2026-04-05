package com.backoffice.atelier.entities;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "piece_detachee")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PieceDetachee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String reference;              // Référence constructeur Mercedes
    private Integer quantiteStock;
    private Integer seuilAlerte;
    private BigDecimal prixUnitaire;

    @ManyToOne
    @JoinColumn(name = "fournisseur_id")
    private Fournisseur fournisseur;
}