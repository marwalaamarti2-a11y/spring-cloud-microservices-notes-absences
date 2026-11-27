package com.ensaf.absenceservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

@Entity
public class Absence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(unique = true, nullable = false)
    private String cne;

    @NotBlank
    private String nom;

    @NotBlank
    private String prenom;

    private String niveau;

    @NotNull
    @PositiveOrZero
    private Double heuresAbsence;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCne() { return cne; }
    public void setCne(String cne) { this.cne = cne; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getNiveau() { return niveau; }
    public void setNiveau(String niveau) { this.niveau = niveau; }

    public Double getHeuresAbsence() { return heuresAbsence; }
    public void setHeuresAbsence(Double heuresAbsence) { this.heuresAbsence = heuresAbsence; }
}
