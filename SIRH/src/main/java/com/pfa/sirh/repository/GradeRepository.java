package com.pfa.sirh.repository;

import com.pfa.sirh.entity.Grade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GradeRepository extends JpaRepository<Grade, Long> {

    Optional<Grade> findByLibelle(String libelle);

    boolean existsByLibelle(String libelle);

    @Query("SELECT g FROM Grade g WHERE LOWER(g.libelle) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Grade> searchByKeyword(@Param("keyword") String keyword);

    @Query("SELECT COUNT(e) FROM Employe e WHERE e.grade.id = :gradeId")
    Long countEmployesByGradeId(@Param("gradeId") Long gradeId);
}