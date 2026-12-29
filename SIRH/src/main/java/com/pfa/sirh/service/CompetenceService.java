package com.pfa.sirh.service;

import com.pfa.sirh.dto.competence.CompetenceCreateDTO;
import com.pfa.sirh.dto.competence.CompetenceDTO;
import com.pfa.sirh.dto.competence.CompetenceUpdateDTO;
import com.pfa.sirh.entity.Competence;
import com.pfa.sirh.entity.enums.SourceCompetence;
import com.pfa.sirh.repository.CompetenceRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CompetenceService {

    private final CompetenceRepository competenceRepo;

    public CompetenceDTO creer(CompetenceCreateDTO dto) {

        if (competenceRepo.existsByLibelleIgnoreCase(dto.getLibelle())) {
            throw new RuntimeException(
                "Une compétence avec le libellé '" + dto.getLibelle() + "' existe déjà");
        }

        Competence competence = Competence.builder()
            .libelle(dto.getLibelle())
            .type(dto.getType())
            .source(SourceCompetence.MANUELLE)
            .build();

        return toDTO(competenceRepo.save(competence));
    }

    public CompetenceDTO modifier(Long id, CompetenceUpdateDTO dto) {

        Competence competence = competenceRepo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Compétence introuvable avec l'ID : " + id));

        if (dto.getLibelle() != null && !dto.getLibelle().equalsIgnoreCase(competence.getLibelle())) {
            if (competenceRepo.existsByLibelleIgnoreCase(dto.getLibelle())) {
                throw new RuntimeException(
                    "Une compétence avec le libellé '" + dto.getLibelle() + "' existe déjà");
            }
            competence.setLibelle(dto.getLibelle());
        }

        if (dto.getType() != null) {
            competence.setType(dto.getType());
        }

        return toDTO(competenceRepo.save(competence));
    }

    public void supprimer(Long id) {

        Competence competence = competenceRepo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Compétence introuvable avec l'ID : " + id));

        Long nbEmployes = competenceRepo.countEmployesByCompetenceId(id);
        Long nbPostes = competenceRepo.countPostesByCompetenceId(id);

        if (nbEmployes > 0 || nbPostes > 0) {
            throw new RuntimeException(
                "Impossible de supprimer la compétence '" + competence.getLibelle() +
                "' car elle est utilisée par " + nbEmployes + " employé(s) et " + nbPostes + " poste(s)"
            );
        }

        competenceRepo.deleteById(id);
    }

    @Transactional(readOnly = true)
    public CompetenceDTO getById(Long id) {
        Competence competence = competenceRepo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Compétence introuvable avec l'ID : " + id));
        return toDTO(competence);
    }

    @Transactional(readOnly = true)
    public List<CompetenceDTO> getAll() {
        return competenceRepo.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CompetenceDTO> rechercher(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAll();
        }
        return competenceRepo.searchByKeyword(keyword.trim())
            .stream().map(this::toDTO).collect(Collectors.toList());
    }

    private CompetenceDTO toDTO(Competence c) {
        Long nbEmployes = competenceRepo.countEmployesByCompetenceId(c.getId());
        Long nbPostes = competenceRepo.countPostesByCompetenceId(c.getId());

        return CompetenceDTO.builder()
            .id(c.getId())
            .libelle(c.getLibelle())
            .type(c.getType())
            .source(c.getSource())
            .nombreEmployes(nbEmployes.intValue())
            .nombrePostes(nbPostes.intValue())
            .build();
    }
}