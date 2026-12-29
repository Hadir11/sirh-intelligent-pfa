package com.pfa.sirh.controller;
import com.pfa.sirh.entity.enums.StatutCandidature;
import com.pfa.sirh.entity.enums.StatutEntretien;
import com.pfa.sirh.entity.enums.StatutOffre;
import com.pfa.sirh.repository.*;
import com.pfa.sirh.config.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final EmployeRepository     employeRepo;
    private final DepartementRepository departementRepo;
    private final OffreEmploiRepository offreRepo;
    private final CandidatureRepository candidatureRepo;
    private final EntretienRepository   entretienRepo;
    private final CompetenceRepository  competenceRepo;
    private final JwtUtil jwtUtil;
    
    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'MANAGER')")
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = new LinkedHashMap<>();

        // ── EFFECTIFS ─────────────────────────────────────
        long totalEmployes = employeRepo.count();
        stats.put("totalEmployes", totalEmployes);

        // Répartition par département
        List<Map<String, Object>> parDepartement = departementRepo.findAll().stream()
            .map(d -> {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("departement", d.getNom());
                item.put("nombre", employeRepo.findByDepartementId(d.getId()).size());
                return item;
            })
            .filter(m -> (int) m.get("nombre") > 0)
            .sorted((a, b) -> Integer.compare((int) b.get("nombre"), (int) a.get("nombre")))
            .collect(Collectors.toList());
        stats.put("effectifsParDepartement", parDepartement);

        // Nouveaux employés ce mois
        LocalDate debutMois = LocalDate.now().withDayOfMonth(1);
        long nouveauxCeMois = employeRepo.findAll().stream()
            .filter(e -> e.getDateEmbauche() != null
                      && !e.getDateEmbauche().isBefore(debutMois))
            .count();
        stats.put("nouveauxEmployesCeMois", nouveauxCeMois);

        // ── RECRUTEMENT ───────────────────────────────────
        long offresOuvertes = offreRepo.findByStatut(StatutOffre.OUVERTE).size();
        stats.put("offresOuvertes", offresOuvertes);

        long candidaturesEnAttente = candidatureRepo.findByStatut(StatutCandidature.EN_ATTENTE).size();
        stats.put("candidaturesEnAttente", candidaturesEnAttente);

        // Entretiens planifiés cette semaine
        LocalDateTime debutSemaine = LocalDateTime.now().with(
            java.time.DayOfWeek.MONDAY).toLocalDate().atStartOfDay();
        LocalDateTime finSemaine = debutSemaine.plusDays(7);
        long entretiensASemaine = entretienRepo.findAll().stream()
            .filter(e -> e.getStatut() == StatutEntretien.PLANIFIE
                      && e.getDateHeure() != null
                      && e.getDateHeure().isAfter(debutSemaine)
                      && e.getDateHeure().isBefore(finSemaine))
            .count();
        stats.put("entretiensASemaine", entretiensASemaine);

        // Sélections en cours (candidatures avec token envoyé, réponse EN_ATTENTE)
        long selectionsEnCours = candidatureRepo.findAll().stream()
            .filter(c -> c.getTokenConfirmation() != null
                      && c.getReponse() != null
                      && c.getReponse().name().equals("EN_ATTENTE"))
            .count();
        stats.put("selectionsEnCours", selectionsEnCours);

        // ── COMPÉTENCES ───────────────────────────────────
        long totalCompetences = competenceRepo.count();
        stats.put("totalCompetences", totalCompetences);

        // ── ACTIVITÉ RÉCENTE ──────────────────────────────
        List<Map<String, Object>> dernieresCandidatures = candidatureRepo.findAll().stream()
            .sorted((a, b) -> b.getDateSoumission().compareTo(a.getDateSoumission()))
            .limit(5)
            .map(c -> {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("candidat", c.getCandidat().getPrenom() + " " + c.getCandidat().getNom());
                item.put("offre", c.getOffre().getTitre());
                item.put("statut", c.getStatut().name());
                item.put("score", c.getScoreMatchingNLP());
                item.put("date", c.getDateSoumission().toLocalDate().toString());
                return item;
            })
            .collect(Collectors.toList());
        stats.put("dernieresCandidatures", dernieresCandidatures);

        List<Map<String, Object>> derniersEmployes = employeRepo.findAll().stream()
            .filter(e -> e.getDateEmbauche() != null)
            .sorted((a, b) -> b.getDateEmbauche().compareTo(a.getDateEmbauche()))
            .limit(5)
            .map(e -> {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("nom", e.getPrenom() + " " + e.getNom());
                item.put("poste", e.getPoste() != null ? e.getPoste().getIntitule() : "—");
                item.put("departement", e.getDepartement() != null ? e.getDepartement().getNom() : "—");
                item.put("dateEmbauche", e.getDateEmbauche().toString());
                return item;
            })
            .collect(Collectors.toList());
        stats.put("derniersEmployes", derniersEmployes);

        return ResponseEntity.ok(stats);
    }
    @GetMapping("/dashboard-recruteur")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR')")
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> getDashboardRecruteur() {
        Map<String, Object> stats = new LinkedHashMap<>();

        // Offres actives
        List<com.pfa.sirh.entity.OffreEmploi> offresOuvertes =
            offreRepo.findByStatut(StatutOffre.OUVERTE);
        stats.put("offresActives", offresOuvertes.size());

        // Candidatures en attente (toutes offres confondues)
        long candidaturesEnAttente = candidatureRepo.findByStatut(StatutCandidature.EN_ATTENTE).size();
        stats.put("candidaturesEnAttente", candidaturesEnAttente);

        // Répartition candidatures par offre (offres ouvertes uniquement)
        List<Map<String, Object>> parOffre = offresOuvertes.stream().map(o -> {
            long nb = candidatureRepo.findByOffreId(o.getId()).stream()
                .filter(c -> c.getStatut() == StatutCandidature.EN_ATTENTE)
                .count();
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("offreId", o.getId());
            item.put("offreTitre", o.getTitre());
            item.put("nombreCandidatures", nb);
            return item;
        })
        .filter(m -> (long) m.get("nombreCandidatures") > 0)
        .sorted((a, b) -> Long.compare((long) b.get("nombreCandidatures"), (long) a.get("nombreCandidatures")))
        .collect(Collectors.toList());
        stats.put("candidaturesParOffre", parOffre);

        // Entretiens à venir cette semaine
        LocalDateTime maintenant = LocalDateTime.now();
        LocalDateTime finSemaine = maintenant.plusDays(7);
        List<Map<String, Object>> entretiensAVenir = entretienRepo.findAll().stream()
            .filter(e -> e.getStatut() == StatutEntretien.PLANIFIE
                      && e.getDateHeure() != null
                      && e.getDateHeure().isAfter(maintenant)
                      && e.getDateHeure().isBefore(finSemaine))
            .sorted((a, b) -> a.getDateHeure().compareTo(b.getDateHeure()))
            .limit(5)
            .map(e -> {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("candidat", e.getCandidature().getCandidat().getPrenom() + " "
                    + e.getCandidature().getCandidat().getNom());
                item.put("offre", e.getCandidature().getOffre().getTitre());
                item.put("type", e.getType().name());
                item.put("dateHeure", e.getDateHeure().toString());
                item.put("lieu", e.getLieu());
                return item;
            })
            .collect(Collectors.toList());
        stats.put("entretiensAVenir", entretiensAVenir);
        stats.put("nombreEntretiensAVenir", entretiensAVenir.size());

        // Sélections en cours
        long selectionsEnCours = candidatureRepo.findAll().stream()
            .filter(c -> Boolean.TRUE.equals(c.getSelectionne())
                      && c.getReponse() != null
                      && c.getReponse().name().equals("EN_ATTENTE"))
            .count();
        stats.put("selectionsEnCours", selectionsEnCours);

        // Dernières candidatures reçues
        List<Map<String, Object>> dernieresCandidatures = candidatureRepo.findAll().stream()
            .sorted((a, b) -> b.getDateSoumission().compareTo(a.getDateSoumission()))
            .limit(5)
            .map(c -> {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("candidat", c.getCandidat().getPrenom() + " " + c.getCandidat().getNom());
                item.put("offre", c.getOffre().getTitre());
                item.put("score", c.getScoreMatchingNLP());
                item.put("date", c.getDateSoumission().toLocalDate().toString());
                return item;
            })
            .collect(Collectors.toList());
        stats.put("dernieresCandidatures", dernieresCandidatures);

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/dashboard-employe")
    @PreAuthorize("hasAnyRole('EMPLOYE', 'RECRUTEUR', 'MANAGER', 'ADMIN_RH')")
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> getDashboardEmploye(
            @RequestHeader("Authorization") String authHeader) {

        String email = jwtUtil.extractEmail(authHeader.replace("Bearer ", ""));
        com.pfa.sirh.entity.Employe employe = employeRepo.findByUtilisateurEmail(email)
            .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException(
                "Profil employé introuvable"));

        Map<String, Object> stats = new LinkedHashMap<>();

        stats.put("nom", employe.getPrenom() + " " + employe.getNom());
        stats.put("matricule", employe.getMatricule());
        stats.put("posteIntitule", employe.getPoste() != null ? employe.getPoste().getIntitule() : null);
        stats.put("departementNom", employe.getDepartement() != null ? employe.getDepartement().getNom() : null);
        stats.put("equipeNom", employe.getEquipe() != null ? employe.getEquipe().getNom() : null);
        stats.put("gradeLibelle", employe.getGrade() != null ? employe.getGrade().getLibelle() : null);
        stats.put("gradeEchelon", employe.getGrade() != null ? employe.getGrade().getEchelon() : null);

        // Ancienneté
        if (employe.getDateEmbauche() != null) {
            java.time.Period anciennete = java.time.Period.between(
                employe.getDateEmbauche(), java.time.LocalDate.now());
            stats.put("anneesAnciennete", anciennete.getYears());
            stats.put("moisAnciennete", anciennete.getMonths());
            stats.put("dateEmbauche", employe.getDateEmbauche().toString());
        }

        // Compétences
        List<String> competences = employe.getCompetences().stream()
            .map(c -> c.getLibelle())
            .collect(Collectors.toList());
        stats.put("nombreCompetences", competences.size());
        stats.put("competences", competences);

        // Manager de l'équipe (si applicable)
        if (employe.getEquipe() != null && employe.getEquipe().getManager() != null) {
            var manager = employe.getEquipe().getManager();
            stats.put("managerNom", manager.getPrenom() + " " + manager.getNom());
        }

        return ResponseEntity.ok(stats);
    }
}