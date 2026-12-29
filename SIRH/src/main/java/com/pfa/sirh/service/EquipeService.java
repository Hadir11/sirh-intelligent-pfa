package com.pfa.sirh.service;

import com.pfa.sirh.dto.equipe.EquipeCreateDTO;
import com.pfa.sirh.dto.equipe.EquipeDTO;
import com.pfa.sirh.dto.equipe.EquipeUpdateDTO;
import com.pfa.sirh.entity.Departement;
import com.pfa.sirh.entity.Employe;
import com.pfa.sirh.entity.Equipe;
import com.pfa.sirh.entity.enums.Role;
import com.pfa.sirh.repository.DepartementRepository;
import com.pfa.sirh.repository.EmployeRepository;
import com.pfa.sirh.repository.EquipeRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EquipeService {

    private final EquipeRepository    equipeRepo;
    private final DepartementRepository departementRepo;
    private final EmployeRepository   employeRepo;
public EquipeDTO creer(EquipeCreateDTO dto) {

    if (equipeRepo.existsByNomAndDepartementId(dto.getNom(), dto.getDepartementId())) {
        throw new RuntimeException(
            "Une équipe '" + dto.getNom() + "' existe déjà dans ce département");
    }

    Departement departement = departementRepo.findById(dto.getDepartementId())
        .orElseThrow(() -> new EntityNotFoundException("Département introuvable"));

    Equipe equipe = Equipe.builder()
        .nom(dto.getNom())
        .description(dto.getDescription())
        .departement(departement)
        .build();

    if (dto.getManagerId() != null) {
        Employe manager = employeRepo.findById(dto.getManagerId())
            .orElseThrow(() -> new EntityNotFoundException("Manager introuvable"));

        validerManager(manager);
        equipe.setManager(manager);
    }

    // Sauvegarder l'équipe
    equipe = equipeRepo.save(equipe);

    // Associer aussi l'équipe au manager
    if (equipe.getManager() != null) {
        Employe manager = equipe.getManager();
        manager.setEquipe(equipe);
        employeRepo.save(manager);
    }

    return toDTO(equipe);
}



public EquipeDTO modifier(Long id, EquipeUpdateDTO dto) {

    Equipe equipe = equipeRepo.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Équipe introuvable : " + id));

    if (dto.getNom() != null) {
        equipe.setNom(dto.getNom());
    }

    if (dto.getDescription() != null) {
        equipe.setDescription(dto.getDescription());
    }

    if (dto.getManagerId() != null) {
        Employe manager = employeRepo.findById(dto.getManagerId())
            .orElseThrow(() -> new EntityNotFoundException("Manager introuvable"));

        validerManager(manager);
        equipe.setManager(manager);
    }

    // Sauvegarder l'équipe
    equipe = equipeRepo.save(equipe);

    // Associer aussi l'équipe au manager
    if (equipe.getManager() != null) {
        Employe manager = equipe.getManager();
        manager.setEquipe(equipe);
        employeRepo.save(manager);
    }

    return toDTO(equipe);
}
    

    public void supprimer(Long id) {
    Equipe equipe = equipeRepo.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Équipe introuvable : " + id));

    Long managerId = equipe.getManager() != null ? equipe.getManager().getId() : null;

    long nbMembresHorsManager = employeRepo.findAll().stream()
        .filter(e -> e.getEquipe() != null && e.getEquipe().getId().equals(id))
        .filter(e -> managerId == null || !e.getId().equals(managerId))
        .count();

    if (nbMembresHorsManager > 0) {
        throw new RuntimeException(
            "Impossible de supprimer : " + nbMembresHorsManager + " membre(s) dans cette équipe");
    }

    // Détacher le manager de l'équipe avant suppression
    if (equipe.getManager() != null) {
        Employe manager = equipe.getManager();
        manager.setEquipe(null);
        employeRepo.save(manager);
    }

    equipeRepo.deleteById(id);
}

    // ── Affecter un employé à une équipe ─────────────────
    public void affecterEmploye(Long equipeId, Long employeId) {
        Equipe equipe = equipeRepo.findById(equipeId)
            .orElseThrow(() -> new EntityNotFoundException("Équipe introuvable"));
        Employe employe = employeRepo.findById(employeId)
            .orElseThrow(() -> new EntityNotFoundException("Employé introuvable"));

        // Vérifier que l'employé est dans le bon département
        if (employe.getDepartement() != null
                && !employe.getDepartement().getId().equals(equipe.getDepartement().getId())) {
            throw new RuntimeException(
                "L'employé appartient au département '"
                + employe.getDepartement().getNom()
                + "' — cette équipe est dans '"
                + equipe.getDepartement().getNom() + "'");
        }

        employe.setEquipe(equipe);
        // Synchronise aussi le département si non défini
        if (employe.getDepartement() == null) {
            employe.setDepartement(equipe.getDepartement());
        }
        employeRepo.save(employe);
        log.info("Employé {} affecté à l'équipe {}", employe.getPrenom(), equipe.getNom());
    }

    // ── Retirer un employé d'une équipe ──────────────────
    public void retirerEmploye(Long employeId) {
        Employe employe = employeRepo.findById(employeId)
            .orElseThrow(() -> new EntityNotFoundException("Employé introuvable"));
        employe.setEquipe(null);
        employeRepo.save(employe);
    }

    @Transactional(readOnly = true)
    public EquipeDTO getById(Long id) {
        return toDTO(equipeRepo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Équipe introuvable : " + id)));
    }

    @Transactional(readOnly = true)
    public List<EquipeDTO> getAll() {
        return equipeRepo.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EquipeDTO> getByDepartement(Long departementId) {
        return equipeRepo.findByDepartementId(departementId)
            .stream().map(this::toDTO).collect(Collectors.toList());
    }

    private void validerManager(Employe manager) {
        if (manager.getUtilisateur() == null
                || manager.getUtilisateur().getRole() != Role.MANAGER) {
            throw new RuntimeException(
                manager.getPrenom() + " " + manager.getNom()
                + " n'a pas le rôle MANAGER — impossible de le désigner comme chef d'équipe");
        }
    }

    private EquipeDTO toDTO(Equipe e) {
        Long nb = equipeRepo.countMembresByEquipeId(e.getId());
        return EquipeDTO.builder()
            .id(e.getId())
            .nom(e.getNom())
            .description(e.getDescription())
            .departementId(e.getDepartement().getId())
            .departementNom(e.getDepartement().getNom())
            .managerId(e.getManager() != null ? e.getManager().getId() : null)
            .managerNomComplet(e.getManager() != null
                ? e.getManager().getPrenom() + " " + e.getManager().getNom() : null)
            .nombreMembres(nb.intValue())
            .build();
    }
}