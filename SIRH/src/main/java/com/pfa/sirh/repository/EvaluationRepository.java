package com.pfa.sirh.repository;

import com.pfa.sirh.entity.Evaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {
    List<Evaluation> findByEmployeEvalueId(Long employeId);
    List<Evaluation> findByEvaluateurId(Long managerId);
    List<Evaluation> findByPeriode(String periode);

    @Query("SELECT AVG(e.notePerformance) FROM Evaluation e WHERE e.employeEvalue.id = :employeId")
    Double findMoyenneNoteByEmployeId(Long employeId);

    @Query("SELECT e FROM Evaluation e WHERE e.sentimentScore < :seuil")
    List<Evaluation> findEvaluationsNegatives(Double seuil);
}