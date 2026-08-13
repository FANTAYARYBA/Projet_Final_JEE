package sn.supdeco.tp10.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import sn.supdeco.tp10.entity.Cours;
import sn.supdeco.tp10.service.CoursService;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CoursControllerTest {

    @Mock
    private CoursService coursService;

    private CoursController controller() {
        return new CoursController(coursService);
    }

    @Test
    void liste_exposeLeContenuEtLaPagination() {
        Cours cours = new Cours();
        cours.setId(1L);
        Page<Cours> page = new PageImpl<>(List.of(cours), PageRequest.of(0, 5), 1);
        when(coursService.listerPage(1, 5)).thenReturn(page);

        Model model = new ExtendedModelMap();
        String vue = controller().liste(1, model);

        assertThat(vue).isEqualTo("cours/liste");
        assertThat(model.getAttribute("coursListe")).isEqualTo(List.of(cours));
        assertThat(model.getAttribute("pageCourante")).isEqualTo(1);
        assertThat(model.getAttribute("totalPages")).isEqualTo(1);
    }

    @Test
    void liste_reinterrogeQuandLaPageDemandeeDepasseLeTotal() {
        Page<Cours> pageHorsLimite = new PageImpl<>(List.of(), PageRequest.of(98, 5), 15);
        Page<Cours> pageReelle = new PageImpl<>(List.of(new Cours()), PageRequest.of(2, 5), 15);
        when(coursService.listerPage(99, 5)).thenReturn(pageHorsLimite);
        when(coursService.listerPage(3, 5)).thenReturn(pageReelle);

        Model model = new ExtendedModelMap();
        controller().liste(99, model);

        assertThat(model.getAttribute("pageCourante")).isEqualTo(3);
        verify(coursService).listerPage(3, 5);
    }

    @Test
    void formulaireAjout_exposeUnCoursVide() {
        Model model = new ExtendedModelMap();
        String vue = controller().formulaireAjout(model);

        assertThat(vue).isEqualTo("cours/formulaire");
        assertThat(model.getAttribute("cours")).isInstanceOf(Cours.class);
    }

    @Test
    void formulaireModification_trouve() {
        Cours cours = new Cours();
        cours.setId(2L);
        when(coursService.obtenirParId(2L)).thenReturn(Optional.of(cours));

        Model model = new ExtendedModelMap();
        String vue = controller().formulaireModification(2L, model);

        assertThat(vue).isEqualTo("cours/formulaire");
        assertThat(model.getAttribute("cours")).isEqualTo(cours);
    }

    @Test
    void formulaireModification_redirigeSiIntrouvable() {
        when(coursService.obtenirParId(404L)).thenReturn(Optional.empty());

        String vue = controller().formulaireModification(404L, new ExtendedModelMap());

        assertThat(vue).isEqualTo("redirect:/cours");
    }

    @Test
    void sauvegarder_redirigeSiValide() {
        Cours cours = new Cours();
        BindingResult bindingResult = new BeanPropertyBindingResult(cours, "cours");

        String vue = controller().sauvegarder(cours, bindingResult);

        assertThat(vue).isEqualTo("redirect:/cours");
        verify(coursService, times(1)).enregistrer(cours);
    }

    @Test
    void sauvegarder_reafficheLeFormulaireSiErreurs() {
        Cours cours = new Cours();
        BindingResult bindingResult = new BeanPropertyBindingResult(cours, "cours");
        bindingResult.reject("code.vide");

        String vue = controller().sauvegarder(cours, bindingResult);

        assertThat(vue).isEqualTo("cours/formulaire");
        verify(coursService, never()).enregistrer(any());
    }

    @Test
    void supprimer_redirigeVersLaListe() {
        String vue = controller().supprimer(9L);

        assertThat(vue).isEqualTo("redirect:/cours");
        verify(coursService, times(1)).supprimer(9L);
    }
}
