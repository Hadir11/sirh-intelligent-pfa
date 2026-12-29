package com.pfa.sirh.repository;

import com.pfa.sirh.entity.OffreEmploi;
import com.pfa.sirh.entity.enums.StatutOffre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OffreEmploiRepository extends JpaRepository<OffreEmploi, Long> {

    List<OffreEmploi> findByStatut(StatutOffre statut);
    List<OffreEmploi> findByPosteId(Long posteId);
    List<OffreEmploi> findByRecruteurId(Long recruteurId);
    List<OffreEmploi> findByGenereeParIA(Boolean genereeParIA);

    @Query("SELECT o FROM OffreEmploi o WHERE LOWER(o.titre) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<OffreEmploi> searchByKeyword(@Param("keyword") String keyword);

    @Query("SELECT COUNT(c) FROM Candidature c WHERE c.offre.id = :offreId " +
           "AND c.statut != com.pfa.sirh.entity.enums.StatutCandidature.REJETEE")
    Long countCandidaturesActivesParOffre(@Param("offreId") Long offreId);
}