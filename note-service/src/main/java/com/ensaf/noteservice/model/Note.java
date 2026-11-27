package com.ensaf.noteservice.model;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// Une note avec son coefficient (stockée dans la table de l'étudiant)
@Embeddable
public class Note {

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("20.0")
    private Double valeur;

    @NotNull
    @Positive
    private Double coefficient;

    public Double getValeur() { return valeur; }
    public void setValeur(Double valeur) { this.valeur = valeur; }

    public Double getCoefficient() { return coefficient; }
    public void setCoefficient(Double coefficient) { this.coefficient = coefficient; }
}
