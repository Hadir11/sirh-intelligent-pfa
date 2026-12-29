package com.pfa.sirh.service;

import com.pfa.sirh.config.JwtUtil;
import com.pfa.sirh.dto.auth.AuthResponse;
import com.pfa.sirh.dto.auth.LoginRequest;
import com.pfa.sirh.dto.auth.RegisterRequest;
import com.pfa.sirh.entity.Utilisateur;
import com.pfa.sirh.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UtilisateurRepository utilisateurRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthResponse login(LoginRequest request) {
        Utilisateur utilisateur = utilisateurRepo
            .findByEmail(request.getEmail())
            .orElseThrow(() -> new RuntimeException("Email introuvable"));

        if (!utilisateur.getActif()) {
            throw new RuntimeException("Compte désactivé");
        }

        if (!passwordEncoder.matches(request.getMotDePasse(),
                                     utilisateur.getMotDePasse())) {
            throw new RuntimeException("Mot de passe incorrect");
        }

        String token = jwtUtil.generateToken(
            utilisateur.getEmail(),
            utilisateur.getRole().name()
        );

        return AuthResponse.builder()
            .token(token)
            .email(utilisateur.getEmail())
            .role(utilisateur.getRole())
            .utilisateurId(utilisateur.getId())
            .build();
    }

    public AuthResponse me(String email) {
        Utilisateur utilisateur = utilisateurRepo.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Email introuvable"));

        if (!utilisateur.getActif()) {
            throw new RuntimeException("Compte désactivé");
        }

        return AuthResponse.builder()
            .email(utilisateur.getEmail())
            .role(utilisateur.getRole())
            .utilisateurId(utilisateur.getId())
            .build();
    }

    public AuthResponse register(RegisterRequest request) {
        if (utilisateurRepo.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email déjà utilisé");
        }

        Utilisateur utilisateur = Utilisateur.builder()
            .email(request.getEmail())
            .motDePasse(passwordEncoder.encode(request.getMotDePasse()))
            .role(request.getRole())
            .actif(true)
            .build();

        utilisateurRepo.save(utilisateur);

        String token = jwtUtil.generateToken(
            utilisateur.getEmail(),
            utilisateur.getRole().name()
        );

        return AuthResponse.builder()
            .token(token)
            .email(utilisateur.getEmail())
            .role(utilisateur.getRole())
            .utilisateurId(utilisateur.getId())
            .build();
    }
}