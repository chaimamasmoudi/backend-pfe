package com.backoffice.atelier.Controller;

import com.backoffice.atelier.DTO.PlanningDTO;
import com.backoffice.atelier.services.PlanningService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/planning")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class PlanningController {

    private final PlanningService planningService;

    public PlanningController(PlanningService planningService) {
        this.planningService = planningService;
    }

    @GetMapping
    public ResponseEntity<List<PlanningDTO>> getAll() {
        return ResponseEntity.ok(planningService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlanningDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(planningService.findById(id));
    }

    @PostMapping
    public ResponseEntity<PlanningDTO> create(@RequestBody PlanningDTO dto) {
        return ResponseEntity.ok(planningService.create(dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        planningService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
