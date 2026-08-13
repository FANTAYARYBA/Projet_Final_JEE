package sn.supdeco.tp10.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import sn.supdeco.tp10.entity.Inscription;
import sn.supdeco.tp10.entity.Note;
import sn.supdeco.tp10.service.NoteService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NoteControllerTest {

    @Mock
    private NoteService noteService;

    private NoteController controller() {
        return new NoteController(noteService);
    }

    @Test
    void liste_exposeLesNotesEtLaMoyenneGenerale() {
        List<Note> notes = List.of(new Note());
        when(noteService.listerToutes()).thenReturn(notes);
        when(noteService.calculerMoyenneGenerale()).thenReturn(13.2);

        Model model = new ExtendedModelMap();
        String vue = controller().liste(model);

        assertThat(vue).isEqualTo("notes/liste");
        assertThat(model.getAttribute("notes")).isEqualTo(notes);
        assertThat(model.getAttribute("moyenneGenerale")).isEqualTo(13.2);
    }

    @Test
    void formulaireAjout_exposeLesInscriptions() {
        when(noteService.listerInscriptions()).thenReturn(List.of(new Inscription()));

        Model model = new ExtendedModelMap();
        String vue = controller().formulaireAjout(model);

        assertThat(vue).isEqualTo("notes/formulaire");
        assertThat(model.getAttribute("inscriptions")).isNotNull();
    }

    @Test
    void sauvegarder_redirigeSiEnregistrementReussi() {
        String vue = controller().sauvegarder(1L, 15.0, "Examen", 1.0, new ExtendedModelMap());

        assertThat(vue).isEqualTo("redirect:/notes");
        verify(noteService, times(1)).enregistrer(1L, 15.0, "Examen", 1.0);
    }

    @Test
    void sauvegarder_reafficheLeFormulaireSiErreur() {
        doThrow(new IllegalArgumentException("Inscription introuvable"))
                .when(noteService).enregistrer(
                        99L, 15.0, "Examen", 1.0);
        when(noteService.listerInscriptions()).thenReturn(List.of());

        Model model = new ExtendedModelMap();
        String vue = controller().sauvegarder(99L, 15.0, "Examen", 1.0, model);

        assertThat(vue).isEqualTo("notes/formulaire");
        assertThat(model.getAttribute("erreur")).isEqualTo("Inscription introuvable");
    }

    @Test
    void supprimer_redirigeVersLaListe() {
        String vue = controller().supprimer(6L);

        assertThat(vue).isEqualTo("redirect:/notes");
        verify(noteService, times(1)).supprimer(6L);
    }
}