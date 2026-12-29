package com.pfa.sirh.repository;

import com.pfa.sirh.entity.Document;
import com.pfa.sirh.entity.enums.TypeDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByEmployeId(Long employeId);
    List<Document> findByEmployeIdAndType(Long employeId, TypeDocument type);
    Optional<Document> findByEmployeIdAndTypeOrderByDateUploadDesc(
        Long employeId, TypeDocument type
    );
}