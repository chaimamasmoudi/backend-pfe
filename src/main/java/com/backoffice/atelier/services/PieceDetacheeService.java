package com.backoffice.atelier.services;

import com.backoffice.atelier.DTO.PieceDetacheeDTO;
import com.backoffice.atelier.entities.PieceDetachee;
import com.backoffice.atelier.repositories.PieceDetacheeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PieceDetacheeService {

    private final PieceDetacheeRepository pieceDetacheeRepository;

    public PieceDetacheeService(PieceDetacheeRepository pieceDetacheeRepository) {
        this.pieceDetacheeRepository = pieceDetacheeRepository;
    }

    public List<PieceDetacheeDTO> findAll() {
        return pieceDetacheeRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public PieceDetacheeDTO findById(Long id) {
        PieceDetachee p = pieceDetacheeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pièce introuvable : " + id));
        return toDTO(p);
    }

    public PieceDetacheeDTO create(PieceDetacheeDTO dto) {
        PieceDetachee piece = new PieceDetachee();
        piece.setNom(dto.getNom());
        piece.setReference(dto.getReference());
        piece.setQuantiteStock(dto.getQuantiteStock());
        piece.setSeuilAlerte(dto.getSeuilAlerte());
        return toDTO(pieceDetacheeRepository.save(piece));
    }

    public void delete(Long id) {
        pieceDetacheeRepository.deleteById(id);
    }

    private PieceDetacheeDTO toDTO(PieceDetachee p) {
        PieceDetacheeDTO dto = new PieceDetacheeDTO();
        dto.setId(p.getId());
        dto.setNom(p.getNom());
        dto.setReference(p.getReference());
        dto.setQuantiteStock(p.getQuantiteStock());
        dto.setSeuilAlerte(p.getSeuilAlerte());
        return dto;
    }
}
