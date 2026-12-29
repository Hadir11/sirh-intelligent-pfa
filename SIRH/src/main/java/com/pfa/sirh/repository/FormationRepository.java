package com.pfa.sirh.repository;

import com.pfa.sirh.entity.Formation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FormationRepository extends JpaRepository<Formation, Long> {

    boolean existsByTitre(String titre);

    @Query("SELECT f FROM Formation f WHERE LOWER(f.titre) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Formation> searchByKeyword(@Param("keyword") String keyword);

    @Query("SELECT f FROM Formation f JOIN f.competencesCiblees c WHERE c.id = :competenceId")
    List<Formation> findByCompetenceId(@Param("competenceId") Long competenceId);
}