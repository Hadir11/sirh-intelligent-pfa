package com.pfa.sirh.controller;

import com.pfa.sirh.dto.grade.GradeCreateDTO;
import com.pfa.sirh.dto.grade.GradeDTO;
import com.pfa.sirh.dto.grade.GradeUpdateDTO;
import com.pfa.sirh.service.GradeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/grades")
@RequiredArgsConstructor
public class GradeController {

    private final GradeService gradeService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN_RH')")
    public ResponseEntity<GradeDTO> creer(@Valid @RequestBody GradeCreateDTO dto) {
        GradeDTO created = gradeService.creer(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN_RH')")
    public ResponseEntity<GradeDTO> modifier(
            @PathVariable Long id,
            @Valid @RequestBody GradeUpdateDTO dto) {
        GradeDTO updated = gradeService.modifier(id, dto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN_RH')")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        gradeService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'MANAGER', 'RECRUTEUR', 'EMPLOYE')")
    public ResponseEntity<GradeDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(gradeService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'MANAGER', 'RECRUTEUR', 'EMPLOYE')")
    public ResponseEntity<List<GradeDTO>> getAll() {
        return ResponseEntity.ok(gradeService.getAll());
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'MANAGER', 'RECRUTEUR')")
    public ResponseEntity<List<GradeDTO>> rechercher(@RequestParam String keyword) {
        return ResponseEntity.ok(gradeService.rechercher(keyword));
    }

    @GetMapping("/{id}/nb-employes")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'MANAGER')")
    public ResponseEntity<Long> compterEmployes(@PathVariable Long id) {
        return ResponseEntity.ok(gradeService.compterEmployes(id));
    }
}