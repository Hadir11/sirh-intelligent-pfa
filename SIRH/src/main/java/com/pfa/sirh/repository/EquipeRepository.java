package com.pfa.sirh.repository;

import com.pfa.sirh.entity.Equipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EquipeRepository extends JpaRepository<Equipe, Long> {

    List<Equipe> findByDepartementId(Long departementId);

    List<Equipe> findByManagerId(Long managerId);

    boolean existsByNomAndDepartementId(String nom, Long departementId);

    @Query("SELECT COUNT(e) FROM Employe e WHERE e.equipe.id = :equipeId")
    Long countMembresByEquipeId(@Param("equipeId") Long equipeId);
}