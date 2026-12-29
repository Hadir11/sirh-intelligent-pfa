package com.pfa.sirh.repository;

import com.pfa.sirh.entity.Departement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartementRepository extends JpaRepository<Departement, Long> {
    
    // Vérifier l'existence par nom
    boolean existsByNom(String nom);
    
    // Rechercher par nom (insensible à la casse)
    Optional<Departement> findByNomIgnoreCase(String nom);
    
    // Rechercher par service
    List<Departement> findByServiceContainingIgnoreCase(String service);
    
    // Recherche par mot-clé (nom ou service)
    @Query("SELECT d FROM Departement d WHERE " +
           "LOWER(d.nom) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(d.service) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Departement> searchByKeyword(@Param("keyword") String keyword);
    
    // ⭐ Compter les employés par département (utile pour le dashboard)
    @Query("SELECT COUNT(e) FROM Employe e WHERE e.departement.id = :departementId")
    Long countEmployesByDepartementId(@Param("departementId") Long departementId);
}