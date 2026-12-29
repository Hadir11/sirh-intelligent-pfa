package com.pfa.sirh.controller;

import com.pfa.sirh.config.JwtUtil;
import com.pfa.sirh.service.RecommandationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/recommandations")
@RequiredArgsConstructor
public class RecommandationController {

    private final RecommandationService recommandationService;
    private final JwtUtil jwtUtil;

    @GetMapping("/mes-recommandations")
    @PreAuthorize("hasAnyRole('EMPLOYE','MANAGER','RECRUTEUR','ADMIN_RH')")
    public ResponseEntity<Map<String, Object>> getMesRecommandations(
            @RequestHeader("Authorization") String authHeader) {
        String email = jwtUtil.extractEmail(authHeader.replace("Bearer ", ""));
        return ResponseEntity.ok(recommandationService.getRecommandationsPourEmploye(email));
    }
}