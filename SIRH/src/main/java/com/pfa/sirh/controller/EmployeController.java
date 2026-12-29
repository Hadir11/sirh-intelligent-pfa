package com.pfa.sirh.controller;

import com.pfa.sirh.config.JwtUtil;
import com.pfa.sirh.dto.employe.EmployeCreateDTO;
import com.pfa.sirh.dto.employe.EmployeDTO;
import com.pfa.sirh.dto.employe.EmployeUpdateDTO;
import com.pfa.sirh.service.EmployeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employes")
@RequiredArgsConstructor
public class EmployeController {

    private final EmployeService employeService;
    private final JwtUtil        jwtUtil;

    @GetMapping
    public ResponseEntity<List<EmployeDTO>> getAll() {
        return ResponseEntity.ok(employeService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(employeService.getById(id));
    }

    @GetMapping("/departement/{departementId}")
    public ResponseEntity<List<EmployeDTO>> getByDepartement(@PathVariable Long departementId) {
        return ResponseEntity.ok(employeService.getByDepartement(departementId));
    }

    @GetMapping("/search")
    public ResponseEntity<List<EmployeDTO>> search(@RequestParam String keyword) {
        return ResponseEntity.ok(employeService.rechercher(keyword));
    }

    @PostMapping
    public ResponseEntity<EmployeDTO> creer(@Valid @RequestBody EmployeCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(employeService.creer(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmployeDTO> modifier(@PathVariable Long id,
        @RequestBody EmployeUpdateDTO dto) {
        return ResponseEntity.ok(employeService.modifier(id, dto));
    }

    @GetMapping("/equipes")
    @PreAuthorize("hasRole('ADMIN_RH')")
    public ResponseEntity<java.util.Map<String, List<EmployeDTO>>> getToutesEquipes() {
        return ResponseEntity.ok(employeService.getToutesEquipes());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        employeService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    // ── Profil de l'employé connecté ─────────────────────
    @GetMapping("/moi")
    @PreAuthorize("hasAnyRole('ADMIN_RH','MANAGER','EMPLOYE','RECRUTEUR')")
    public ResponseEntity<EmployeDTO> getMonProfil(
            @RequestHeader("Authorization") String authHeader) {
        String email = jwtUtil.extractEmail(authHeader.replace("Bearer ", ""));
        return ResponseEntity.ok(employeService.getByEmail(email));
    }

    // ── Équipe du manager connecté ────────────────────────
    @GetMapping("/mon-equipe")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN_RH')")
    public ResponseEntity<List<EmployeDTO>> getMonEquipe(
            @RequestHeader("Authorization") String authHeader) {
        String email = jwtUtil.extractEmail(authHeader.replace("Bearer ", ""));
        return ResponseEntity.ok(employeService.getEquipeByManagerEmail(email));
    }
}