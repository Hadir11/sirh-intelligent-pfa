package com.pfa.sirh.controller;

import com.pfa.sirh.service.MobiliteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mobilite")
@RequiredArgsConstructor
public class MobiliteController {

    private final MobiliteService mobiliteService;

    @PostMapping("/proposer")
    @PreAuthorize("hasAnyRole('ADMIN_RH','MANAGER')")
    public ResponseEntity<String> proposer(@RequestBody Map<String, Object> body) {
        Long employeId = Long.valueOf(body.get("employeId").toString());
        Long posteSuggereId = Long.valueOf(body.get("posteSuggereId").toString());
        double score = Double.parseDouble(body.get("score").toString());
        return ResponseEntity.ok(mobiliteService.proposer(employeId, posteSuggereId, score));
    }

    @GetMapping("/repondre")
    public ResponseEntity<String> repondre(@RequestParam String token, @RequestParam String reponse) {
        return ResponseEntity.ok(mobiliteService.repondre(token, reponse));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN_RH','MANAGER')")
    public ResponseEntity<List<Map<String, Object>>> getAll() {
        return ResponseEntity.ok(mobiliteService.getAll());
    }
}