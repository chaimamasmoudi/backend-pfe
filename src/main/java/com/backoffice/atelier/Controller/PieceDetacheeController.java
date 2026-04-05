package com.backoffice.atelier.Controller;

import com.backoffice.atelier.DTO.PieceDetacheeDTO;
import com.backoffice.atelier.services.PieceDetacheeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pieces")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class PieceDetacheeController {

    private final PieceDetacheeService pieceDetacheeService;

    public PieceDetacheeController(PieceDetacheeService pieceDetacheeService) {
        this.pieceDetacheeService = pieceDetacheeService;
    }

    @GetMapping
    public ResponseEntity<List<PieceDetacheeDTO>> getAll() {
        return ResponseEntity.ok(pieceDetacheeService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PieceDetacheeDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(pieceDetacheeService.findById(id));
    }

    @PostMapping
    public ResponseEntity<PieceDetacheeDTO> create(@RequestBody PieceDetacheeDTO dto) {
        return ResponseEntity.ok(pieceDetacheeService.create(dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        pieceDetacheeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
