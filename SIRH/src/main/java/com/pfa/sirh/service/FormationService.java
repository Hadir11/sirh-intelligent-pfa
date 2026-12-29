package com.pfa.sirh.service;

import com.pfa.sirh.dto.formation.FormationCreateDTO;
import com.pfa.sirh.dto.formation.FormationDTO;
import com.pfa.sirh.dto.formation.FormationUpdateDTO;
import com.pfa.sirh.entity.Competence;
import com.pfa.sirh.entity.Formation;
import com.pfa.sirh.repository.CompetenceRepository;
import com.pfa.sirh.repository.FormationRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class FormationService {

    private final FormationRepository formationRepo;
    private final CompetenceRepository competenceRepo;

    public FormationDTO creer(FormationCreateDTO dto) {

        if (formationRepo.existsByTitre(dto.getTitre())) {
            throw new RuntimeException(
                "Une formation intitulée '" + dto.getTitre() + "' existe déjà");
        }

        Formation formation = Formation.builder()
            .titre(dto.getTitre())
            .dureeHeures(dto.getDureeHeures())
            .lieu(dto.getLieu())
            .niveau(dto.getNiveau())
            .recommandeeParIA(false)
            .build();

        if (dto.getCompetenceIds() != null && !dto.getCompetenceIds().isEmpty()) {
            Set<Competence> competences = new HashSet<>(
                competenceRepo.findAllById(dto.getCompetenceIds()));
            formation.setCompetencesCiblees(competences);
        }

        return toDTO(formationRepo.save(formation));
    }

    public FormationDTO modifier(Long id, FormationUpdateDTO dto) {

        Formation formation = formationRepo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Formation introuvable : " + id));

        if (dto.getTitre() != null && !dto.getTitre().equals(formation.getTitre())) {
            if (formationRepo.existsByTitre(dto.getTitre())) {
                throw new RuntimeException(
                    "Une formation intitulée '" + dto.getTitre() + "' existe déjà");
            }
            formation.setTitre(dto.getTitre());
        }

        if (dto.getDureeHeures() != null) formation.setDureeHeures(dto.getDureeHeures());
        if (dto.getLieu()        != null) formation.setLieu(dto.getLieu());
        if (dto.getNiveau()      != null) formation.setNiveau(dto.getNiveau());

        if (dto.getCompetenceIds() != null) {
            Set<Competence> competences = new HashSet<>(
                competenceRepo.findAllById(dto.getCompetenceIds()));
            formation.setCompetencesCiblees(competences);
        }

        return toDTO(formationRepo.save(formation));
    }

    public void supprimer(Long id) {
        if (!formationRepo.existsById(id)) {
            throw new EntityNotFoundException("Formation introuvable : " + id);
        }
        formationRepo.deleteById(id);
    }

    @Transactional(readOnly = true)
    public FormationDTO getById(Long id) {
        return toDTO(formationRepo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Formation introuvable : " + id)));
    }

    @Transactional(readOnly = true)
    public List<FormationDTO> getAll() {
        return formationRepo.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FormationDTO> rechercher(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return getAll();
        return formationRepo.searchByKeyword(keyword.trim())
            .stream().map(this::toDTO).collect(Collectors.toList());
    }

    private FormationDTO toDTO(Formation f) {
        return FormationDTO.builder()
            .id(f.getId())
            .titre(f.getTitre())
            .dureeHeures(f.getDureeHeures())
            .lieu(f.getLieu())
            .niveau(f.getNiveau())
            .recommandeeParIA(f.getRecommandeeParIA())
            .competencesCiblees(f.getCompetencesCiblees().stream()
                .map(Competence::getLibelle).collect(Collectors.toSet()))
            .build();
    }
}