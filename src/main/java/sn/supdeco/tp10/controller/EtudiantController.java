package sn.supdeco.tp10.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import sn.supdeco.tp10.entity.Etudiant;
import sn.supdeco.tp10.entity.Note;
import sn.supdeco.tp10.service.BulletinPdfService;
import sn.supdeco.tp10.service.EtudiantService;
import sn.supdeco.tp10.service.NoteService;

import java.util.List;

@Controller
@RequestMapping("/etudiants")
public class EtudiantController {

    private static final int TAILLE_PAGE = 5;

    private final EtudiantService etudiantService;
    private final NoteService noteService;
    private final BulletinPdfService bulletinPdfService;

    public EtudiantController(EtudiantService etudiantService, NoteService noteService,
                               BulletinPdfService bulletinPdfService) {
        this.etudiantService = etudiantService;
        this.noteService = noteService;
        this.bulletinPdfService = bulletinPdfService;
    }

    @GetMapping
    public String liste(@RequestParam(name = "page", defaultValue = "1") int page, Model model) {
        Page<Etudiant> resultat = etudiantService.listerPage(page, TAILLE_PAGE);
        int totalPages = resultat.getTotalPages();
        int pageCourante = totalPages == 0 ? 1 : Math.min(Math.max(page, 1), totalPages);
        if (pageCourante != page) {
            resultat = etudiantService.listerPage(pageCourante, TAILLE_PAGE);
        }

        model.addAttribute("etudiants", resultat.getContent());
        model.addAttribute("pageCourante", pageCourante);
        model.addAttribute("totalPages", totalPages);
        return "etudiants/liste";
    }

    @GetMapping("/nouveau")
    public String formulaireAjout(Model model) {
        model.addAttribute("etudiant", new Etudiant());
        model.addAttribute("filieres", etudiantService.listerFilieres());
        return "etudiants/formulaire";
    }

    @GetMapping("/modifier/{id}")
    public String formulaireModification(@PathVariable Long id, Model model) {
        return etudiantService.obtenirParId(id)
                .map(etudiant -> {
                    model.addAttribute("etudiant", etudiant);
                    model.addAttribute("filieres", etudiantService.listerFilieres());
                    return "etudiants/formulaire";
                })
                .orElse("redirect:/etudiants");
    }

    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Long id, Model model) {
        return etudiantService.obtenirParId(id)
                .map(etudiant -> {
                    model.addAttribute("etudiant", etudiant);
                    model.addAttribute("moyenne", noteService.calculerMoyenneEtudiant(id).orElse(null));
                    return "etudiants/detail";
                })
                .orElse("redirect:/etudiants");
    }

    @GetMapping("/{id}/bulletin")
    public ResponseEntity<byte[]> bulletinPdf(@PathVariable Long id) {
        return etudiantService.obtenirParId(id)
                .map(etudiant -> {
                    List<Note> notes = noteService.listerParEtudiant(id);
                    Double moyenne = noteService.calculerMoyenneEtudiant(id).orElse(null);
                    byte[] pdf = bulletinPdfService.genererBulletin(etudiant, notes, moyenne);

                    return ResponseEntity.ok()
                            .contentType(MediaType.APPLICATION_PDF)
                            .header(HttpHeaders.CONTENT_DISPOSITION,
                                    "attachment; filename=\"bulletin_" + etudiant.getMatricule() + ".pdf\"")
                            .body(pdf);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/sauvegarder")
    public String sauvegarder(@Valid @ModelAttribute("etudiant") Etudiant etudiant,
                               BindingResult resultatValidation, Model model) {
        if (resultatValidation.hasErrors()) {
            model.addAttribute("filieres", etudiantService.listerFilieres());
            return "etudiants/formulaire";
        }
        etudiantService.enregistrer(etudiant);
        return "redirect:/etudiants";
    }

    @GetMapping("/supprimer/{id}")
    public String supprimer(@PathVariable Long id) {
        etudiantService.supprimer(id);
        return "redirect:/etudiants";
    }
}
