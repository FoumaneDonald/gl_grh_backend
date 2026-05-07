package com.tericcabrel.authapi.contrats.service;

import com.tericcabrel.authapi.categorie.repository.CategorieRepository;
import com.tericcabrel.authapi.contrats.entity.Contrat;
import com.tericcabrel.authapi.echelon.entity.Echelon;
import com.tericcabrel.authapi.echelon.repository.EchelonRepository;
import com.tericcabrel.authapi.employe.entity.Employe;
import com.tericcabrel.authapi.employe.repository.EmployeRepository;
import com.tericcabrel.authapi.contrats.repository.ContratRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContratService {

    @Autowired private ContratRepository   contratRepository;
    @Autowired private EmployeRepository   employeRepository;
    @Autowired private EchelonRepository   echelonRepository;
    @Autowired private CategorieRepository categorieRepository;

    // CHEF_SERVICE — créer un contrat pour n'importe quel employé (sauf directeur)
    @Transactional
    public Contrat creerContrat(Contrat contrat, Long chefServiceId) {
        if (contrat.getOperant() == null || contrat.getOperant().getId() == null)
            throw new RuntimeException("L'employé est obligatoire");

        Employe employe = employeRepository.findById(contrat.getOperant().getId())
                .orElseThrow(() -> new RuntimeException("Employé introuvable"));

        if (employe.getRole() == Employe.Role.DIRECTEUR)
            throw new RuntimeException("Un directeur ne peut pas avoir de contrat");

        contratRepository.findByOperantAndStatutNot(employe, Contrat.StatutContrat.ANNULE)
            .ifPresent(c -> {
                if (c.getStatut() != Contrat.StatutContrat.TERMINE)
                    throw new RuntimeException("Cet employé a déjà un contrat actif");
            });

        Employe chefService = employeRepository.findById(chefServiceId)
                .orElseThrow(() -> new RuntimeException("Chef de service introuvable"));

        if (contrat.getEchelon() == null || contrat.getEchelon().getId() == null)
            throw new RuntimeException("L'échelon est obligatoire");

        Echelon echelon = echelonRepository.findById(contrat.getEchelon().getId())
                .orElseThrow(() -> new RuntimeException("Échelon introuvable"));

        contrat.setOperant(employe);
        contrat.setChefService(chefService);
        contrat.setEchelon(echelon);
        contrat.setCategorie(echelon.getCategorie());
        contrat.setStatut(Contrat.StatutContrat.BROUILLON);
        return contratRepository.save(contrat);
    }

    // DIRECTEUR — valider (BROUILLON → EN_COURS) — l'employé peut alors signer
    @Transactional
    public Contrat activerContrat(Long id) {
        Contrat contrat = findById(id);
        if (contrat.getStatut() != Contrat.StatutContrat.BROUILLON)
            throw new RuntimeException("Seul un contrat BROUILLON peut être activé");
        contrat.setStatut(Contrat.StatutContrat.EN_COURS);
        return contratRepository.save(contrat);
    }

    // EMPLOYE — signer son contrat (EN_COURS → ACCEPTE)
    @Transactional
    public Contrat accepterContrat(Long contratId, Long employeId) {
        Contrat contrat = findById(contratId);
        if (contrat.getOperant() == null || !contrat.getOperant().getId().equals(employeId))
            throw new RuntimeException("Ce contrat ne vous appartient pas");
        if (contrat.getStatut() != Contrat.StatutContrat.EN_COURS)
            throw new RuntimeException("Seul un contrat EN_COURS peut être signé");
        contrat.setStatut(Contrat.StatutContrat.ACCEPTE);
        return contratRepository.save(contrat);
    }

    // Appelé avant suppression du compte — détache le lien FK
    @Transactional
    public void annulerContratsEmploye(Long employeId) {
        for (Contrat c : contratRepository.findByOperantId(employeId)) {
            if (c.getStatut() != Contrat.StatutContrat.TERMINE
             && c.getStatut() != Contrat.StatutContrat.ANNULE) {
                c.setStatut(Contrat.StatutContrat.ANNULE);
            }
            c.setOperant(null);
            contratRepository.save(c);
        }
    }

    // DIRECTEUR — annuler un contrat
    @Transactional
    public Contrat annulerContrat(Long id, String motif) {
        if (motif == null || motif.isEmpty()) throw new RuntimeException("Motif obligatoire");
        Contrat contrat = findById(id);
        contrat.setStatut(Contrat.StatutContrat.ANNULE);
        return contratRepository.save(contrat);
    }

    // DIRECTEUR — terminer un contrat
    @Transactional
    public Contrat terminerContrat(Long id) {
        Contrat contrat = findById(id);
        if (contrat.getStatut() != Contrat.StatutContrat.EN_COURS
         && contrat.getStatut() != Contrat.StatutContrat.ACCEPTE)
            throw new RuntimeException("Seul un contrat EN_COURS ou ACCEPTE peut être terminé");
        contrat.setStatut(Contrat.StatutContrat.TERMINE);
        return contratRepository.save(contrat);
    }

    public List<Contrat> findAll() { return contratRepository.findAll(); }

    public List<Contrat> findByEmployeId(Long employeId) {
        return contratRepository.findByOperantId(employeId);
    }

    private Contrat findById(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contrat introuvable"));
    }
}
