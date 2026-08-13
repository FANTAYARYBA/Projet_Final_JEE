package sn.supdeco.tp10.security;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import sn.supdeco.tp10.entity.Utilisateur;
import sn.supdeco.tp10.repository.UtilisateurRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UtilisateurDetailsServiceTest {

    @Mock
    private UtilisateurRepository utilisateurRepository;

    @InjectMocks
    private UtilisateurDetailsService utilisateurDetailsService;

    @Test
    void loadUserByUsername_retourneUnUtilisateurAdmin() {
        Utilisateur utilisateur = new Utilisateur("admin", "admin@supdeco.sn", "$2a$hash", "ADMIN");
        when(utilisateurRepository.findByEmail("admin@supdeco.sn")).thenReturn(Optional.of(utilisateur));

        UserDetails userDetails = utilisateurDetailsService.loadUserByUsername("admin@supdeco.sn");

        assertThat(userDetails.getUsername()).isEqualTo("admin");
        assertThat(userDetails.getPassword()).isEqualTo("$2a$hash");
        assertThat(userDetails.getAuthorities())
                .extracting(Object::toString)
                .containsExactly("ROLE_ADMIN");
    }

    @Test
    void loadUserByUsername_retourneUnUtilisateurEnseignant() {
        Utilisateur utilisateur = new Utilisateur("prof", "prof@supdeco.sn", "$2a$hash2", "ENSEIGNANT");
        when(utilisateurRepository.findByEmail("prof@supdeco.sn")).thenReturn(Optional.of(utilisateur));

        UserDetails userDetails = utilisateurDetailsService.loadUserByUsername("prof@supdeco.sn");

        assertThat(userDetails.getAuthorities())
                .extracting(Object::toString)
                .containsExactly("ROLE_ENSEIGNANT");
    }

    @Test
    void loadUserByUsername_echoueSiEmailIntrouvable() {
        when(utilisateurRepository.findByEmail("inconnu@supdeco.sn")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> utilisateurDetailsService.loadUserByUsername("inconnu@supdeco.sn"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessageContaining("inconnu@supdeco.sn");
    }
}
