package com.backoffice.atelier.DTO;

import lombok.Data;

@Data
public class TechnicienDTO {
    private Long id;
    private String specialite;
    private boolean disponible;
    private Long utilisateurId;
}
