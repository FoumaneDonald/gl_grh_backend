package com.tericcabrel.authapi.contrats.controller;

import com.tericcabrel.authapi.contrats.config.JwtUtil;
import com.tericcabrel.authapi.contrats.entity.Contrat;
import com.tericcabrel.authapi.contrats.service.ContratService;
import com.tericcabrel.authapi.echelon.entity.Echelon;
import com.tericcabrel.authapi.echelon.repository.EchelonRepository;
import com.tericcabrel.authapi.employe.entity.Employe;
import com.tericcabrel.authapi.employe.repository.EmployeRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/contrats")
public class ContratController {

    @Autowired private ContratService    contratService;
    @Autowired private EchelonRepository echelonRepository;
    @Autowired private EmployeRepository employeRepository;

    @Autowired
    @Qualifier("contratsJwtUtil")
    private JwtUtil jwtUtil;

    // CHEF_SERVICE — créer un contrat
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, Object> payload,
                                    HttpServletRequest request) {
        try {
            Long chefId = extractId(request);

            @SuppressWarnings("unchecked")
            Map<String, Object> operantMap = (Map<String, Object>) payload.get("operant");
            if (operantMap == null || operantMap.get("id") == null)
                return ResponseEntity.badRequest().body("L'employé est obligatoire");

            Long employeId = ((Number) operantMap.get("id")).longValue();
            Employe employe = employeRepository.findById(employeId)
                .orElseThrow(() -> new RuntimeException("Employé introuvable : " + employeId));

            String typeContrat = (String) payload.get("typeContrat");
            if (typeContrat == null || typeContrat.isBlank())
                return ResponseEntity.badRequest().body("Le type de contrat est obligatoire");

            String dateDebutStr = (String) payload.get("dateDebut");
            if (dateDebutStr == null || dateDebutStr.isBlank())
                return ResponseEntity.badRequest().body("La date de début est obligatoire");

            @SuppressWarnings("unchecked")
            Map<String, Object> echelonMap = (Map<String, Object>) payload.get("echelon");
            if (echelonMap == null || echelonMap.get("id") == null)
                return ResponseEntity.badRequest().body("L'échelon est obligatoire");

            Long echelonId = ((Number) echelonMap.get("id")).longValue();
            Echelon echelon = echelonRepository.findById(echelonId)
                .orElseThrow(() -> new RuntimeException("Échelon introuvable"));

            Contrat contrat = new Contrat();
            contrat.setOperant(employe);
            contrat.setTypeContrat(typeContrat);
            contrat.setDateDebut(LocalDate.parse(dateDebutStr));

            String dateFinStr = (String) payload.get("dateFin");
            if (dateFinStr != null && !dateFinStr.isBlank())
                contrat.setDateFin(LocalDate.parse(dateFinStr));

            contrat.setEchelon(echelon);
            contrat.setCategorie(echelon.getCategorie());

            return ResponseEntity.ok(contratService.creerContrat(contrat, chefId));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // DIRECTEUR — valider (BROUILLON → EN_COURS)
    @PutMapping("/{id}/activer")
    public ResponseEntity<?> activer(@PathVariable Long id) {
        try { return ResponseEntity.ok(contratService.activerContrat(id)); }
        catch (RuntimeException e) { return ResponseEntity.badRequest().body(e.getMessage()); }
    }

    // EMPLOYE (CHEF_SERVICE ou OPERANT) — signer son contrat (EN_COURS → ACCEPTE)
    @PutMapping("/{id}/accepter")
    public ResponseEntity<?> accepter(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long employeId = extractId(request);
            return ResponseEntity.ok(contratService.accepterContrat(id, employeId));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // DIRECTEUR — annuler un contrat
    @PutMapping("/{id}/annuler")
    public ResponseEntity<?> annuler(@PathVariable Long id,
                                     @RequestBody Map<String, String> body) {
        try { return ResponseEntity.ok(contratService.annulerContrat(id, body.get("motif"))); }
        catch (RuntimeException e) { return ResponseEntity.badRequest().body(e.getMessage()); }
    }

    // DIRECTEUR — terminer un contrat
    @PutMapping("/{id}/terminer")
    public ResponseEntity<?> terminer(@PathVariable Long id) {
        try { return ResponseEntity.ok(contratService.terminerContrat(id)); }
        catch (RuntimeException e) { return ResponseEntity.badRequest().body(e.getMessage()); }
    }

    // DIRECTEUR / CHEF_SERVICE — tous les contrats
    @GetMapping
    public List<Contrat> getAll() { return contratService.findAll(); }

    // EMPLOYE — son propre contrat (OPERANT et CHEF_SERVICE)
    @GetMapping("/mon-contrat")
    public ResponseEntity<List<Contrat>> getMonContrat(HttpServletRequest request) {
        Long id = extractId(request);
        return ResponseEntity.ok(contratService.findByEmployeId(id));
    }

    private Long extractId(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        return jwtUtil.extractId(token);
    }
}
