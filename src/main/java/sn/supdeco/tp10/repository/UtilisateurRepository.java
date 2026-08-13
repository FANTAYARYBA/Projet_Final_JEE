package sn.supdeco.tp10.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.supdeco.tp10.entity.Utilisateur;

import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByNomUtilisateur(String nomUtilisateur);

    Optional<Utilisateur> findByEmail(String email);
}
