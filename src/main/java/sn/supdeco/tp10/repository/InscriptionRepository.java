package sn.supdeco.tp10.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.supdeco.tp10.entity.Inscription;

import java.util.List;

public interface InscriptionRepository extends JpaRepository<Inscription, Long> {
    List<Inscription> findByEtudiantId(Long etudiantId);
    List<Inscription> findByCoursId(Long coursId);
}
