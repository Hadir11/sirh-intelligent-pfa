package com.pfa.sirh.service;

import com.pfa.sirh.entity.Employe;
import com.pfa.sirh.entity.Poste;
import com.pfa.sirh.entity.PropositionMobilite;
import com.pfa.sirh.entity.enums.StatutMobilite;
import com.pfa.sirh.repository.EmployeRepository;
import com.pfa.sirh.repository.PosteRepository;
import com.pfa.sirh.repository.PropositionMobiliteRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MobiliteService {

    private final PropositionMobiliteRepository mobiliteRepo;
    private final EmployeRepository employeRepo;
    private final PosteRepository posteRepo;
    private final EmailService emailService;

    public String proposer(Long employeId, Long posteSuggereId, double score) {

        boolean dejaEnAttente = mobiliteRepo.existsByEmployeIdAndPosteSuggereIdAndStatut(
            employeId, posteSuggereId, StatutMobilite.EN_ATTENTE);
        if (dejaEnAttente) {
            throw new RuntimeException("Une proposition est déjà en attente pour cet employé sur ce poste.");
        }

        Employe employe = employeRepo.findById(employeId)
            .orElseThrow(() -> new EntityNotFoundException("Employé introuvable"));
        Poste posteSuggere = posteRepo.findById(posteSuggereId)
            .orElseThrow(() -> new EntityNotFoundException("Poste introuvable"));

        String token = UUID.randomUUID().toString();

        PropositionMobilite proposition = PropositionMobilite.builder()
            .employe(employe)
            .posteActuelLabel(employe.getPoste() != null ? employe.getPoste().getIntitule() : "Non défini")
            .posteSuggere(posteSuggere)
            .score(score)
            .statut(StatutMobilite.EN_ATTENTE)
            .token(token)
            .dateProposition(LocalDateTime.now())
            .build();

        mobiliteRepo.save(proposition);

        emailService.envoyerEmailPropositionMobilite(employe, posteSuggere, token, score);
        log.info("Proposition de mobilité envoyée à {} pour le poste {}", 
    employe.getUtilisateur().getEmail(), 
    posteSuggere.getIntitule()
);

        return "Proposition envoyée à " + employe.getPrenom() + " " + employe.getNom();
    }

    public String repondre(String token, String reponse) {

        PropositionMobilite proposition = mobiliteRepo.findByToken(token)
            .orElseThrow(() -> new RuntimeException("Lien invalide ou expiré."));

        if (proposition.getStatut() != StatutMobilite.EN_ATTENTE) {
            return "Vous avez déjà répondu à cette proposition.";
        }

        proposition.setDateReponse(LocalDateTime.now());

        if ("OUI".equalsIgnoreCase(reponse)) {
            proposition.setStatut(StatutMobilite.ACCEPTEE);

            Employe employe = proposition.getEmploye();
            Poste nouveauPoste = proposition.getPosteSuggere();

            employe.setPoste(nouveauPoste);
            if (nouveauPoste.getDepartement() != null) {
                employe.setDepartement(nouveauPoste.getDepartement());
            }
            employe.setEquipe(null); // à réaffecter manuellement dans la nouvelle équipe
            employeRepo.save(employe);

            mobiliteRepo.save(proposition);

            log.info("Mobilité acceptée : {} → {}", 
    employe.getUtilisateur().getEmail(), 
    nouveauPoste.getIntitule()
);

            return "🎉 Votre mobilité vers le poste \"" + nouveauPoste.getIntitule() +
                "\" a été enregistrée. Votre manager vous contactera pour finaliser votre intégration à votre nouvelle équipe.";
        } else {
            proposition.setStatut(StatutMobilite.REFUSEE);
            mobiliteRepo.save(proposition);
            return "Votre décision a bien été enregistrée. Vous restez sur votre poste actuel.";
        }
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAll() {
        return mobiliteRepo.findAll().stream().map(p -> {
            Map<String, Object> m = new java.util.HashMap<>();
            m.put("id", p.getId());
            m.put("employeId", p.getEmploye().getId());
            m.put("employeNom", p.getEmploye().getPrenom() + " " + p.getEmploye().getNom());
            m.put("posteActuel", p.getPosteActuelLabel());
            m.put("posteSuggereId", p.getPosteSuggere().getId());
            m.put("posteSuggere", p.getPosteSuggere().getIntitule());
            m.put("score", p.getScore());
            m.put("statut", p.getStatut().name());
            m.put("dateProposition", p.getDateProposition().toString());
            return m;
        }).collect(Collectors.toList());
    }
}