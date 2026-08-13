package sn.supdeco.tp10.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.supdeco.tp10.entity.Note;

import java.util.List;
import java.util.Optional;

public interface NoteRepository extends JpaRepository<Note, Long> {
    Optional<Note> findByInscriptionId(Long inscriptionId);
    List<Note> findByInscriptionEtudiantId(Long etudiantId);
}
