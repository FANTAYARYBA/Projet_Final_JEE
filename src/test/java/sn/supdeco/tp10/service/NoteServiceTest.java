package sn.supdeco.tp10.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import sn.supdeco.tp10.entity.Inscription;
import sn.supdeco.tp10.entity.Note;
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
class NoteServiceTest {

    @Mock
    private NoteRepository noteRepository;

    @Mock
    private InscriptionRepository inscriptionRepository;

    @InjectMocks
    private NoteService noteService;

    @Test
    void enregistrer_creeUneNouvelleNoteSiAucuneExistante() {
        Inscription inscription = new Inscription();
        inscription.setId(1L);
        when(inscriptionRepository.findById(1L)).thenReturn(Optional.of(inscription));
        when(noteRepository.findByInscriptionId(1L)).thenReturn(Optional.empty());

        noteService.enregistrer(1L, 15.5, "Contrôle continu", 2.0);

        ArgumentCaptor<Note> captureur = ArgumentCaptor.forClass(Note.class);
        verify(noteRepository, times(1)).save(captureur.capture());
        assertThat(captureur.getValue().getValeur()).isEqualTo(15.5);
        assertThat(captureur.getValue().getInscription()).isEqualTo(inscription);
        assertThat(captureur.getValue().getTypeEvaluation()).isEqualTo("Contrôle continu");
        assertThat(captureur.getValue().getCoefficient()).isEqualTo(2.0);
    }

    @Test
    void enregistrer_metAJourLaNoteExistante() {
        Inscription inscription = new Inscription();
        inscription.setId(1L);
        Note noteExistante = new Note(inscription, 10.0, null);
        when(inscriptionRepository.findById(1L)).thenReturn(Optional.of(inscription));
        when(noteRepository.findByInscriptionId(1L)).thenReturn(Optional.of(noteExistante));

        noteService.enregistrer(1L, 18.0, "Examen", 1.0);

        assertThat(noteExistante.getValeur()).isEqualTo(18.0);
        assertThat(noteExistante.getDateEvaluation()).isNotNull();
        verify(noteRepository, times(1)).save(noteExistante);
    }

    @Test
    void enregistrer_echoueSiInscriptionIntrouvable() {
        when(inscriptionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> noteService.enregistrer(99L, 12.0, "Examen", 1.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Inscription introuvable");

        verify(noteRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void enregistrer_echoueSiTypeEvaluationInvalide() {
        assertThatThrownBy(() -> noteService.enregistrer(1L, 12.0, "Devoir surveillé", 1.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Type d'évaluation invalide");

        verify(noteRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void supprimer_appelleDeleteById() {
        noteService.supprimer(4L);

        verify(noteRepository, times(1)).deleteById(4L);
    }

    @Test
    void listerInscriptions_delegueAuRepository() {
        List<Inscription> attendu = List.of(new Inscription());
        when(inscriptionRepository.findAll()).thenReturn(attendu);

        assertThat(noteService.listerInscriptions()).isEqualTo(attendu);
    }

    @Test
    void listerParEtudiant_delegueAuRepository() {
        List<Note> attendu = List.of(new Note());
        when(noteRepository.findByInscriptionEtudiantId(7L)).thenReturn(attendu);

        assertThat(noteService.listerParEtudiant(7L)).isEqualTo(attendu);
    }

    @Test
    void calculerMoyenneGenerale_retourneNullSiAucuneNote() {
        when(noteRepository.findAll()).thenReturn(List.of());

        assertThat(noteService.calculerMoyenneGenerale()).isNull();
    }

    @Test
    void calculerMoyenneGenerale_calculeLaMoyenne() {
        Note note1 = new Note(new Inscription(), 10.0, null);
        Note note2 = new Note(new Inscription(), 20.0, null);
        when(noteRepository.findAll()).thenReturn(List.of(note1, note2));

        assertThat(noteService.calculerMoyenneGenerale()).isEqualTo(15.0);
    }

    @Test
    void calculerMoyenneGenerale_ponderePasLesCoefficients() {
        Note note1 = new Note(new Inscription(), 10.0, null);
        note1.setCoefficient(1.0);
        Note note2 = new Note(new Inscription(), 20.0, null);
        note2.setCoefficient(3.0);
        when(noteRepository.findAll()).thenReturn(List.of(note1, note2));

        // (10*1 + 20*3) / (1+3) = 70/4 = 17.5
        assertThat(noteService.calculerMoyenneGenerale()).isEqualTo(17.5);
    }

    @Test
    void calculerMoyenneEtudiant_retourneVideSiAucuneNote() {
        when(noteRepository.findByInscriptionEtudiantId(1L)).thenReturn(List.of());

        assertThat(noteService.calculerMoyenneEtudiant(1L)).isEmpty();
    }

    @Test
    void calculerMoyenneEtudiant_calculeLaMoyenne() {
        Note note1 = new Note(new Inscription(), 12.0, null);
        Note note2 = new Note(new Inscription(), 16.0, null);
        when(noteRepository.findByInscriptionEtudiantId(1L)).thenReturn(List.of(note1, note2));

        assertThat(noteService.calculerMoyenneEtudiant(1L)).contains(14.0);
    }

    @Test
    void calculerMoyenneEtudiant_ponderePasLesCoefficients() {
        Note note1 = new Note(new Inscription(), 8.0, null);
        note1.setCoefficient(1.0);
        Note note2 = new Note(new Inscription(), 16.0, null);
        note2.setCoefficient(2.0);
        when(noteRepository.findByInscriptionEtudiantId(1L)).thenReturn(List.of(note1, note2));

        // (8*1 + 16*2) / (1+2) = 40/3 = 13.333...
        assertThat(noteService.calculerMoyenneEtudiant(1L)).contains(40.0 / 3.0);
    }
}
