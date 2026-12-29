package com.pfa.sirh.repository;

import com.pfa.sirh.entity.Employe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeRepository extends JpaRepository<Employe, Long> {

    Optional<Employe> findByMatricule(String matricule);

    Optional<Employe> findByUtilisateurId(Long utilisateurId);

    List<Employe> findByDepartementId(Long departementId);

    List<Employe> findByPosteId(Long posteId);

    List<Employe> findByGradeId(Long gradeId);

    boolean existsByMatricule(String matricule);

    @Query("SELECT e FROM Employe e JOIN e.competences c WHERE c.id = :competenceId")
    List<Employe> findByCompetenceId(@Param("competenceId") Long competenceId);

    @Query("SELECT e FROM Employe e WHERE e.nom LIKE %:keyword% OR e.prenom LIKE %:keyword%")
    List<Employe> searchByNomOrPrenom(@Param("keyword") String keyword);

    @Query("SELECT e FROM Employe e WHERE e.utilisateur.email = :email")
    Optional<Employe> findByUtilisateurEmail(@Param("email") String email);
}