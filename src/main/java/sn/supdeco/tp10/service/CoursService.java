package sn.supdeco.tp10.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import sn.supdeco.tp10.entity.Cours;
import sn.supdeco.tp10.repository.CoursRepository;

import java.util.List;
import java.util.Optional;

@Service
public class CoursService {

    private final CoursRepository coursRepository;

    public CoursService(CoursRepository coursRepository) {
        this.coursRepository = coursRepository;
    }

    public List<Cours> listerTous() {
        return coursRepository.findAll();
    }

    /**
     * Retourne la page demandee (1-indexee cote appelant) de la liste des cours.
     */
    public Page<Cours> listerPage(int page, int taille) {
        int index = Math.max(page - 1, 0);
        return coursRepository.findAll(PageRequest.of(index, taille, Sort.by("id")));
    }

    public Optional<Cours> obtenirParId(Long id) {
        return coursRepository.findById(id);
    }

    public void enregistrer(Cours cours) {
        coursRepository.save(cours);
    }

    public void supprimer(Long id) {
        coursRepository.deleteById(id);
    }
}
