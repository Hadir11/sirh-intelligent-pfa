package com.pfa.sirh.service;

import com.pfa.sirh.dto.poste.PosteCreateDTO;
import com.pfa.sirh.dto.poste.PosteDTO;
import com.pfa.sirh.dto.poste.PosteUpdateDTO;
import com.pfa.sirh.entity.Competence;
import com.pfa.sirh.entity.Departement;
import com.pfa.sirh.entity.Poste;
import com.pfa.sirh.repository.CompetenceRepository;
import com.pfa.sirh.repository.DepartementRepository;
import com.pfa.sirh.repository.PosteRepository;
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
public class PosteService {

    private final PosteRepository posteRepo;
    private final DepartementRepository departementRepo;
    private final CompetenceRepository competenceRepo;

    // ── CRÉER ─────────────────────────────────────────────────
    public PosteDTO creer(PosteCreateDTO dto) {

        Departement departement = departementRepo.findById(dto.getDepartementId())
            .orElseThrow(() -> new EntityNotFoundException("Département introuvable"));

        Poste poste = Poste.builder()
        .intitule(dto.getIntitule())
        .niveau(dto.getNiveau())
        .typeContrat(dto.getTypeContrat())
        .statut(dto.getStatut())

    .departement(departement)
    .build();

        if (dto.getCompetenceIds() != null && !dto.getCompetenceIds().isEmpty()) {
            Set<Competence> competences = new HashSet<>(competenceRepo.findAllById(dto.getCompetenceIds()));
            poste.setCompetencesRequises(competences);
        }

        return toDTO(posteRepo.save(poste));
    }

    // ── MODIFIER ──────────────────────────────────────────────
    public PosteDTO modifier(Long id, PosteUpdateDTO dto) {

        Poste poste = posteRepo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Poste introuvable avec l'ID : " + id));

        if (dto.getIntitule()    != null) poste.setIntitule(dto.getIntitule());
        if (dto.getNiveau()      != null) poste.setNiveau(dto.getNiveau());
        if (dto.getTypeContrat() != null) poste.setTypeContrat(dto.getTypeContrat());
        if (dto.getStatut()      != null) poste.setStatut(dto.getStatut());

        if (dto.getDepartementId() != null) {
            poste.setDepartement(departementRepo.findById(dto.getDepartementId())
                .orElseThrow(() -> new EntityNotFoundException("Département introuvable")));
        }


        if (dto.getCompetenceIds() != null) {
            Set<Competence> competences = new HashSet<>(competenceRepo.findAllById(dto.getCompetenceIds()));
            poste.setCompetencesRequises(competences);
        }

        return toDTO(posteRepo.save(poste));
    }

    // ── SUPPRIMER ─────────────────────────────────────────────
    public void supprimer(Long id) {

        Poste poste = posteRepo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Poste introuvable avec l'ID : " + id));

        Long nbEmployes = posteRepo.countEmployesByPosteId(id);
        if (nbEmployes > 0) {
            throw new RuntimeException(
                "Impossible de supprimer le poste '" + poste.getIntitule() +
                "' car " + nbEmployes + " employé(s) y sont rattaché(s)"
            );
        }

        posteRepo.deleteById(id);
    }

    // ── LIRE UN ───────────────────────────────────────────────
    @Transactional(readOnly = true)
    public PosteDTO getById(Long id) {
        Poste poste = posteRepo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Poste introuvable avec l'ID : " + id));
        return toDTO(poste);
    }

    // ── LIRE TOUS ─────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<PosteDTO> getAll() {
        return posteRepo.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    // ── PAR DÉPARTEMENT ───────────────────────────────────────
    @Transactional(readOnly = true)
    public List<PosteDTO> getByDepartement(Long departementId) {
        return posteRepo.findByDepartementId(departementId).stream().map(this::toDTO).collect(Collectors.toList());
    }

    // ── RECHERCHE ─────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<PosteDTO> rechercher(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAll();
        }
        return posteRepo.searchByKeyword(keyword.trim()).stream().map(this::toDTO).collect(Collectors.toList());
    }

    // ── COMPTER LES EMPLOYÉS D'UN POSTE ──────────────────────
    @Transactional(readOnly = true)
    public Long compterEmployes(Long posteId) {
        if (!posteRepo.existsById(posteId)) {
            throw new EntityNotFoundException("Poste introuvable avec l'ID : " + posteId);
        }
        return posteRepo.countEmployesByPosteId(posteId);
    }

    // ── MAPPER entité → DTO ──────────────────────────────────
    private PosteDTO toDTO(Poste p) {
        Long nbEmployes = posteRepo.countEmployesByPosteId(p.getId());

        return PosteDTO.builder()
            .id(p.getId())
            .intitule(p.getIntitule())
            .niveau(p.getNiveau())
            .typeContrat(p.getTypeContrat())
            .statut(p.getStatut())
            .departementId(p.getDepartement() != null ? p.getDepartement().getId()  : null)
            .departementNom(p.getDepartement() != null ? p.getDepartement().getNom() : null)
            .competences(p.getCompetencesRequises() != null
                ? p.getCompetencesRequises().stream().map(Competence::getLibelle).collect(Collectors.toSet())
                : new HashSet<>())
            
            .nombreEmployes(nbEmployes.intValue())
            .build();
    }
}