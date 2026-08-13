package sn.supdeco.tp10.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import sn.supdeco.tp10.service.InscriptionService;

@Controller
@RequestMapping("/inscriptions")
public class InscriptionController {

    private final InscriptionService inscriptionService;

    public InscriptionController(InscriptionService inscriptionService) {
        this.inscriptionService = inscriptionService;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("inscriptions", inscriptionService.listerToutes());
        return "inscriptions/liste";
    }

    @GetMapping("/nouvelle")
    public String formulaireAjout(Model model) {
        model.addAttribute("etudiants", inscriptionService.listerEtudiants());
        model.addAttribute("coursListe", inscriptionService.listerCours());
        return "inscriptions/formulaire";
    }

    @PostMapping("/sauvegarder")
    public String sauvegarder(@RequestParam Long etudiantId, @RequestParam Long coursId, Model model) {
        try {
            inscriptionService.inscrire(etudiantId, coursId);
            return "redirect:/inscriptions";
        } catch (IllegalArgumentException e) {
            model.addAttribute("erreur", e.getMessage());
            model.addAttribute("etudiants", inscriptionService.listerEtudiants());
            model.addAttribute("coursListe", inscriptionService.listerCours());
            return "inscriptions/formulaire";
        }
    }

    @GetMapping("/supprimer/{id}")
    public String supprimer(@PathVariable Long id) {
        inscriptionService.supprimer(id);
        return "redirect:/inscriptions";
    }
}
