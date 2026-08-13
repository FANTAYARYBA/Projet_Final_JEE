package sn.supdeco.tp10.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.supdeco.tp10.entity.Etudiant;

import java.util.List;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {
    List<Etudiant> findByNomContainingIgnoreCase(String nom);
}
