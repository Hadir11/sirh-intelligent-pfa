package com.pfa.sirh.service;

import com.pfa.sirh.dto.offre.OffreEmploiCreateDTO;
import com.pfa.sirh.dto.offre.OffreEmploiDTO;
import com.pfa.sirh.dto.offre.OffreEmploiUpdateDTO;
import com.pfa.sirh.entity.Candidature;
import com.pfa.sirh.entity.Employe;
import com.pfa.sirh.entity.OffreEmploi;
import com.pfa.sirh.entity.Poste;
import com.pfa.sirh.repository.CandidatureRepository;
import com.pfa.sirh.repository.EmployeRepository;
import com.pfa.sirh.repository.EntretienRepository;
import com.pfa.sirh.repository.OffreEmploiRepository;
import com.pfa.sirh.repository.PosteRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class OffreEmploiService {

    private final OffreEmploiRepository offreRepo;
    private final PosteRepository posteRepo;
    private final EmployeRepository employeRepo;
    private final CandidatureRepository candidatureRepo;
    private final EntretienRepository   entretienRepo;

    public OffreEmploiDTO creer(OffreEmploiCreateDTO dto) {
    Poste poste = posteRepo.findById(dto.getPosteId())
        .orElseThrow(() -> new EntityNotFoundException("Poste introuvable"));

    Employe recruteur = employeRepo.findById(dto.getRecruteurId())
        .orElseThrow(() -> new EntityNotFoundException("Recruteur introuvable"));
       
    OffreEmploi offre = OffreEmploi.builder()
    .titre(dto.getTitre())
    .description(dto.getDescription())
    .datePublication(dto.getDatePublication())
    .dateExpiration(dto.getDateExpiration())
    .statut(dto.getStatut())
    .nombreCandidatsNecessaires(
        dto.getNombreCandidatsNecessaires() != null
            ? dto.getNombreCandidatsNecessaires()
            : 1
    )
    .genereeParIA(false)
    .poste(poste)
    .recruteur(recruteur)
    .build();

    return toDTO(offreRepo.save(offre));
}

    public OffreEmploiDTO modifier(Long id, OffreEmploiUpdateDTO dto) {
        OffreEmploi offre = offreRepo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Offre introuvable : " + id));

        if (dto.getTitre()       != null) offre.setTitre(dto.getTitre());
        if (dto.getDescription() != null) offre.setDescription(dto.getDescription());
        if (dto.getDateExpiration() != null) offre.setDateExpiration(dto.getDateExpiration());
        if (dto.getStatut()      != null) offre.setStatut(dto.getStatut());
        if (dto.getNombreCandidatsNecessaires() != null)
            offre.setNombreCandidatsNecessaires(dto.getNombreCandidatsNecessaires());
        return toDTO(offreRepo.save(offre));
    }

    public void supprimer(Long id) {
        if (!offreRepo.existsById(id)) {
            throw new EntityNotFoundException("Offre introuvable : " + id);
        }

        // Vérifier qu'il n'y a pas de candidatures actives (non rejetées)
        Long nbActives = offreRepo.countCandidaturesActivesParOffre(id);
        if (nbActives > 0) {
            throw new RuntimeException(
                "Impossible de supprimer : " + nbActives +
                " candidature(s) active(s) (non rejetée(s))");
        }

        // Supprimer les entretiens liés aux candidatures rejetées
        List<Candidature> candidatures = candidatureRepo.findByOffreId(id);
        for (Candidature c : candidatures) {
            entretienRepo.deleteByCandidatureId(c.getId());
        }

        // Supprimer les candidatures rejetées
        candidatureRepo.deleteAll(candidatures);

        // Supprimer l'offre
        offreRepo.deleteById(id);
    }

    @Transactional(readOnly = true)
    public OffreEmploiDTO getById(Long id) {
        return toDTO(offreRepo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Offre introuvable : " + id)));
    }

    @Transactional(readOnly = true)
    public List<OffreEmploiDTO> getAll() {
        return offreRepo.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OffreEmploiDTO> rechercher(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return getAll();
        return offreRepo.searchByKeyword(keyword.trim()).stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OffreEmploiDTO> getByRecruteur(Long recruteurId) {
        return offreRepo.findByRecruteurId(recruteurId).stream().map(this::toDTO).collect(Collectors.toList());
    }

    private OffreEmploiDTO toDTO(OffreEmploi o) {
        
        return OffreEmploiDTO.builder()
            .id(o.getId())
            .titre(o.getTitre())
            .description(o.getDescription())
            .datePublication(o.getDatePublication())
            .dateExpiration(o.getDateExpiration())
            .statut(o.getStatut())
            .genereeParIA(o.getGenereeParIA())
            .posteId(o.getPoste() != null ? o.getPoste().getId() : null)
            .posteIntitule(o.getPoste() != null ? o.getPoste().getIntitule() : null)
            .recruteurId(o.getRecruteur() != null ? o.getRecruteur().getId() : null)
            .recruteurNomComplet(o.getRecruteur() != null
                ? o.getRecruteur().getPrenom() + " " + o.getRecruteur().getNom() : null)
            .nombreCandidatures(offreRepo.countCandidaturesActivesParOffre(o.getId()))
            .nombreCandidatsNecessaires(o.getNombreCandidatsNecessaires())
            .build();
    }
}