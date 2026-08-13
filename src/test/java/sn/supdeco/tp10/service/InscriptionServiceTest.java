package sn.supdeco.tp10.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import sn.supdeco.tp10.entity.Cours;
import sn.supdeco.tp10.entity.Etudiant;
import sn.supdeco.tp10.entity.Inscription;
import sn.supdeco.tp10.entity.Note;
import sn.supdeco.tp10.repository.CoursRepository;
import sn.supdeco.tp10.repository.EtudiantRepository;
import sn.supdeco.tp10.repository.InscriptionRepository;
import sn.supdeco.tp10.repository.NoteRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InscriptionServiceTest {

    @Mock
    private InscriptionRepository inscriptionRepository;

    @Mock
    private EtudiantRepository etudiantRepository;

    @Mock
    private CoursRepository coursRepository;

    @Mock
    private NoteRepository noteRepository;

    @InjectMocks
    private InscriptionService inscriptionService;

    @Test
    void inscrire_creeUneInscriptionQuandEtudiantEtCoursExistent() {
        Etudiant etudiant = new Etudiant();
        etudiant.setId(1L);
        Cours cours = new Cours();
        cours.setId(2L);

        when(etudiantRepository.findById(1L)).thenReturn(Optional.of(etudiant));
        when(coursRepository.findById(2L)).thenReturn(Optional.of(cours));

        inscriptionService.inscrire(1L, 2L);

        ArgumentCaptor<Inscription> captureur = ArgumentCaptor.forClass(Inscription.class);
        verify(inscriptionRepository, times(1)).save(captureur.capture());
        Inscription inscription = captureur.getValue();
        assertThat(inscription.getEtudiant()).isEqualTo(etudiant);
        assertThat(inscription.getCours()).isEqualTo(cours);
        assertThat(inscription.getDateInscription()).isNotNull();
    }

    @Test
    void inscrire_echoueSiEtudiantIntrouvable() {
        when(etudiantRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> inscriptionService.inscrire(99L, 2L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Etudiant introuvable");

        verify(inscriptionRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void inscrire_echoueSiCoursIntrouvable() {
        Etudiant etudiant = new Etudiant();
        etudiant.setId(1L);
        when(etudiantRepository.findById(1L)).thenReturn(Optional.of(etudiant));
        when(coursRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> inscriptionService.inscrire(1L, 404L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Cours introuvable");

        verify(inscriptionRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void listerToutes_delegueAuRepository() {
        List<Inscription> attendu = List.of(new Inscription());
        when(inscriptionRepository.findAll()).thenReturn(attendu);

        assertThat(inscriptionService.listerToutes()).isEqualTo(attendu);
    }

    @Test
    void obtenirParId_delegueAuRepository() {
        Inscription inscription = new Inscription();
        when(inscriptionRepository.findById(7L)).thenReturn(Optional.of(inscription));

        assertThat(inscriptionService.obtenirParId(7L)).contains(inscription);
    }

    @Test
    void supprimer_appelleDeleteById() {
        when(noteRepository.findByInscriptionId(5L)).thenReturn(Optional.empty());

        inscriptionService.supprimer(5L);

        verify(inscriptionRepository, times(1)).deleteById(5L);
        verify(noteRepository, never()).delete(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void supprimer_supprimeDabordLaNoteAssocieeSiElleExiste() {
        Note note = new Note();
        when(noteRepository.findByInscriptionId(5L)).thenReturn(Optional.of(note));

        inscriptionService.supprimer(5L);

        verify(noteRepository, times(1)).delete(note);
        verify(inscriptionRepository, times(1)).deleteById(5L);
    }

    @Test
    void listerEtudiants_delegueAuRepository() {
        List<Etudiant> attendu = List.of(new Etudiant());
        when(etudiantRepository.findAll()).thenReturn(attendu);

        assertThat(inscriptionService.listerEtudiants()).isEqualTo(attendu);
    }

    @Test
    void listerCours_delegueAuRepository() {
        List<Cours> attendu = List.of(new Cours());
        when(coursRepository.findAll()).thenReturn(attendu);

        assertThat(inscriptionService.listerCours()).isEqualTo(attendu);
    }
}
