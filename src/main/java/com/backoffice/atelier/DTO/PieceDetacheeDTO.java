package com.backoffice.atelier.DTO;

import lombok.Data;

@Data
public class PieceDetacheeDTO {
    private Long id;
    private String nom;
    private String reference;
    private Integer quantiteStock;
    private Integer seuilAlerte;
}
