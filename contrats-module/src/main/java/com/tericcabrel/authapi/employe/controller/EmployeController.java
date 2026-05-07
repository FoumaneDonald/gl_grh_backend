package com.tericcabrel.authapi.employe.controller;

import com.tericcabrel.authapi.contrats.config.JwtUtil;
import com.tericcabrel.authapi.employe.entity.Employe;
import com.tericcabrel.authapi.employe.service.EmployeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/employes")
public class EmployeController {

    @Autowired
    private EmployeService employeService;

    @Autowired
    @Qualifier("contratsJwtUtil")
    private JwtUtil jwtUtil;

    @PostMapping
    public ResponseEntity<Employe> creer(@RequestBody Employe employe) {
        return ResponseEntity.ok(employeService.creer(employe));
    }

    @GetMapping
    public List<Employe> getAll() { return employeService.findAll(); }

    @GetMapping("/tous")
    public List<Employe> getTous() { return employeService.findAll(); }

    @GetMapping("/operants")
    public List<Employe> getOperants() { return employeService.findOperants(); }

    @GetMapping("/chefs-service")
    public List<Employe> getChefsService() { return employeService.findChefsService(); }

    @GetMapping("/profil")
    public ResponseEntity<Employe> getProfil(HttpServletRequest request) {
        return ResponseEntity.ok(employeService.findById(extractId(request)));
    }

    @PutMapping("/profil")
    public ResponseEntity<Employe> modifierProfil(@RequestBody Map<String, String> body,
                                                   HttpServletRequest request) {
        Long id = extractId(request);
        return ResponseEntity.ok(employeService.modifierProfil(id, body.get("nom"), body.get("famille")));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Employe> modifier(@PathVariable Long id,
                                             @RequestBody Employe employe,
                                             HttpServletRequest request) {
        return ResponseEntity.ok(employeService.modifier(id, employe, extractId(request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerParDirecteur(@PathVariable Long id,
                                                       HttpServletRequest request) {
        employeService.supprimer(id, extractId(request));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/operants/{id}")
    public ResponseEntity<Void> supprimerOperant(@PathVariable Long id) {
        employeService.supprimerOperant(id);
        return ResponseEntity.noContent().build();
    }

    // OPERANT ou CHEF_SERVICE — refuse son contrat et supprime son compte
    @DeleteMapping("/moi")
    public ResponseEntity<?> supprimerMonCompte(HttpServletRequest request) {
        try {
            employeService.supprimerMonCompte(extractId(request));
            return ResponseEntity.ok(Map.of("message", "Compte supprimé."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    private Long extractId(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        return jwtUtil.extractId(token);
    }
}
