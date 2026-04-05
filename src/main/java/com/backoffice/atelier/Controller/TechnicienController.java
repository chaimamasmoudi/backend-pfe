package com.backoffice.atelier.Controller;

import com.backoffice.atelier.DTO.TechnicienDTO;
import com.backoffice.atelier.services.TechnicienService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/techniciens")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class TechnicienController {

    private final TechnicienService technicienService;

    public TechnicienController(TechnicienService technicienService) {
        this.technicienService = technicienService;
    }

    @GetMapping
    public ResponseEntity<List<TechnicienDTO>> getAll() {
        return ResponseEntity.ok(technicienService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TechnicienDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(technicienService.findById(id));
    }

    @PostMapping
    public ResponseEntity<TechnicienDTO> create(@RequestBody TechnicienDTO dto) {
        return ResponseEntity.ok(technicienService.create(dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        technicienService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
