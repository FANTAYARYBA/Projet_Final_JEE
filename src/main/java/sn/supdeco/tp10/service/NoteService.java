package sn.supdeco.tp10.service;

import org.springframework.stereotype.Service;
import sn.supdeco.tp10.entity.Inscription;
import sn.supdeco.tp10.entity.Note;
import sn.supdeco.tp10.repository.InscriptionRepository;
import sn.supdeco.tp10.repository.NoteRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class NoteService {

    private static final Set<String> TYPES_EVALUATION_AUTORISES = Set.of("Contrôle continu", "Examen");

    private final NoteRepository noteRepository;
    private final InscriptionRepository inscriptionRepository;

    public NoteService(NoteRepository noteRepository, InscriptionRepository inscriptionRepository) {
        this.noteRepository = noteRepository;
        this.inscriptionRepository = inscriptionRepository;
    }

    public List<Note> listerToutes() {
        return noteRepository.findAll();
    }

    /** Enregistre ou met a jour la note associee a une inscription (une seule note par inscription). */
    public void enregistrer(Long inscriptionId, Double valeur, String typeEvaluation, Double coefficient) {
        if (typeEvaluation != null && !TYPES_EVALUATION_AUTORISES.contains(typeEvaluation)) {
            throw new IllegalArgumentException("Type d'évaluation invalide : " + typeEvaluation);
        }
        Inscription inscription = inscriptionRepository.findById(inscriptionId)
                .orElseThrow(() -> new IllegalArgumentException("Inscription introuvable (id=" + inscriptionId + ")"));

        Note note = noteRepository.findByInscriptionId(inscriptionId)
                .orElseGet(() -> new Note(inscription, valeur, LocalDate.now()));
        note.setValeur(valeur);
        note.setDateEvaluation(LocalDate.now());
        note.setTypeEvaluation(typeEvaluation);
        note.setCoefficient(coefficient != null ? coefficient : 1.0);
        noteRepository.save(note);
    }

    public void supprimer(Long id) {
        noteRepository.deleteById(id);
    }

    public List<Inscription> listerInscriptions() {
        return inscriptionRepository.findAll();
    }

    /** Notes d'un etudiant precis (pour le bulletin PDF). */
    public List<Note> listerParEtudiant(Long etudiantId) {
        return noteRepository.findByInscriptionEtudiantId(etudiantId);
    }

    /** Moyenne generale ponderee de toutes les notes saisies (chaque note comptant pour son coefficient). */
    public Double calculerMoyenneGenerale() {
        List<Note> notes = noteRepository.findAll();
        if (notes.isEmpty()) {
            return null;
        }
        return calculerMoyennePonderee(notes);
    }

    /** Moyenne ponderee d'un etudiant precis, sur tous ses cours notes. */
    public Optional<Double> calculerMoyenneEtudiant(Long etudiantId) {
        List<Note> notes = noteRepository.findByInscriptionEtudiantId(etudiantId);
        if (notes.isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(calculerMoyennePonderee(notes));
    }

    /** Moyenne ponderee : somme(valeur * coefficient) / somme(coefficient). */
    private Double calculerMoyennePonderee(List<Note> notes) {
        double sommePonderee = 0.0;
        double sommeCoefficients = 0.0;
        for (Note note : notes) {
            double coefficient = note.getCoefficient() != null ? note.getCoefficient() : 1.0;
            sommePonderee += note.getValeur() * coefficient;
            sommeCoefficients += coefficient;
        }
        if (sommeCoefficients == 0.0) {
            return null;
        }
        return sommePonderee / sommeCoefficients;
    }
}
