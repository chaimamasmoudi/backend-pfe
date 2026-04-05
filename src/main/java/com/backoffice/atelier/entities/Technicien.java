package com.backoffice.atelier.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "technicien")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Technicien {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "utilisateur_id", unique = true)
    private Utilisateur utilisateur;

    private String specialite;     // Ex: Moteur, Électronique, Suspension...
    private boolean disponible = true;
}