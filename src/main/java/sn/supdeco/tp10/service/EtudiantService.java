package sn.supdeco.tp10.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import sn.supdeco.tp10.entity.Etudiant;
import sn.supdeco.tp10.entity.Filiere;
import sn.supdeco.tp10.repository.EtudiantRepository;
import sn.supdeco.tp10.repository.FiliereRepository;

import java.util.List;
import java.util.Optional;

@Service
public class EtudiantService {

    private final EtudiantRepository etudiantRepository;
    private final FiliereRepository filiereRepository;

    public EtudiantService(EtudiantRepository etudiantRepository, FiliereRepository filiereRepository) {
        this.etudiantRepository = etudiantRepository;
        this.filiereRepository = filiereRepository;
    }

    public List<Etudiant> listerTous() {
        return etudiantRepository.findAll();
    }

    /**
     * Retourne la page demandee (1-indexee cote appelant) de la liste des etudiants.
     */
    public Page<Etudiant> listerPage(int page, int taille) {
        int index = Math.max(page - 1, 0);
        return etudiantRepository.findAll(PageRequest.of(index, taille, Sort.by("id")));
    }

    public Optional<Etudiant> obtenirParId(Long id) {
        return etudiantRepository.findById(id);
    }

    public void enregistrer(Etudiant etudiant) {
        etudiantRepository.save(etudiant);
    }

    public void supprimer(Long id) {
        etudiantRepository.deleteById(id);
    }

    public List<Filiere> listerFilieres() {
        return filiereRepository.findAll();
    }
}
