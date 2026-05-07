package com.tericcabrel.authapi.echelon.entity;

import com.tericcabrel.authapi.categorie.entity.Categorie;
import jakarta.persistence.*;

@Entity
@Table(name = "echelons")
public class Echelon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;
    private Double indiceSalarial;

    @ManyToOne
    @JoinColumn(name = "categorie_id")
    private Categorie categorie;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public Double getIndiceSalarial() { return indiceSalarial; }
    public void setIndiceSalarial(Double indiceSalarial) { this.indiceSalarial = indiceSalarial; }

    public Categorie getCategorie() { return categorie; }
    public void setCategorie(Categorie categorie) { this.categorie = categorie; }
}
