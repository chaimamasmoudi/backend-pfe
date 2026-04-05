package com.backoffice.atelier.DTO;

import lombok.Data;

@Data
public class VehiculeDTO {
    private Long id;
    private String vin;
    private String immatriculation;
    private String marque;
    private String modele;
    private Integer kilometrage;
    private String proprietaire;
}
