package sn.supdeco.tp10.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import sn.supdeco.tp10.entity.Utilisateur;
import sn.supdeco.tp10.repository.UtilisateurRepository;

/**
 * Cree automatiquement deux comptes de test au demarrage (si absents) :
 *  - admin / admin@supdeco.sn / admin123   (role ADMIN)
 *  - prof  / prof@supdeco.sn  / prof123    (role ENSEIGNANT)
 * Utile pour tester l'authentification (par nom d'utilisateur ou par e-mail)
 * sans avoir a inserer les comptes a la main.
 */
@Configuration
public class InitialisationDonnees {

    @Bean
    public CommandLineRunner creerUtilisateursDeTest(UtilisateurRepository utilisateurRepository,
                                                       PasswordEncoder passwordEncoder) {
        return args -> {
            Utilisateur admin = utilisateurRepository.findByNomUtilisateur("admin")
                    .orElseGet(() -> new Utilisateur("admin", "admin@supdeco.sn",
                            passwordEncoder.encode("admin123"), "ADMIN"));
            if (admin.getEmail() == null) {
                admin.setEmail("admin@supdeco.sn");
            }
            utilisateurRepository.save(admin);

            Utilisateur prof = utilisateurRepository.findByNomUtilisateur("prof")
                    .orElseGet(() -> new Utilisateur("prof", "prof@supdeco.sn",
                            passwordEncoder.encode("prof123"), "ENSEIGNANT"));
            if (prof.getEmail() == null) {
                prof.setEmail("prof@supdeco.sn");
            }
            utilisateurRepository.save(prof);
        };
    }
}
