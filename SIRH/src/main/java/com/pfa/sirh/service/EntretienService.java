package com.pfa.sirh.service;
import lombok.extern.slf4j.Slf4j;
import com.pfa.sirh.dto.entretien.EntretienCreateDTO;
import com.pfa.sirh.dto.entretien.EntretienDTO;
import com.pfa.sirh.dto.entretien.EntretienUpdateDTO;
import com.pfa.sirh.entity.Candidat;
import com.pfa.sirh.entity.Candidature;
import com.pfa.sirh.entity.Entretien;
import com.pfa.sirh.entity.OffreEmploi;
import com.pfa.sirh.entity.enums.StatutEntretien;
import com.pfa.sirh.repository.CandidatRepository;
import com.pfa.sirh.repository.CandidatureRepository;
import com.pfa.sirh.repository.EntretienRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class EntretienService {

    private final EntretienRepository entretienRepo;
    private final CandidatureRepository candidatureRepo;
    private final EmailService      emailService;
    private final CandidatRepository candidatRepo;

    public EntretienDTO planifier(EntretienCreateDTO dto) {

        Candidature candidature = candidatureRepo.findById(dto.getCandidatureId())
            .orElseThrow(() -> new EntityNotFoundException("Candidature introuvable"));

        Entretien entretien = Entretien.builder()
            .dateHeure(dto.getDateHeure())
            .lieu(dto.getLieu())
            .type(dto.getType())
            .statut(StatutEntretien.PLANIFIE)
            .candidature(candidature)
            .build();

        Entretien saved = entretienRepo.save(entretien);

        // Envoyer email au candidat
        try {
            Candidat candidat = candidature.getCandidat();
            OffreEmploi offre  = candidature.getOffre();
            emailService.envoyerEmailEntretien(candidat, offre, saved);
        } catch (Exception e) {
            log.warn("Email entretien non envoyé : {}", e.getMessage());
        }

        return toDTO(saved);
    }

    public EntretienDTO modifier(Long id, EntretienUpdateDTO dto) {

        Entretien entretien = entretienRepo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Entretien introuvable : " + id));

        if (dto.getDateHeure()  != null) entretien.setDateHeure(dto.getDateHeure());
        if (dto.getLieu()       != null) entretien.setLieu(dto.getLieu());
        if (dto.getStatut()     != null) entretien.setStatut(dto.getStatut());
        if (dto.getNoteGlobale()!= null) entretien.setNoteGlobale(dto.getNoteGlobale());

        return toDTO(entretienRepo.save(entretien));
    }

    public void supprimer(Long id) {
        if (!entretienRepo.existsById(id)) {
            throw new EntityNotFoundException("Entretien introuvable : " + id);
        }
        entretienRepo.deleteById(id);
    }

    @Transactional(readOnly = true)
    public EntretienDTO getById(Long id) {
        return toDTO(entretienRepo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Entretien introuvable : " + id)));
    }

    @Transactional(readOnly = true)
    public List<EntretienDTO> getAll() {
        return entretienRepo.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EntretienDTO> getByCandidature(Long candidatureId) {
        return entretienRepo.findByCandidatureId(candidatureId)
            .stream().map(this::toDTO).collect(Collectors.toList());
    }

    private EntretienDTO toDTO(Entretien e) {
        Candidature c = e.getCandidature();
        return EntretienDTO.builder()
            .id(e.getId())
            .dateHeure(e.getDateHeure())
            .lieu(e.getLieu())
            .type(e.getType())
            .statut(e.getStatut())
            .noteGlobale(e.getNoteGlobale())
            .candidatureId(c != null ? c.getId() : null)
            .candidatNomComplet(c != null && c.getCandidat() != null
                ? c.getCandidat().getPrenom() + " " + c.getCandidat().getNom() : null)
            .offreTitre(c != null && c.getOffre() != null ? c.getOffre().getTitre() : null)
            .build();
    }
}