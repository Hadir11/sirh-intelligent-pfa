package com.pfa.sirh.repository;

import com.pfa.sirh.entity.Entretien;
import com.pfa.sirh.entity.enums.StatutEntretien;
import com.pfa.sirh.entity.enums.TypeEntretien;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EntretienRepository extends JpaRepository<Entretien, Long> {
    List<Entretien> findByCandidatureId(Long candidatureId);
    List<Entretien> findByStatut(StatutEntretien statut);
    List<Entretien> findByType(TypeEntretien type);
    List<Entretien> findByCandidatureOffreId(Long offreId);
    void deleteByCandidatureId(Long candidatureId);
}