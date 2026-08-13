package sn.supdeco.tp10.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import sn.supdeco.tp10.entity.Cours;
import sn.supdeco.tp10.service.CoursService;

@Controller
@RequestMapping("/cours")
public class CoursController {

    private static final int TAILLE_PAGE = 5;

    private final CoursService coursService;

    public CoursController(CoursService coursService) {
        this.coursService = coursService;
    }

    @GetMapping
    public String liste(@RequestParam(name = "page", defaultValue = "1") int page, Model model) {
        Page<Cours> resultat = coursService.listerPage(page, TAILLE_PAGE);
        int totalPages = resultat.getTotalPages();
        int pageCourante = totalPages == 0 ? 1 : Math.min(Math.max(page, 1), totalPages);
        if (pageCourante != page) {
            resultat = coursService.listerPage(pageCourante, TAILLE_PAGE);
        }

        model.addAttribute("coursListe", resultat.getContent());
        model.addAttribute("pageCourante", pageCourante);
        model.addAttribute("totalPages", totalPages);
        return "cours/liste";
    }

    @GetMapping("/nouveau")
    public String formulaireAjout(Model model) {
        model.addAttribute("cours", new Cours());
        return "cours/formulaire";
    }

    @GetMapping("/modifier/{id}")
    public String formulaireModification(@PathVariable Long id, Model model) {
        return coursService.obtenirParId(id)
                .map(cours -> {
                    model.addAttribute("cours", cours);
                    return "cours/formulaire";
                })
                .orElse("redirect:/cours");
    }

    @PostMapping("/sauvegarder")
    public String sauvegarder(@Valid @ModelAttribute("cours") Cours cours, BindingResult resultatValidation) {
        if (resultatValidation.hasErrors()) {
            return "cours/formulaire";
        }
        coursService.enregistrer(cours);
        return "redirect:/cours";
    }

    @GetMapping("/supprimer/{id}")
    public String supprimer(@PathVariable Long id) {
        coursService.supprimer(id);
        return "redirect:/cours";
    }
}
