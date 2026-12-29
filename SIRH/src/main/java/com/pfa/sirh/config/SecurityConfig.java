package com.pfa.sirh.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(@Lazy JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth

                // ── PUBLIC ────────────────────────────────────────
                .requestMatchers("/api/auth/login").permitAll()
                .requestMatchers("/api/auth/register").hasRole("ADMIN_RH")
                .requestMatchers("/api/auth/me").authenticated()
                .requestMatchers("/api/public/**").permitAll() 
                .requestMatchers("/api/selection/confirmer").permitAll()
                .requestMatchers("/api/selection/**")
                    .hasAnyRole("ADMIN_RH", "RECRUTEUR")
                .requestMatchers("/api/public/cv/**").permitAll()
                .requestMatchers("/api/employes/moi").authenticated()
                .requestMatchers("/api/employes/mon-equipe")
                    .hasAnyRole("ADMIN_RH", "MANAGER")
                .requestMatchers("/api/equipes/**")
                    .hasAnyRole("ADMIN_RH", "MANAGER")
                .requestMatchers("/api/mobilite/repondre").permitAll()
                .requestMatchers("/api/mobilite/**").hasAnyRole("ADMIN_RH", "MANAGER")
                .requestMatchers(HttpMethod.GET, "/api/formations/**")
                    .hasAnyRole("ADMIN_RH", "MANAGER", "EMPLOYE")
                .requestMatchers(HttpMethod.POST, "/api/formations/**")
                    .hasRole("ADMIN_RH")
                .requestMatchers(HttpMethod.PUT, "/api/formations/**")
                    .hasRole("ADMIN_RH")
                .requestMatchers(HttpMethod.DELETE, "/api/formations/**")
                    .hasRole("ADMIN_RH")
                    .requestMatchers("/api/recommandations/**")
                    .hasAnyRole("EMPLOYE","MANAGER","RECRUTEUR","ADMIN_RH")
                // ── EMPLOYÉS ──────────────────────────────────────
                .requestMatchers(HttpMethod.GET, "/api/employes/**")
                    .hasAnyRole("ADMIN_RH", "MANAGER", "EMPLOYE", "RECRUTEUR")
                .requestMatchers(HttpMethod.POST, "/api/employes")
                    .hasRole("ADMIN_RH")
                .requestMatchers(HttpMethod.PUT, "/api/employes/**")
                    .hasRole("ADMIN_RH")
                .requestMatchers(HttpMethod.DELETE, "/api/employes/**")
                    .hasRole("ADMIN_RH")
                    .requestMatchers("/api/matching/repondre").permitAll()
                .requestMatchers("/api/matching/**")
                    .hasAnyRole("ADMIN_RH", "RECRUTEUR")
                .requestMatchers("/api/chatbot/**")
                    .hasAnyRole("EMPLOYE", "MANAGER", "RECRUTEUR", "ADMIN_RH", "CANDIDAT")

                // ── DÉPARTEMENTS ──────────────────────────────────
                .requestMatchers(HttpMethod.GET, "/api/departements/**")
                    .hasAnyRole("ADMIN_RH", "MANAGER", "RECRUTEUR", "EMPLOYE")
                .requestMatchers(HttpMethod.POST, "/api/departements/**")
                    .hasRole("ADMIN_RH")
                .requestMatchers(HttpMethod.PUT, "/api/departements/**")
                    .hasRole("ADMIN_RH")
                .requestMatchers(HttpMethod.DELETE, "/api/departements/**")
                    .hasRole("ADMIN_RH")

                // ── GRADES ────────────────────────────────────────
                .requestMatchers(HttpMethod.GET, "/api/grades/**")
                    .hasAnyRole("ADMIN_RH", "MANAGER", "RECRUTEUR", "EMPLOYE")
                .requestMatchers(HttpMethod.POST, "/api/grades/**")
                    .hasRole("ADMIN_RH")
                .requestMatchers(HttpMethod.PUT, "/api/grades/**")
                    .hasRole("ADMIN_RH")
                .requestMatchers(HttpMethod.DELETE, "/api/grades/**")
                    .hasRole("ADMIN_RH")

                // ── POSTES ────────────────────────────────────────
                .requestMatchers(HttpMethod.GET, "/api/postes/**")
                    .hasAnyRole("ADMIN_RH", "MANAGER", "RECRUTEUR", "EMPLOYE")
                .requestMatchers(HttpMethod.POST, "/api/postes/**")
                    .hasRole("ADMIN_RH")
                .requestMatchers(HttpMethod.PUT, "/api/postes/**")
                    .hasRole("ADMIN_RH")
                .requestMatchers(HttpMethod.DELETE, "/api/postes/**")
                    .hasRole("ADMIN_RH")

                // ── COMPÉTENCES ───────────────────────────────────
                .requestMatchers(HttpMethod.GET, "/api/competences/**")
                    .hasAnyRole("ADMIN_RH", "MANAGER", "RECRUTEUR", "EMPLOYE")
                .requestMatchers(HttpMethod.POST, "/api/competences/**")
                    .hasRole("ADMIN_RH")
                .requestMatchers(HttpMethod.PUT, "/api/competences/**")
                    .hasRole("ADMIN_RH")
                .requestMatchers(HttpMethod.DELETE, "/api/competences/**")
                    .hasRole("ADMIN_RH")

                // ── OFFRES ────────────────────────────────────────
                .requestMatchers(HttpMethod.GET, "/api/offres/**")
                    .hasAnyRole("ADMIN_RH", "RECRUTEUR", "MANAGER", "EMPLOYE", "CANDIDAT")
                .requestMatchers(HttpMethod.POST, "/api/offres")
                    .hasAnyRole("ADMIN_RH", "RECRUTEUR")
                .requestMatchers(HttpMethod.PUT, "/api/offres/**")
                    .hasAnyRole("ADMIN_RH", "RECRUTEUR")
                .requestMatchers(HttpMethod.DELETE, "/api/offres/**")
                    .hasRole("ADMIN_RH")

                // ── CANDIDATS ─────────────────────────────────────
                .requestMatchers(HttpMethod.GET, "/api/candidats/moi")
                    .authenticated()
                .requestMatchers(HttpMethod.GET, "/api/candidats/**")
                    .hasAnyRole("ADMIN_RH", "RECRUTEUR")
                .requestMatchers(HttpMethod.POST, "/api/candidats/**")
                    .hasAnyRole("ADMIN_RH", "RECRUTEUR", "CANDIDAT")
                .requestMatchers(HttpMethod.DELETE, "/api/candidats/**")
                    .hasRole("ADMIN_RH")

                // ── CANDIDATURES ──────────────────────────────────
                // Règle critique : /** pour couvrir /id/valider, /id/rejeter, /id/transformer
                .requestMatchers(HttpMethod.GET, "/api/candidatures/**")
                    .hasAnyRole("ADMIN_RH", "RECRUTEUR", "MANAGER", "CANDIDAT")
                .requestMatchers(HttpMethod.POST, "/api/candidatures/**")
                    .hasAnyRole("ADMIN_RH", "RECRUTEUR", "CANDIDAT")
                .requestMatchers(HttpMethod.PUT, "/api/candidatures/**")
                    .hasAnyRole("ADMIN_RH", "RECRUTEUR")

                // ── ENTRETIENS ────────────────────────────────────
                .requestMatchers("/api/entretiens/**")
                    .hasAnyRole("ADMIN_RH", "RECRUTEUR")
.requestMatchers("/api/gpec/**")
                    .hasAnyRole("ADMIN_RH", "MANAGER")
                    .requestMatchers("/api/stats/**")
                    .hasAnyRole("ADMIN_RH", "MANAGER", "RECRUTEUR","EMPLOYE")
                // ── TOUT LE RESTE ─────────────────────────────────
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        String origins = System.getenv().getOrDefault("CORS_ALLOWED_ORIGINS", "http://localhost:4200");
        config.setAllowedOrigins(Arrays.stream(origins.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}