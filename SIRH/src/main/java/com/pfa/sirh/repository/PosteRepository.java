package com.pfa.sirh.repository;

import com.pfa.sirh.entity.Poste;
import com.pfa.sirh.entity.enums.StatutPoste;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PosteRepository extends JpaRepository<Poste, Long> {

    List<Poste> findByStatut(StatutPoste statut);

    List<Poste> findByDepartementId(Long departementId);

    List<Poste> findByIntituleContainingIgnoreCase(String intitule);

    @Query("SELECT p FROM Poste p JOIN p.competencesRequises c WHERE c.id = :competenceId")
    List<Poste> findByCompetenceRequise(@Param("competenceId") Long competenceId);

    @Query("SELECT p FROM Poste p WHERE LOWER(p.intitule) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(p.niveau) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Poste> searchByKeyword(@Param("keyword") String keyword);

    @Query("SELECT COUNT(e) FROM Employe e WHERE e.poste.id = :posteId")
    Long countEmployesByPosteId(@Param("posteId") Long posteId);
}