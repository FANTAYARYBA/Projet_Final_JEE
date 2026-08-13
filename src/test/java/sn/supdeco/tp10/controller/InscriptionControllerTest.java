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
import sn.supdeco.tp10.service.InscriptionService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InscriptionControllerTest {

    @Mock
    private InscriptionService inscriptionService;

    private InscriptionController controller() {
        return new InscriptionController(inscriptionService);
    }

    @Test
    void liste_exposeLesInscriptions() {
        List<Inscription> inscriptions = List.of(new Inscription());
        when(inscriptionService.listerToutes()).thenReturn(inscriptions);

        Model model = new ExtendedModelMap();
        String vue = controller().liste(model);

        assertThat(vue).isEqualTo("inscriptions/liste");
        assertThat(model.getAttribute("inscriptions")).isEqualTo(inscriptions);
    }

    @Test
    void formulaireAjout_exposeEtudiantsEtCours() {
        when(inscriptionService.listerEtudiants()).thenReturn(List.of(new Etudiant()));
        when(inscriptionService.listerCours()).thenReturn(List.of(new Cours()));

        Model model = new ExtendedModelMap();
        String vue = controller().formulaireAjout(model);

        assertThat(vue).isEqualTo("inscriptions/formulaire");
        assertThat(model.getAttribute("etudiants")).isNotNull();
        assertThat(model.getAttribute("coursListe")).isNotNull();
    }

    @Test
    void sauvegarder_redirigeSiInscriptionReussie() {
        String vue = controller().sauvegarder(1L, 2L, new ExtendedModelMap());

        assertThat(vue).isEqualTo("redirect:/inscriptions");
        verify(inscriptionService, times(1)).inscrire(1L, 2L);
    }

    @Test
    void sauvegarder_reafficheLeFormulaireSiErreur() {
        doThrow(new IllegalArgumentException("Etudiant introuvable"))
                .when(inscriptionService).inscrire(99L, 2L);
        when(inscriptionService.listerEtudiants()).thenReturn(List.of());
        when(inscriptionService.listerCours()).thenReturn(List.of());

        Model model = new ExtendedModelMap();
        String vue = controller().sauvegarder(99L, 2L, model);

        assertThat(vue).isEqualTo("inscriptions/formulaire");
        assertThat(model.getAttribute("erreur")).isEqualTo("Etudiant introuvable");
    }

    @Test
    void supprimer_redirigeVersLaListe() {
        String vue = controller().supprimer(3L);

        assertThat(vue).isEqualTo("redirect:/inscriptions");
        verify(inscriptionService, times(1)).supprimer(3L);
    }
}
