package sn.supdeco.tp10.service;

import org.springframework.stereotype.Service;
import sn.supdeco.tp10.entity.Cours;
import sn.supdeco.tp10.entity.Etudiant;
import sn.supdeco.tp10.entity.Inscription;
import sn.supdeco.tp10.repository.CoursRepository;
import sn.supdeco.tp10.repository.EtudiantRepository;
import sn.supdeco.tp10.repository.InscriptionRepository;
import sn.supdeco.tp10.repository.NoteRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class InscriptionService {

    private final InscriptionRepository inscriptionRepository;
    private final EtudiantRepository etudiantRepository;
    private final CoursRepository coursRepository;
    private final NoteRepository noteRepository;

    public InscriptionService(InscriptionRepository inscriptionRepository,
                               EtudiantRepository etudiantRepository,
                               CoursRepository coursRepository,
                               NoteRepository noteRepository) {
        this.inscriptionRepository = inscriptionRepository;
        this.etudiantRepository = etudiantRepository;
        this.coursRepository = coursRepository;
        this.noteRepository = noteRepository;
    }

    public List<Inscription> listerToutes() {
        return inscriptionRepository.findAll();
    }

    public Optional<Inscription> obtenirParId(Long id) {
        return inscriptionRepository.findById(id);
    }

    public void inscrire(Long etudiantId, Long coursId) {
        Etudiant etudiant = etudiantRepository.findById(etudiantId)
                .orElseThrow(() -> new IllegalArgumentException("Etudiant introuvable (id=" + etudiantId + ")"));
        Cours cours = coursRepository.findById(coursId)
                .orElseThrow(() -> new IllegalArgumentException("Cours introuvable (id=" + coursId + ")"));

        Inscription inscription = new Inscription(etudiant, cours, LocalDate.now());
        inscriptionRepository.save(inscription);
    }

    public void supprimer(Long id) {
        noteRepository.findByInscriptionId(id).ifPresent(noteRepository::delete);
        inscriptionRepository.deleteById(id);
    }

    public List<Etudiant> listerEtudiants() {
        return etudiantRepository.findAll();
    }

    public List<Cours> listerCours() {
        return coursRepository.findAll();
    }
}
