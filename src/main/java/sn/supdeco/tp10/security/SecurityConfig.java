package sn.supdeco.tp10.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuration Spring Security (point 10.1 du cours).
 * Deux roles : ADMIN (acces complet, y compris suppression) et ENSEIGNANT
 * (gestion des cours/inscriptions/notes, mais pas de suppression d'etudiants).
 *
 * Note : l'AuthenticationManager est auto-configure par Spring Boot a partir
 * du bean UtilisateurDetailsService (UserDetailsService) et du PasswordEncoder
 * ci-dessous - pas besoin de le declarer manuellement.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/connexion", "/acces-refuse", "/css/**", "/js/**", "/webjars/**", "/images/**").permitAll()
                // Suppression d'un etudiant reservee aux administrateurs
                .requestMatchers("/etudiants/supprimer/**").hasRole("ADMIN")
                // Telechargement du bulletin PDF reserve aux administrateurs
                .requestMatchers("/etudiants/*/bulletin").hasRole("ADMIN")
                .requestMatchers("/etudiants/**", "/cours/**", "/inscriptions/**", "/notes/**",
                        "/tableau-de-bord").hasAnyRole("ADMIN", "ENSEIGNANT")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/connexion")
                .usernameParameter("email")
                .defaultSuccessUrl("/tableau-de-bord?connexion", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/deconnexion")
                .logoutSuccessUrl("/connexion?deconnecte")
                .permitAll()
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
            )
            .exceptionHandling(exceptions -> exceptions
                .accessDeniedPage("/acces-refuse")
            );

        return http.build();
    }
}
