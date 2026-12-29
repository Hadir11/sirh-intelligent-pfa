package com.pfa.sirh.controller;

import com.pfa.sirh.config.JwtUtil;
import com.pfa.sirh.service.ChatbotService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chatbot")
@RequiredArgsConstructor
public class ChatbotController {

    private final ChatbotService chatbotService;
    private final JwtUtil        jwtUtil;

    @PostMapping("/demander")
    @PreAuthorize("hasAnyRole('EMPLOYE','MANAGER','RECRUTEUR','ADMIN_RH','CANDIDAT')")
    public ResponseEntity<Map<String, Object>> demander(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, String> body) {

        String email = jwtUtil.extractEmail(authHeader.replace("Bearer ", ""));
        String question = body.get("question");

        return ResponseEntity.ok(chatbotService.repondre(question, email));
    }
}