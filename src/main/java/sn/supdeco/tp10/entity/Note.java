package sn.supdeco.tp10.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * Represente la note obtenue par un etudiant pour une inscription donnee
 * (un etudiant inscrit a un cours). Note sur 20.
 */
@Entity
@Table(name = "notes")
public class Note {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "inscription_id", nullable = false, unique = true)
    private Inscription inscription;

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("20.0")
    @Column(name = "valeur", nullable = false)
    private Double valeur;

    @Column(name = "date_evaluation")
    private LocalDate dateEvaluation;

    @Column(name = "type_evaluation", length = 50)
    private String typeEvaluation;

    @Column(name = "coefficient", nullable = false)
    private Double coefficient = 1.0;

    public Note() {
    }

    public Note(Inscription inscription, Double valeur, LocalDate dateEvaluation) {
        this.inscription = inscription;
        this.valeur = valeur;
        this.dateEvaluation = dateEvaluation;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Inscription getInscription() {
        return inscription;
    }

    public void setInscription(Inscription inscription) {
        this.inscription = inscription;
    }

    public Double getValeur() {
        return valeur;
    }

    public void setValeur(Double valeur) {
        this.valeur = valeur;
    }

    public LocalDate getDateEvaluation() {
        return dateEvaluation;
    }

    public void setDateEvaluation(LocalDate dateEvaluation) {
        this.dateEvaluation = dateEvaluation;
    }

    public String getTypeEvaluation() {
        return typeEvaluation;
    }

    public void setTypeEvaluation(String typeEvaluation) {
        this.typeEvaluation = typeEvaluation;
    }

    public Double getCoefficient() {
        return coefficient;
    }

    public void setCoefficient(Double coefficient) {
        this.coefficient = coefficient;
    }
}
