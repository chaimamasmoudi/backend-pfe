package com.backoffice.atelier.Controller;

import com.backoffice.atelier.DTO.RapportResponse;
import com.backoffice.atelier.services.RapportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rapports")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class RapportController {

    private final RapportService rapportService;

    public RapportController(RapportService rapportService) {
        this.rapportService = rapportService;
    }

    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("Rapports OK");
    }

    /** Rapport lié à une intervention (pratique pour l’intégration) */
    @GetMapping("/by-intervention/{interventionId:\\d+}")
    public ResponseEntity<RapportResponse> getByInterventionId(@PathVariable Long interventionId) {
        return ResponseEntity.ok(rapportService.findByInterventionId(interventionId));
    }

    /** Exposé vers le module stock — {@code GET /rapport/{id}} (préfixe {@code /api/rapports}) */
    @GetMapping("/{id:\\d+}")
    public ResponseEntity<RapportResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(rapportService.findById(id));
    }
}
