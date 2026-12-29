package com.pfa.sirh.service;

import com.pfa.sirh.dto.employe.EmployeCreateDTO;
import com.pfa.sirh.dto.employe.EmployeDTO;
import com.pfa.sirh.dto.employe.EmployeUpdateDTO;
import com.pfa.sirh.entity.*;
import com.pfa.sirh.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeService {

    private final EmployeRepository     employeRepo;
    private final UtilisateurRepository utilisateurRepo;
    private final DepartementRepository departementRepo;
    private final PosteRepository       posteRepo;
    private final GradeRepository       gradeRepo;
    private final CompetenceRepository  competenceRepo;
    private final EquipeRepository equipeRepo;
    
    public EmployeDTO creer(EmployeCreateDTO dto) {

        if (employeRepo.existsByMatricule(dto.getMatricule())) {
            throw new RuntimeException(
                "Matricule déjà existant : " + dto.getMatricule());
        }

        Utilisateur utilisateur = utilisateurRepo
            .findById(dto.getUtilisateurId())
            .orElseThrow(() -> new EntityNotFoundException(
                "Utilisateur introuvable : " + dto.getUtilisateurId()));

        Employe employe = Employe.builder()
            .matricule(dto.getMatricule() != null && !dto.getMatricule().isEmpty()
        ? dto.getMatricule()
        : "EMP" + System.currentTimeMillis())
            .nom(dto.getNom())
            .prenom(dto.getPrenom())
            .dateNaissance(dto.getDateNaissance())
            .dateEmbauche(dto.getDateEmbauche())
            .telephone(dto.getTelephone())
            .adresse(dto.getAdresse())
            .situationFamiliale(dto.getSituationFamiliale())
            .photo(dto.getPhoto())
            .utilisateur(utilisateur)
            .build();

        if (dto.getDepartementId() != null) {
            employe.setDepartement(departementRepo
                .findById(dto.getDepartementId())
                .orElseThrow(() -> new EntityNotFoundException("Département introuvable")));
        }

        if (dto.getPosteId() != null) {
            employe.setPoste(posteRepo
                .findById(dto.getPosteId())
                .orElseThrow(() -> new EntityNotFoundException("Poste introuvable")));
        }

        if (dto.getGradeId() != null) {
            employe.setGrade(gradeRepo
                .findById(dto.getGradeId())
                .orElseThrow(() -> new EntityNotFoundException("Grade introuvable")));
        }

        if (dto.getCompetenceIds() != null && !dto.getCompetenceIds().isEmpty()) {
            Set<Competence> competences = new HashSet<>(
                competenceRepo.findAllById(dto.getCompetenceIds()));
            employe.setCompetences(competences);
        }

        return toDTO(employeRepo.save(employe));
    }

    public EmployeDTO modifier(Long id, EmployeUpdateDTO dto) {

        Employe employe = employeRepo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Employé introuvable : " + id));

        if (dto.getNom()               != null) employe.setNom(dto.getNom());
        if (dto.getPrenom()            != null) employe.setPrenom(dto.getPrenom());
        if (dto.getDateNaissance()     != null) employe.setDateNaissance(dto.getDateNaissance());
        if (dto.getTelephone()         != null) employe.setTelephone(dto.getTelephone());
        if (dto.getAdresse()           != null) employe.setAdresse(dto.getAdresse());
        if (dto.getSituationFamiliale()!= null) employe.setSituationFamiliale(dto.getSituationFamiliale());
        if (dto.getPhoto()             != null) employe.setPhoto(dto.getPhoto());
        if (dto.getEquipeId() != null) {
            com.pfa.sirh.entity.Equipe equipe = equipeRepo.findById(dto.getEquipeId())
                .orElseThrow(() -> new EntityNotFoundException("Équipe introuvable"));
            employe.setEquipe(equipe);
        }
        if (dto.getDepartementId() != null) {
            employe.setDepartement(departementRepo
                .findById(dto.getDepartementId())
                .orElseThrow(() -> new EntityNotFoundException("Département introuvable")));
        }

        if (dto.getPosteId() != null) {
            employe.setPoste(posteRepo
                .findById(dto.getPosteId())
                .orElseThrow(() -> new EntityNotFoundException("Poste introuvable")));
        }

        if (dto.getGradeId() != null) {
            employe.setGrade(gradeRepo
                .findById(dto.getGradeId())
                .orElseThrow(() -> new EntityNotFoundException("Grade introuvable")));
        }

        if (dto.getCompetenceIds() != null) {
            Set<Competence> competences = new HashSet<>(
                competenceRepo.findAllById(dto.getCompetenceIds()));
            employe.setCompetences(competences);
        }

        return toDTO(employeRepo.save(employe));
    }

    public void supprimer(Long id) {
        // Vérifier que l'employé n'est pas manager d'une équipe
        if (!equipeRepo.findByManagerId(id).isEmpty()) {
            throw new RuntimeException(
                "Impossible de supprimer : cet employé est manager d'une équipe. " +
                "Assignez d'abord un autre manager à son équipe.");
        }
        if (!employeRepo.existsById(id)) {
            throw new EntityNotFoundException("Employé introuvable : " + id);
        }
        employeRepo.deleteById(id);
    }

    @Transactional(readOnly = true)
    public EmployeDTO getById(Long id) {
        return toDTO(employeRepo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Employé introuvable : " + id)));
    }

    @Transactional(readOnly = true)
    public List<EmployeDTO> getAll() {
        return employeRepo.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EmployeDTO> getByDepartement(Long departementId) {
        return employeRepo.findByDepartementId(departementId)
            .stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EmployeDTO> rechercher(String keyword) {
        return employeRepo.searchByNomOrPrenom(keyword)
            .stream().map(this::toDTO).collect(Collectors.toList());
    }
@Transactional(readOnly = true)
    public EmployeDTO getByEmail(String email) {
        Employe employe = employeRepo.findByUtilisateurEmail(email)
            .orElseThrow(() -> new EntityNotFoundException(
                "Aucun profil employé associé à " + email));
        return toDTO(employe);
    }
@Transactional(readOnly = true)
    public java.util.Map<String, List<EmployeDTO>> getToutesEquipes() {
        return employeRepo.findAll().stream()
            .collect(java.util.stream.Collectors.groupingBy(
                e -> e.getDepartement() != null ? e.getDepartement().getNom() : "Sans département",
                java.util.stream.Collectors.mapping(this::toDTO, Collectors.toList())
            ));
    }
    @Transactional(readOnly = true)
    public List<EmployeDTO> getEquipeByManagerEmail(String email) {
        Employe manager = employeRepo.findByUtilisateurEmail(email)
            .orElseThrow(() -> new EntityNotFoundException(
                "Profil employé introuvable pour " + email));
        if (manager.getDepartement() == null) {
            return new ArrayList<>();
        }
        return employeRepo.findByDepartementId(manager.getDepartement().getId())
            .stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }
    public EmployeDTO toDTO(Employe e) {
        return EmployeDTO.builder()
            .id(e.getId())
            .matricule(e.getMatricule())
            .nom(e.getNom())
            .prenom(e.getPrenom())
            .dateNaissance(e.getDateNaissance())
            .dateEmbauche(e.getDateEmbauche())
            .telephone(e.getTelephone())
            .adresse(e.getAdresse())
            .situationFamiliale(e.getSituationFamiliale())
            .photo(e.getPhoto())
            .utilisateurId(e.getUtilisateur() != null ? e.getUtilisateur().getId()    : null)
            .email(e.getUtilisateur() != null ? e.getUtilisateur().getEmail() : null)
            .role(e.getUtilisateur() != null ? e.getUtilisateur().getRole()  : null)
            .departementId(e.getDepartement() != null ? e.getDepartement().getId()  : null)
            .departementNom(e.getDepartement() != null ? e.getDepartement().getNom() : null)
            .posteId(e.getPoste() != null ? e.getPoste().getId()       : null)
            .posteIntitule(e.getPoste() != null ? e.getPoste().getIntitule() : null)
            .gradeId(e.getGrade() != null ? e.getGrade().getId()       : null)
            .gradeLibelle(e.getGrade() != null ? e.getGrade().getLibelle() : null)
            .gradeEchelon(e.getGrade() != null ? e.getGrade().getEchelon() : null)
            .competences(e.getCompetences() != null
                ? e.getCompetences().stream().map(Competence::getLibelle).collect(Collectors.toSet())
                : new HashSet<>())

            .equipeId(e.getEquipe() != null ? e.getEquipe().getId() : null)
            .equipeNom(e.getEquipe() != null ? e.getEquipe().getNom() : null)
            .build();
    }
}