package sn.supdeco.tp10.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import sn.supdeco.tp10.entity.Cours;
import sn.supdeco.tp10.entity.Etudiant;
import sn.supdeco.tp10.entity.Inscription;
import sn.supdeco.tp10.service.CoursService;
import sn.supdeco.tp10.service.EtudiantService;
import sn.supdeco.tp10.service.InscriptionService;
import sn.supdeco.tp10.service.NoteService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PagesControllerTest {

    @Mock
    private EtudiantService etudiantService;

    @Mock
    private CoursService coursService;

    @Mock
    private InscriptionService inscriptionService;

    @Mock
    private NoteService noteService;

    private PagesController controller() {
        return new PagesController(etudiantService, coursService, inscriptionService, noteService);
    }

    @Test
    void racine_redirigeVersLeTableauDeBord() {
        assertThat(controller().racine()).isEqualTo("redirect:/tableau-de-bord");
    }

    @Test
    void connexion_retourneLaVueConnexion() {
        assertThat(controller().connexion()).isEqualTo("connexion");
    }

    @Test
    void tableauDeBord_exposeLesStatistiques() {
        when(etudiantService.listerTous()).thenReturn(List.of(new Etudiant(), new Etudiant()));
        when(coursService.listerTous()).thenReturn(List.of(new Cours()));
        when(inscriptionService.listerToutes()).thenReturn(List.of(new Inscription(), new Inscription(), new Inscription()));
        when(noteService.calculerMoyenneGenerale()).thenReturn(12.75);

        Model model = new ExtendedModelMap();
        String vue = controller().tableauDeBord(model);

        assertThat(vue).isEqualTo("tableau-de-bord");
        assertThat(model.getAttribute("nombreEtudiants")).isEqualTo(2);
        assertThat(model.getAttribute("nombreCours")).isEqualTo(1);
        assertThat(model.getAttribute("nombreInscriptions")).isEqualTo(3);
        assertThat(model.getAttribute("moyenneGenerale")).isEqualTo(12.75);
    }
}
