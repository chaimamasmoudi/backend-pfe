package com.backoffice.atelier.DTO;

import lombok.Data;

@Data
public class InterventionRequest {
    private Long vehiculeId;
    private Long technicienId;
    private String type;
    private String description;
}
