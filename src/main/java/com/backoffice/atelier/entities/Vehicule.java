package com.backoffice.atelier.entities;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "vehicule")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Vehicule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String vin;                    // Numéro de châssis
    private String immatriculation;
    private String marque = "Mercedes-Benz";
    private String modele;                 // GLC 300, Classe A, etc.
    private Integer kilometrage;
    private String proprietaire;           // Nom du client

    @OneToMany(mappedBy = "vehicule", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Intervention> interventions = new ArrayList<>();
}