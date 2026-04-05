package com.backoffice.atelier.Controller;

import com.backoffice.atelier.DTO.InterventionPieceRequest;
import com.backoffice.atelier.DTO.InterventionPieceResponse;
import com.backoffice.atelier.DTO.InterventionRequest;
import com.backoffice.atelier.DTO.InterventionResponse;
import com.backoffice.atelier.services.InterventionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interventions")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class InterventionController {

    private final InterventionService interventionService;

    public InterventionController(InterventionService interventionService) {
        this.interventionService = interventionService;
    }

    @GetMapping
    public ResponseEntity<List<InterventionResponse>> getAll() {
        return ResponseEntity.ok(interventionService.findAll());
    }

    /** Exposé vers le module stock (Ahmed) — {@code GET /interventions/{id}} */
    @GetMapping("/{id}")
    public ResponseEntity<InterventionResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(interventionService.findById(id));
    }

    /** Pièces liées à l’intervention — {@code GET /interventions/{id}/pieces} */
    @GetMapping("/{id}/pieces")
    public ResponseEntity<List<InterventionPieceResponse>> getPieces(@PathVariable Long id) {
        return ResponseEntity.ok(interventionService.findPiecesByInterventionId(id));
    }

    /** Ajoute une ligne pièce (workflow atelier / synchro avec le stock) */
    @PostMapping("/{id}/pieces")
    public ResponseEntity<InterventionPieceResponse> addPiece(
            @PathVariable Long id,
            @RequestBody InterventionPieceRequest body) {
        return ResponseEntity.ok(interventionService.addPieceLine(id, body));
    }

    @PostMapping
    public ResponseEntity<InterventionResponse> create(@RequestBody InterventionRequest req) {
        return ResponseEntity.ok(interventionService.create(req));
    }

    /** Clôture après validation chef d’atelier — {@code POST /interventions/{id}/cloture} */
    @PostMapping({"/{id}/cloture", "/{id}/cloturee"})
    public ResponseEntity<InterventionResponse> cloture(@PathVariable Long id) {
        return ResponseEntity.ok(interventionService.cloture(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        interventionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
