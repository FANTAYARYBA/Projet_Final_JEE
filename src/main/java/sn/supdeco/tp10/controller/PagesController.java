package sn.supdeco.tp10.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import sn.supdeco.tp10.service.CoursService;
import sn.supdeco.tp10.service.EtudiantService;
import sn.supdeco.tp10.service.InscriptionService;
import sn.supdeco.tp10.service.NoteService;

@Controller
public class PagesController {

    private final EtudiantService etudiantService;
    private final CoursService coursService;
    private final InscriptionService inscriptionService;
    private final NoteService noteService;

    public PagesController(EtudiantService etudiantService, CoursService coursService,
                            InscriptionService inscriptionService, NoteService noteService) {
        this.etudiantService = etudiantService;
        this.coursService = coursService;
        this.inscriptionService = inscriptionService;
        this.noteService = noteService;
    }

    @GetMapping("/")
    public String racine() {
        return "redirect:/tableau-de-bord";
    }

    @GetMapping("/connexion")
    public String connexion() {
        return "connexion";
    }

    @GetMapping("/acces-refuse")
    public String accesRefuse() {
        return "acces-refuse";
    }

    @GetMapping("/tableau-de-bord")
    public String tableauDeBord(Model model) {
        model.addAttribute("nombreEtudiants", etudiantService.listerTous().size());
        model.addAttribute("nombreCours", coursService.listerTous().size());
        model.addAttribute("nombreInscriptions", inscriptionService.listerToutes().size());
        model.addAttribute("moyenneGenerale", noteService.calculerMoyenneGenerale());
        return "tableau-de-bord";
    }
}
