package sn.supdeco.tp10.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;
import sn.supdeco.tp10.entity.Etudiant;
import sn.supdeco.tp10.entity.Note;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Genere le bulletin de notes d'un etudiant au format PDF (bonus).
 */
@Service
public class BulletinPdfService {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public byte[] genererBulletin(Etudiant etudiant, List<Note> notes, Double moyenne) {
        Document document = new Document(PageSize.A4, 40, 40, 50, 50);
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, sortie);
            document.open();

            Font policeTitre = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Font policeTexteCourant = FontFactory.getFont(FontFactory.HELVETICA, 11);
            Font policeEntete = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
            Font policeCellule = FontFactory.getFont(FontFactory.HELVETICA, 10);
            Font policeMoyenne = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);

            Paragraph titre = new Paragraph("Bulletin de notes - Supdeco Academie", policeTitre);
            titre.setAlignment(Element.ALIGN_CENTER);
            titre.setSpacingAfter(20);
            document.add(titre);

            document.add(new Paragraph("Etudiant : " + etudiant.getPrenom() + " " + etudiant.getNom(), policeTexteCourant));
            document.add(new Paragraph("Matricule : " + etudiant.getMatricule(), policeTexteCourant));
            document.add(new Paragraph("Filiere : " + etudiant.getFiliere().getNomFiliere(), policeTexteCourant));
            document.add(new Paragraph("Email : " + etudiant.getEmail(), policeTexteCourant));
            document.add(new Paragraph(" "));

            PdfPTable tableau = new PdfPTable(3);
            tableau.setWidthPercentage(100);
            tableau.setWidths(new float[]{3, 1, 2});

            tableau.addCell(celluleEntete("Cours", policeEntete));
            tableau.addCell(celluleEntete("Note /20", policeEntete));
            tableau.addCell(celluleEntete("Date evaluation", policeEntete));

            if (notes.isEmpty()) {
                PdfPCell celluleVide = new PdfPCell(new Phrase("Aucune note saisie", policeCellule));
                celluleVide.setColspan(3);
                celluleVide.setPadding(6);
                tableau.addCell(celluleVide);
            } else {
                for (Note note : notes) {
                    String intituleCours = note.getInscription().getCours().getCode()
                            + " - " + note.getInscription().getCours().getIntitule();
                    String dateTexte = note.getDateEvaluation() != null
                            ? note.getDateEvaluation().format(FORMAT_DATE) : "-";

                    tableau.addCell(cellule(intituleCours, policeCellule));
                    tableau.addCell(cellule(String.valueOf(note.getValeur()), policeCellule));
                    tableau.addCell(cellule(dateTexte, policeCellule));
                }
            }

            document.add(tableau);
            document.add(new Paragraph(" "));

            String texteMoyenne = moyenne != null ? String.format("%.2f/20", moyenne) : "-";
            document.add(new Paragraph("Moyenne generale : " + texteMoyenne, policeMoyenne));

        } catch (DocumentException e) {
            throw new IllegalStateException("Erreur lors de la generation du bulletin PDF", e);
        } finally {
            document.close();
        }

        return sortie.toByteArray();
    }

    private PdfPCell celluleEntete(String texte, Font police) {
        PdfPCell cellule = new PdfPCell(new Phrase(texte, police));
        cellule.setPadding(6);
        return cellule;
    }

    private PdfPCell cellule(String texte, Font police) {
        PdfPCell cellule = new PdfPCell(new Phrase(texte, police));
        cellule.setPadding(5);
        return cellule;
    }
}
