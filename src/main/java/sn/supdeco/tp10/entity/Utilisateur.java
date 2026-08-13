package sn.supdeco.tp10.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

/**
 * Compte utilisateur pour l'authentification (Spring Security).
 * Deux roles possibles : ADMIN et ENSEIGNANT (point 10.1).
 */
@Entity
@Table(name = "utilisateurs")
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "nom_utilisateur", nullable = false, unique = true, length = 50)
    private String nomUtilisateur;

    @Column(name = "email", unique = true, length = 100)
    private String email;

    @NotBlank
    @Column(name = "mot_de_passe", nullable = false, length = 255)
    private String motDePasse; // stocke encode (BCrypt)

    @NotBlank
    @Column(name = "role", nullable = false, length = 20)
    private String role; // "ADMIN" ou "ENSEIGNANT"

    public Utilisateur() {
    }

    public Utilisateur(String nomUtilisateur, String motDePasse, String role) {
        this.nomUtilisateur = nomUtilisateur;
        this.motDePasse = motDePasse;
        this.role = role;
    }

    public Utilisateur(String nomUtilisateur, String email, String motDePasse, String role) {
        this.nomUtilisateur = nomUtilisateur;
        this.email = email;
        this.motDePasse = motDePasse;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNomUtilisateur() {
        return nomUtilisateur;
    }

    public void setNomUtilisateur(String nomUtilisateur) {
        this.nomUtilisateur = nomUtilisateur;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
