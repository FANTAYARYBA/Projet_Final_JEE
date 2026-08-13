package sn.supdeco.tp10.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import sn.supdeco.tp10.entity.Cours;
import sn.supdeco.tp10.repository.CoursRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CoursServiceTest {

    @Mock
    private CoursRepository coursRepository;

    @InjectMocks
    private CoursService coursService;

    private Cours creerCours(Long id, String code) {
        Cours cours = new Cours();
        cours.setId(id);
        cours.setCode(code);
        cours.setIntitule("Intitule " + code);
        cours.setCredits(3);
        cours.setEnseignant("Mr Test");
        return cours;
    }

    @Test
    void listerTous_delegueAuRepository() {
        List<Cours> attendu = List.of(creerCours(1L, "JEE301"), creerCours(2L, "BDD201"));
        when(coursRepository.findAll()).thenReturn(attendu);

        List<Cours> resultat = coursService.listerTous();

        assertThat(resultat).isEqualTo(attendu);
    }

    @Test
    void obtenirParId_trouve() {
        Cours cours = creerCours(1L, "JEE301");
        when(coursRepository.findById(1L)).thenReturn(Optional.of(cours));

        Optional<Cours> resultat = coursService.obtenirParId(1L);

        assertThat(resultat).contains(cours);
    }

    @Test
    void obtenirParId_absent() {
        when(coursRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Cours> resultat = coursService.obtenirParId(99L);

        assertThat(resultat).isEmpty();
    }

    @Test
    void enregistrer_sauvegardeViaRepository() {
        Cours cours = creerCours(null, "NEW101");

        coursService.enregistrer(cours);

        verify(coursRepository, times(1)).save(cours);
    }

    @Test
    void supprimer_appelleDeleteById() {
        coursService.supprimer(5L);

        verify(coursRepository, times(1)).deleteById(5L);
        verify(coursRepository, never()).deleteById(6L);
    }

    @Test
    void listerPage_convertitPage1EnIndex0() {
        List<Cours> contenu = List.of(creerCours(1L, "JEE301"));
        Page<Cours> page = new PageImpl<>(contenu, PageRequest.of(0, 5), 1);
        when(coursRepository.findAll(any(PageRequest.class))).thenReturn(page);

        Page<Cours> resultat = coursService.listerPage(1, 5);

        assertThat(resultat.getContent()).isEqualTo(contenu);
        assertThat(resultat.getTotalPages()).isEqualTo(1);
    }

    @Test
    void listerPage_pageNegativeEstClampeeAZero() {
        Page<Cours> page = new PageImpl<>(List.of(), PageRequest.of(0, 5), 0);
        when(coursRepository.findAll(any(PageRequest.class))).thenReturn(page);

        coursService.listerPage(-3, 5);

        verify(coursRepository).findAll(PageRequest.of(0, 5, org.springframework.data.domain.Sort.by("id")));
    }
}
