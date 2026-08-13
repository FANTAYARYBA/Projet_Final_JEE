package sn.supdeco.tp10.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import sn.supdeco.tp10.entity.Etudiant;
import sn.supdeco.tp10.entity.Filiere;
import sn.supdeco.tp10.entity.Note;
import sn.supdeco.tp10.service.BulletinPdfService;
import sn.supdeco.tp10.service.EtudiantService;
import sn.supdeco.tp10.service.NoteService;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EtudiantControllerTest {

    @Mock
    private EtudiantService etudiantService;

    @Mock
    private NoteService noteService;

    @Mock
    private BulletinPdfService bulletinPdfService;

    private EtudiantController controller() {
        return new EtudiantController(etudiantService, noteService, bulletinPdfService);
    }

    private Etudiant creerEtudiant(Long id) {
        Etudiant etudiant = new Etudiant();
        etudiant.setId(id);
        etudiant.setMatricule("FINAL00" + id);
        etudiant.setNom("Ba");
        etudiant.setPrenom("Khadija");
        Filiere filiere = new Filiere();
        filiere.setNomFiliere("Genie Logiciel");
        etudiant.setFiliere(filiere);
        return etudiant;
    }

    @Test
    void liste_exposeLeContenuEtLaPagination() {
        Etudiant etudiant = creerEtudiant(1L);
        Page<Etudiant> page = new PageImpl<>(List.of(etudiant), PageRequest.of(0, 5), 1);
        when(etudiantService.listerPage(1, 5)).thenReturn(page);

        Model model = new ExtendedModelMap();
        String vue = controller().liste(1, model);

        assertThat(vue).isEqualTo("etudiants/liste");
        assertThat(model.getAttribute("etudiants")).isEqualTo(List.of(etudiant));
        assertThat(model.getAttribute("pageCourante")).isEqualTo(1);
    }

    @Test
    void formulaireAjout_exposeUnEtudiantEtLesFilieres() {
        when(etudiantService.listerFilieres()).thenReturn(List.of(new Filiere()));

        Model model = new ExtendedModelMap();
        String vue = controller().formulaireAjout(model);

        assertThat(vue).isEqualTo("etudiants/formulaire");
        assertThat(model.getAttribute("etudiant")).isInstanceOf(Etudiant.class);
        assertThat(model.getAttribute("filieres")).isNotNull();
    }

    @Test
    void formulaireModification_trouve() {
        Etudiant etudiant = creerEtudiant(1L);
        when(etudiantService.obtenirParId(1L)).thenReturn(Optional.of(etudiant));
        when(etudiantService.listerFilieres()).thenReturn(List.of());

        String vue = controller().formulaireModification(1L, new ExtendedModelMap());

        assertThat(vue).isEqualTo("etudiants/formulaire");
    }

    @Test
    void formulaireModification_redirigeSiIntrouvable() {
        when(etudiantService.obtenirParId(404L)).thenReturn(Optional.empty());

        String vue = controller().formulaireModification(404L, new ExtendedModelMap());

        assertThat(vue).isEqualTo("redirect:/etudiants");
    }

    @Test
    void detail_exposeLetudiantEtSaMoyenne() {
        Etudiant etudiant = creerEtudiant(1L);
        when(etudiantService.obtenirParId(1L)).thenReturn(Optional.of(etudiant));
        when(noteService.calculerMoyenneEtudiant(1L)).thenReturn(Optional.of(14.5));

        Model model = new ExtendedModelMap();
        String vue = controller().detail(1L, model);

        assertThat(vue).isEqualTo("etudiants/detail");
        assertThat(model.getAttribute("moyenne")).isEqualTo(14.5);
    }

    @Test
    void detail_redirigeSiIntrouvable() {
        when(etudiantService.obtenirParId(404L)).thenReturn(Optional.empty());

        String vue = controller().detail(404L, new ExtendedModelMap());

        assertThat(vue).isEqualTo("redirect:/etudiants");
    }

    @Test
    void sauvegarder_redirigeSiValide() {
        Etudiant etudiant = creerEtudiant(null);
        BindingResult bindingResult = new BeanPropertyBindingResult(etudiant, "etudiant");

        String vue = controller().sauvegarder(etudiant, bindingResult, new ExtendedModelMap());

        assertThat(vue).isEqualTo("redirect:/etudiants");
        verify(etudiantService, times(1)).enregistrer(etudiant);
    }

    @Test
    void sauvegarder_reafficheLeFormulaireSiErreurs() {
        Etudiant etudiant = creerEtudiant(null);
        BindingResult bindingResult = new BeanPropertyBindingResult(etudiant, "etudiant");
        bindingResult.reject("email.invalide");
        when(etudiantService.listerFilieres()).thenReturn(List.of());

        String vue = controller().sauvegarder(etudiant, bindingResult, new ExtendedModelMap());

        assertThat(vue).isEqualTo("etudiants/formulaire");
        verify(etudiantService, never()).enregistrer(any());
    }

    @Test
    void supprimer_redirigeVersLaListe() {
        String vue = controller().supprimer(9L);

        assertThat(vue).isEqualTo("redirect:/etudiants");
        verify(etudiantService, times(1)).supprimer(9L);
    }

    @Test
    void bulletinPdf_retourneLePdfQuandLetudiantExiste() {
        Etudiant etudiant = creerEtudiant(1L);
        when(etudiantService.obtenirParId(1L)).thenReturn(Optional.of(etudiant));
        when(noteService.listerParEtudiant(1L)).thenReturn(List.of(new Note()));
        when(noteService.calculerMoyenneEtudiant(1L)).thenReturn(Optional.of(16.0));
        byte[] pdfSimule = "%PDF-1.4".getBytes();
        when(bulletinPdfService.genererBulletin(any(), any(), any())).thenReturn(pdfSimule);

        ResponseEntity<byte[]> reponse = controller().bulletinPdf(1L);

        assertThat(reponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(reponse.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_PDF);
        assertThat(reponse.getHeaders().getFirst("Content-Disposition")).contains("bulletin_FINAL001.pdf");
        assertThat(reponse.getBody()).isEqualTo(pdfSimule);
    }

    @Test
    void bulletinPdf_retourne404SiEtudiantIntrouvable() {
        when(etudiantService.obtenirParId(404L)).thenReturn(Optional.empty());

        ResponseEntity<byte[]> reponse = controller().bulletinPdf(404L);

        assertThat(reponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
