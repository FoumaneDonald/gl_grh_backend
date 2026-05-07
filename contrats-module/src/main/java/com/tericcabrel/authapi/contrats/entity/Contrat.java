package com.tericcabrel.authapi.contrats.entity;

import com.tericcabrel.authapi.categorie.entity.Categorie;
import com.tericcabrel.authapi.echelon.entity.Echelon;
import com.tericcabrel.authapi.employe.entity.Employe;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "contrats")
public class Contrat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "operant_id", nullable = true)
    private Employe operant;

    @ManyToOne
    @JoinColumn(name = "chef_service_id")
    private Employe chefService;

    private String typeContrat;
    private LocalDate dateDebut;
    private LocalDate dateFin;

    @Enumerated(EnumType.STRING)
    private StatutContrat statut = StatutContrat.BROUILLON;

    @ManyToOne
    private Categorie categorie;

    @ManyToOne
    private Echelon echelon;

    private LocalDateTime dateCreation = LocalDateTime.now();

    public enum StatutContrat {
        BROUILLON,   // créé par le chef de service
        EN_COURS,    // validé par le directeur — l'employé peut signer
        ACCEPTE,     // signé par l'employé
        TERMINE,     // terminé par le directeur
        ANNULE       // annulé
    }

    public boolean isModifiable() { return this.statut == StatutContrat.BROUILLON; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Employe getOperant() { return operant; }
    public void setOperant(Employe operant) { this.operant = operant; }

    public Employe getChefService() { return chefService; }
    public void setChefService(Employe chefService) { this.chefService = chefService; }

    public String getTypeContrat() { return typeContrat; }
    public void setTypeContrat(String typeContrat) { this.typeContrat = typeContrat; }

    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }

    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }

    public StatutContrat getStatut() { return statut; }
    public void setStatut(StatutContrat statut) { this.statut = statut; }

    public Categorie getCategorie() { return categorie; }
    public void setCategorie(Categorie categorie) { this.categorie = categorie; }

    public Echelon getEchelon() { return echelon; }
    public void setEchelon(Echelon echelon) { this.echelon = echelon; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
}
