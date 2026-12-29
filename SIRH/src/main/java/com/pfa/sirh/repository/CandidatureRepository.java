package com.pfa.sirh.repository;

import com.pfa.sirh.entity.Candidature;
import com.pfa.sirh.entity.enums.ReponseSelection;
import com.pfa.sirh.entity.enums.StatutCandidature;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CandidatureRepository extends JpaRepository<Candidature, Long> {

    List<Candidature> findByOffreId(Long offreId);
    List<Candidature> findByCandidatId(Long candidatId);
    List<Candidature> findByStatut(StatutCandidature statut);
    Optional<Candidature> findByOffreIdAndCandidatId(Long offreId, Long candidatId);

    @Query("SELECT c FROM Candidature c WHERE c.offre.id = :offreId " +
           "ORDER BY c.scoreMatchingNLP DESC NULLS LAST")
    List<Candidature> findByOffreIdOrderByScoreDesc(@Param("offreId") Long offreId);

    List<Candidature> findBySurqualifie(Boolean surqualifie);

    // ── Sélection ─────────────────────────────────────────
    Optional<Candidature> findByTokenConfirmation(String token);

    // Candidatures en attente de réponse dont le délai est dépassé
    List<Candidature> findByReponseAndConfirmationEnvoyeeAtBefore(
        ReponseSelection reponse, LocalDateTime dateTime);

    // Candidatures sélectionnées pour une offre, classées par rang
    @Query("SELECT c FROM Candidature c WHERE c.offre.id = :offreId " +
           "AND c.selectionne = true ORDER BY c.rangClassement ASC")
    List<Candidature> findSelectionnesByOffreId(@Param("offreId") Long offreId);
}