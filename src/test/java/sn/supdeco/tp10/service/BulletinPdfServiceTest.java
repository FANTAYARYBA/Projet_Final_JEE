package sn.supdeco.tp10.service;

import org.junit.jupiter.api.Test;
import sn.supdeco.tp10.entity.Cours;
import sn.supdeco.tp10.entity.Etudiant;
import sn.supdeco.tp10.entity.Filiere;
import sn.supdeco.tp10.entity.Inscription;
import sn.supdeco.tp10.entity.Note;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BulletinPdfServiceTest {

    private final BulletinPdfService bulletinPdfService = new BulletinPdfService();

    private Etudiant creerEtudiant() {
        Filiere filiere = new Filiere();
        filiere.setId(1L);
        filiere.setNomFiliere("Genie Logiciel");

        Etudiant etudiant = new Etudiant();
        etudiant.setId(1L);
        etudiant.setMatricule("FINAL001");
        etudiant.setNom("Ba");
        etudiant.setPrenom("Khadija");
        etudiant.setEmail("khadija.ba@supdeco.sn");
        etudiant.setFiliere(filiere);
        return etudiant;
    }

    private Note creerNote(String codeCours, double valeur) {
        Cours cours = new Cours();
        cours.setId(1L);
        cours.setCode(codeCours);
        cours.setIntitule("Technologie JEE");
        cours.setCredits(4);
        cours.setEnseignant("Mr Gueye");

        Inscription inscription = new Inscription(creerEtudiant(), cours, LocalDate.now());
        return new Note(inscription, valeur, LocalDate.now());
    }

    @Test
    void genererBulletin_produitUnPdfValideAvecDesNotes() {
        byte[] pdf = bulletinPdfService.genererBulletin(
                creerEtudiant(), List.of(creerNote("JEE301", 15.5)), 15.5);

        assertThat(pdf).isNotEmpty();
        assertThat(new String(pdf, 0, 5, java.nio.charset.StandardCharsets.US_ASCII)).isEqualTo("%PDF-");
    }

    @Test
    void genererBulletin_produitUnPdfValideSansNotes() {
        byte[] pdf = bulletinPdfService.genererBulletin(creerEtudiant(), List.of(), null);

        assertThat(pdf).isNotEmpty();
        assertThat(new String(pdf, 0, 5, java.nio.charset.StandardCharsets.US_ASCII)).isEqualTo("%PDF-");
    }
}
