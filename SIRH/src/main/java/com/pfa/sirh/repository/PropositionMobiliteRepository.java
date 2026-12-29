package com.pfa.sirh.repository;

import com.pfa.sirh.entity.PropositionMobilite;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PropositionMobiliteRepository extends JpaRepository<PropositionMobilite, Long> {
    Optional<PropositionMobilite> findByToken(String token);
    boolean existsByEmployeIdAndPosteSuggereIdAndStatut(
        Long employeId, Long posteSuggereId, com.pfa.sirh.entity.enums.StatutMobilite statut);
}