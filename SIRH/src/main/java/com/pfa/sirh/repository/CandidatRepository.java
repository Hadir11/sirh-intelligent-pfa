package com.pfa.sirh.repository;

import com.pfa.sirh.entity.Candidat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CandidatRepository extends JpaRepository<Candidat, Long> {

    Optional<Candidat> findByEmail(String email);
    Optional<Candidat> findByUtilisateurId(Long utilisateurId);
    Optional<Candidat> findByUtilisateurEmail(String email);
    boolean existsByEmail(String email);

    @Query("SELECT c FROM Candidat c WHERE LOWER(c.nom) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(c.prenom) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Candidat> searchByKeyword(@Param("keyword") String keyword);

    // Candidats ayant un CV uploadé
    @Query("SELECT c FROM Candidat c WHERE c.cvPath IS NOT NULL")
    List<Candidat> findWithCV();
}