package com.pfa.sirh.service;

import com.pfa.sirh.dto.grade.GradeCreateDTO;
import com.pfa.sirh.dto.grade.GradeDTO;
import com.pfa.sirh.dto.grade.GradeUpdateDTO;
import com.pfa.sirh.entity.Grade;
import com.pfa.sirh.repository.GradeRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class GradeService {

    private final GradeRepository gradeRepo;

    // ── CRÉER ─────────────────────────────────────────────────
    public GradeDTO creer(GradeCreateDTO dto) {

        if (gradeRepo.existsByLibelle(dto.getLibelle())) {
            throw new RuntimeException(
                "Un grade avec le libellé '" + dto.getLibelle() + "' existe déjà");
        }

        Grade grade = Grade.builder()
            .libelle(dto.getLibelle())
            .echelon(dto.getEchelon())
            .indice(dto.getIndice())
            .valeurPoint(dto.getValeurPoint())
            .salaireBase(dto.getSalaireBase())
            .build();

        return toDTO(gradeRepo.save(grade));
    }

    // ── MODIFIER ──────────────────────────────────────────────
    public GradeDTO modifier(Long id, GradeUpdateDTO dto) {

        Grade grade = gradeRepo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Grade introuvable avec l'ID : " + id));

        if (dto.getLibelle() != null && !dto.getLibelle().equals(grade.getLibelle())) {
            if (gradeRepo.existsByLibelle(dto.getLibelle())) {
                throw new RuntimeException(
                    "Un grade avec le libellé '" + dto.getLibelle() + "' existe déjà");
            }
            grade.setLibelle(dto.getLibelle());
        }

        if (dto.getEchelon()     != null) grade.setEchelon(dto.getEchelon());
        if (dto.getIndice()      != null) grade.setIndice(dto.getIndice());
        if (dto.getValeurPoint() != null) grade.setValeurPoint(dto.getValeurPoint());
        if (dto.getSalaireBase() != null) grade.setSalaireBase(dto.getSalaireBase());

        return toDTO(gradeRepo.save(grade));
    }

    // ── SUPPRIMER ─────────────────────────────────────────────
    public void supprimer(Long id) {

        Grade grade = gradeRepo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Grade introuvable avec l'ID : " + id));

        Long nbEmployes = gradeRepo.countEmployesByGradeId(id);
        if (nbEmployes > 0) {
            throw new RuntimeException(
                "Impossible de supprimer le grade '" + grade.getLibelle() +
                "' car " + nbEmployes + " employé(s) y sont rattaché(s)"
            );
        }

        gradeRepo.deleteById(id);
    }

    // ── LIRE UN ───────────────────────────────────────────────
    @Transactional(readOnly = true)
    public GradeDTO getById(Long id) {
        Grade grade = gradeRepo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Grade introuvable avec l'ID : " + id));
        return toDTO(grade);
    }

    // ── LIRE TOUS ─────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<GradeDTO> getAll() {
        return gradeRepo.findAll()
            .stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    // ── RECHERCHE ─────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<GradeDTO> rechercher(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAll();
        }
        return gradeRepo.searchByKeyword(keyword.trim())
            .stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    // ── COMPTER LES EMPLOYÉS D'UN GRADE ──────────────────────
    @Transactional(readOnly = true)
    public Long compterEmployes(Long gradeId) {
        if (!gradeRepo.existsById(gradeId)) {
            throw new EntityNotFoundException("Grade introuvable avec l'ID : " + gradeId);
        }
        return gradeRepo.countEmployesByGradeId(gradeId);
    }

    // ── MAPPER entité → DTO ──────────────────────────────────
    private GradeDTO toDTO(Grade g) {
        Long nbEmployes = gradeRepo.countEmployesByGradeId(g.getId());

        return GradeDTO.builder()
            .id(g.getId())
            .libelle(g.getLibelle())
            .echelon(g.getEchelon())
            .indice(g.getIndice())
            .valeurPoint(g.getValeurPoint())
            .salaireBase(g.getSalaireBase())
            .nombreEmployes(nbEmployes.intValue())
            .build();
    }
}