package com.pfa.sirh.repository;

import com.pfa.sirh.entity.Competence;
import com.pfa.sirh.entity.enums.SourceCompetence;
import com.pfa.sirh.entity.enums.TypeCompetence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompetenceRepository extends JpaRepository<Competence, Long> {

    Optional<Competence> findByLibelleIgnoreCase(String libelle);

    List<Competence> findByType(TypeCompetence type);

    List<Competence> findBySource(SourceCompetence source);

    boolean existsByLibelleIgnoreCase(String libelle);

    @Query("SELECT c FROM Competence c WHERE LOWER(c.libelle) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Competence> searchByKeyword(@Param("keyword") String keyword);

    @Query("SELECT COUNT(e) FROM Employe e JOIN e.competences c WHERE c.id = :competenceId")
    Long countEmployesByCompetenceId(@Param("competenceId") Long competenceId);

    @Query("SELECT COUNT(p) FROM Poste p JOIN p.competencesRequises c WHERE c.id = :competenceId")
    Long countPostesByCompetenceId(@Param("competenceId") Long competenceId);
}