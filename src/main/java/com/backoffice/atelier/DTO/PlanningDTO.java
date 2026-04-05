package com.backoffice.atelier.DTO;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PlanningDTO {
    private Long id;
    private LocalDateTime dateHeure;
    private String type;
    private Long vehiculeId;
    private Long technicienId;
}
