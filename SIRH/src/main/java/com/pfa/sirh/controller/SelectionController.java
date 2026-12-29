package com.pfa.sirh.controller;

import com.pfa.sirh.dto.selection.ClassementDTO;
import com.pfa.sirh.service.SelectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/selection")
@RequiredArgsConstructor
public class SelectionController {

    private final SelectionService selectionService;

    // Vérifier si le classement peut être calculé (tous les entretiens terminés)
    @GetMapping("/offre/{offreId}/peut-selectionner")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR')")
    public ResponseEntity<Boolean> peutSelectionner(@PathVariable Long offreId) {
        return ResponseEntity.ok(selectionService.tousEntretiensTermines(offreId));
    }

    // Obtenir le classement complet
    @GetMapping("/offre/{offreId}/classement")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR')")
    public ResponseEntity<List<ClassementDTO>> getClassement(@PathVariable Long offreId) {
        return ResponseEntity.ok(selectionService.calculerClassement(offreId));
    }

    // Lancer la sélection et envoyer les emails
    @PostMapping("/offre/{offreId}/lancer")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR')")
    public ResponseEntity<String> lancerSelection(@PathVariable Long offreId) {
        selectionService.lancerSelection(offreId);
        return ResponseEntity.ok("Sélection lancée. Les emails de confirmation ont été envoyés aux candidats sélectionnés.");
    }

    // Endpoint PUBLIC — le candidat clique depuis son email (aucune auth requise)
    @GetMapping("/confirmer")
    public ResponseEntity<String> confirmer(
            @RequestParam String token,
            @RequestParam String reponse) {
        String message = selectionService.traiterReponse(token, reponse);
        return ResponseEntity.ok(message);
    }
}