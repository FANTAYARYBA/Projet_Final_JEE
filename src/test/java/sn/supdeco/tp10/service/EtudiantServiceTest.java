package sn.supdeco.tp10.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import sn.supdeco.tp10.entity.Etudiant;
import sn.supdeco.tp10.entity.Filiere;
import sn.supdeco.tp10.repository.EtudiantRepository;
import sn.supdeco.tp10.repository.FiliereRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EtudiantServiceTest {

    @Mock
    private EtudiantRepository etudiantRepository;

    @Mock
    private FiliereRepository filiereRepository;

    @InjectMocks
    private EtudiantService etudiantService;

    private Etudiant creerEtudiant(Long id, String matricule) {
        Etudiant etudiant = new Etudiant();
        etudiant.setId(id);
        etudiant.setMatricule(matricule);
        etudiant.setNom("Diop");
        etudiant.setPrenom("Awa");
        etudiant.setEmail("awa.diop@supdeco.sn");
        Filiere filiere = new Filiere();
        filiere.setId(1L);
        filiere.setNomFiliere("Genie Logiciel");
        etudiant.setFiliere(filiere);
        return etudiant;
    }

    @Test
    void listerTous_delegueAuRepository() {
        List<Etudiant> attendu = List.of(creerEtudiant(1L, "FINAL001"));
        when(etudiantRepository.findAll()).thenReturn(attendu);

        assertThat(etudiantService.listerTous()).isEqualTo(attendu);
    }

    @Test
    void obtenirParId_trouve() {
        Etudiant etudiant = creerEtudiant(1L, "FINAL001");
        when(etudiantRepository.findById(1L)).thenReturn(Optional.of(etudiant));

        assertThat(etudiantService.obtenirParId(1L)).contains(etudiant);
    }

    @Test
    void obtenirParId_absent() {
        when(etudiantRepository.findById(404L)).thenReturn(Optional.empty());

        assertThat(etudiantService.obtenirParId(404L)).isEmpty();
    }

    @Test
    void enregistrer_sauvegardeViaRepository() {
        Etudiant etudiant = creerEtudiant(null, "NEW001");

        etudiantService.enregistrer(etudiant);

        verify(etudiantRepository, times(1)).save(etudiant);
    }

    @Test
    void supprimer_appelleDeleteById() {
        etudiantService.supprimer(3L);

        verify(etudiantRepository, times(1)).deleteById(3L);
    }

    @Test
    void listerFilieres_delegueAuRepository() {
        Filiere filiere = new Filiere();
        filiere.setId(1L);
        filiere.setNomFiliere("Reseaux et Telecoms");
        when(filiereRepository.findAll()).thenReturn(List.of(filiere));

        assertThat(etudiantService.listerFilieres()).containsExactly(filiere);
    }

    @Test
    void listerPage_convertitPage1EnIndex0() {
        List<Etudiant> contenu = List.of(creerEtudiant(1L, "FINAL001"));
        Page<Etudiant> page = new PageImpl<>(contenu, PageRequest.of(0, 5), 1);
        when(etudiantRepository.findAll(any(PageRequest.class))).thenReturn(page);

        Page<Etudiant> resultat = etudiantService.listerPage(1, 5);

        assertThat(resultat.getContent()).isEqualTo(contenu);
    }

    @Test
    void listerPage_page0EstClampeeAZero() {
        Page<Etudiant> page = new PageImpl<>(List.of(), PageRequest.of(0, 5), 0);
        when(etudiantRepository.findAll(any(PageRequest.class))).thenReturn(page);

        etudiantService.listerPage(0, 5);

        verify(etudiantRepository).findAll(PageRequest.of(0, 5, org.springframework.data.domain.Sort.by("id")));
    }
}
