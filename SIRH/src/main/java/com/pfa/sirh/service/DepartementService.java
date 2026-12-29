package com.pfa.sirh.service;

import com.pfa.sirh.dto.departement.DepartementCreateDTO;
import com.pfa.sirh.dto.departement.DepartementDTO;
import com.pfa.sirh.dto.departement.DepartementUpdateDTO;
import com.pfa.sirh.entity.Departement;
import com.pfa.sirh.repository.DepartementRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class DepartementService {

    private final DepartementRepository departementRepo;
    
    // ── CRÉER ─────────────────────────────────────────────────────────────
    public DepartementDTO creer(DepartementCreateDTO dto) {
        
        // Vérifier si un département avec ce nom existe déjà
        if (departementRepo.existsByNom(dto.getNom())) {
            throw new RuntimeException("Un département avec le nom '" + dto.getNom() + "' existe déjà");
        }

        Departement departement = Departement.builder()
            .nom(dto.getNom())
            .service(dto.getService())
            .build();

        return toDTO(departementRepo.save(departement));
    }

    // ── MODIFIER ──────────────────────────────────────────────────────────
    public DepartementDTO modifier(Long id, DepartementUpdateDTO dto) {
        
        Departement departement = departementRepo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Département introuvable avec l'ID : " + id));

        // Vérifier si le nouveau nom existe déjà (sauf pour le même département)
        if (dto.getNom() != null && !dto.getNom().equals(departement.getNom())) {
            if (departementRepo.existsByNom(dto.getNom())) {
                throw new RuntimeException("Un département avec le nom '" + dto.getNom() + "' existe déjà");
            }
            departement.setNom(dto.getNom());
        }

        if (dto.getService() != null) {
            departement.setService(dto.getService());
        }

        return toDTO(departementRepo.save(departement));
    }

    // ── SUPPRIMER ─────────────────────────────────────────────────────────
    public void supprimer(Long id) {
        
        Departement departement = departementRepo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Département introuvable avec l'ID : " + id));

        // ⭐ Vérifier si des employés sont rattachés à ce département
        Long nbEmployes = departementRepo.countEmployesByDepartementId(id);
        if (nbEmployes > 0) {
            throw new RuntimeException(
                "Impossible de supprimer le département '" + departement.getNom() + 
                "' car " + nbEmployes + " employé(s) y sont rattachés"
            );
        }

        departementRepo.deleteById(id);
    }

    // ── LIRE UN ───────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public DepartementDTO getById(Long id) {
        Departement departement = departementRepo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Département introuvable avec l'ID : " + id));
        return toDTO(departement);
    }

    // ── LIRE TOUS ─────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<DepartementDTO> getAll() {
        return departementRepo.findAll()
            .stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    // ── RECHERCHE ─────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<DepartementDTO> rechercher(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAll();
        }
        return departementRepo.searchByKeyword(keyword.trim())
            .stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    // ── COMPTER LES EMPLOYÉS D'UN DÉPARTEMENT ────────────────────────────
    @Transactional(readOnly = true)
    public Long compterEmployes(Long departementId) {
        if (!departementRepo.existsById(departementId)) {
            throw new EntityNotFoundException("Département introuvable avec l'ID : " + departementId);
        }
        return departementRepo.countEmployesByDepartementId(departementId);
    }

    // ── MAPPER entité → DTO ───────────────────────────────────────────────
    private DepartementDTO toDTO(Departement d) {
        Long nbEmployes = departementRepo.countEmployesByDepartementId(d.getId());
        
        return DepartementDTO.builder()
            .id(d.getId())
            .nom(d.getNom())
            .service(d.getService())
            .nombreEmployes(nbEmployes.intValue())
            .build();
    }
}