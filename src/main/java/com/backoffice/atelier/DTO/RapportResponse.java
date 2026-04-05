package com.backoffice.atelier.DTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RapportResponse {
    private Long id;
    private String contenu;
    private LocalDateTime date;
    private Long interventionId;
}
