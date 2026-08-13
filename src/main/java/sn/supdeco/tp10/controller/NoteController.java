package sn.supdeco.tp10.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import sn.supdeco.tp10.service.NoteService;

@Controller
@RequestMapping("/notes")
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("notes", noteService.listerToutes());
        model.addAttribute("moyenneGenerale", noteService.calculerMoyenneGenerale());
        return "notes/liste";
    }

    @GetMapping("/nouvelle")
    public String formulaireAjout(Model model) {
        model.addAttribute("inscriptions", noteService.listerInscriptions());
        return "notes/formulaire";
    }

    @PostMapping("/sauvegarder")
    public String sauvegarder(@RequestParam Long inscriptionId, @RequestParam Double valeur,
                               @RequestParam(required = false) String typeEvaluation,
                               @RequestParam(required = false) Double coefficient, Model model) {
        try {
            noteService.enregistrer(inscriptionId, valeur, typeEvaluation, coefficient);
            return "redirect:/notes";
        } catch (IllegalArgumentException e) {
            model.addAttribute("erreur", e.getMessage());
            model.addAttribute("inscriptions", noteService.listerInscriptions());
            return "notes/formulaire";
        }
    }

    @GetMapping("/supprimer/{id}")
    public String supprimer(@PathVariable Long id) {
        noteService.supprimer(id);
        return "redirect:/notes";
    }
}
