package com.esitec.utils;

import com.esitec.models.Cours;
import com.esitec.models.Seance;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;

import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Utilitaire pour la génération de fiches de suivi pédagogique en PDF.
 * Utilise la bibliothèque iText.
 */
public class PdfGenerator {

    // Couleurs ESITEC
    private static final BaseColor COULEUR_TITRE    = new BaseColor(0, 51, 102);   // bleu foncé
    private static final BaseColor COULEUR_ENTETE   = new BaseColor(0, 102, 204);  // bleu moyen
    private static final BaseColor COULEUR_LIGNE_PAIRE = new BaseColor(230, 240, 255); // bleu clair

    /**
     * Génère une fiche de suivi pédagogique pour un cours donné.
     *
     * @param cours       Le cours concerné
     * @param seances     La liste des séances du cours
     * @param nomEnseignant Nom complet de l'enseignant
     * @param cheminFichier Chemin du fichier PDF à créer
     */
    public static boolean genererFicheSuivi(Cours cours, List<Seance> seances,
                                             String nomEnseignant, String cheminFichier) {
        Document document = new Document(PageSize.A4.rotate()); // Format paysage
        try {
            PdfWriter.getInstance(document, new FileOutputStream(cheminFichier));
            document.open();

            // ===== EN-TÊTE =====
            ajouterEnTete(document, cours, nomEnseignant);

            // ===== TABLEAU DES SÉANCES =====
            ajouterTableauSeances(document, seances, cours);

            // ===== RÉSUMÉ =====
            ajouterResume(document, seances, cours);

            document.close();
            return true;

        } catch (DocumentException | IOException e) {
            System.err.println("Erreur génération PDF : " + e.getMessage());
            return false;
        }
    }

    /**
     * Ajoute l'en-tête du document avec les informations du cours.
     */
    private static void ajouterEnTete(Document doc, Cours cours, String nomEnseignant)
            throws DocumentException {

        // Titre principal
        Font fontTitre = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, COULEUR_TITRE);
        Paragraph titre = new Paragraph("FICHE DE SUIVI PÉDAGOGIQUE", fontTitre);
        titre.setAlignment(Element.ALIGN_CENTER);
        titre.setSpacingAfter(5);
        doc.add(titre);

        // Sous-titre établissement
        Font fontEtab = new Font(Font.FontFamily.HELVETICA, 12, Font.ITALIC, BaseColor.GRAY);
        Paragraph etab = new Paragraph("ESITEC - Groupe SUP de CO Dakar", fontEtab);
        etab.setAlignment(Element.ALIGN_CENTER);
        etab.setSpacingAfter(15);
        doc.add(etab);

        // Ligne de séparation
        doc.add(new LineSeparator());
        doc.add(Chunk.NEWLINE);

        // Informations du cours en tableau
        PdfPTable infoTable = new PdfPTable(4);
        infoTable.setWidthPercentage(100);
        infoTable.setSpacingAfter(20);

        Font fontLabel = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.WHITE);
        Font fontValeur = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, BaseColor.BLACK);

        ajouterCelluleInfo(infoTable, "Matière", fontLabel, fontValeur, cours.getMatiere());
        ajouterCelluleInfo(infoTable, "Classe", fontLabel, fontValeur, cours.getClasse());
        ajouterCelluleInfo(infoTable, "Enseignant", fontLabel, fontValeur, nomEnseignant);
        ajouterCelluleInfo(infoTable, "Date de génération", fontLabel, fontValeur,
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));

        doc.add(infoTable);
    }

    /**
     * Ajoute le tableau des séances.
     */
    private static void ajouterTableauSeances(Document doc, List<Seance> seances, Cours cours)
            throws DocumentException {

        Font fontEntete = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.WHITE);
        Font fontContenu = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL, BaseColor.BLACK);

        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{2, 1.5f, 1, 4, 2.5f, 1.5f});

        // En-têtes du tableau
        String[] entetes = {"Date", "Heure", "Durée (min)", "Contenu", "Observations", "Statut"};
        for (String entete : entetes) {
            PdfPCell cell = new PdfPCell(new Phrase(entete, fontEntete));
            cell.setBackgroundColor(COULEUR_ENTETE);
            cell.setPadding(8);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }

        // Lignes de données
        DateTimeFormatter formatDate = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        boolean lignePaire = false;

        if (seances.isEmpty()) {
            // Message si aucune séance
            PdfPCell cellVide = new PdfPCell(new Phrase("Aucune séance enregistrée.", fontContenu));
            cellVide.setColspan(6);
            cellVide.setPadding(10);
            cellVide.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cellVide);
        } else {
            for (Seance s : seances) {
                BaseColor bgColor = lignePaire ? COULEUR_LIGNE_PAIRE : BaseColor.WHITE;

                ajouterCellule(table, s.getDate().format(formatDate), fontContenu, bgColor, Element.ALIGN_CENTER);
                ajouterCellule(table, s.getHeure().toString(), fontContenu, bgColor, Element.ALIGN_CENTER);
                ajouterCellule(table, String.valueOf(s.getDuree()), fontContenu, bgColor, Element.ALIGN_CENTER);
                ajouterCellule(table, s.getContenu(), fontContenu, bgColor, Element.ALIGN_LEFT);
                ajouterCellule(table, s.getObservations() != null ? s.getObservations() : "-",
                        fontContenu, bgColor, Element.ALIGN_LEFT);

                // Cellule statut avec couleur
                BaseColor couleurStatut = switch (s.getStatut()) {
                    case "VALIDE"     -> new BaseColor(0, 153, 51);
                    case "REJETE"     -> new BaseColor(204, 0, 0);
                    default           -> new BaseColor(204, 102, 0);
                };
                Font fontStatut = new Font(Font.FontFamily.HELVETICA, 8, Font.BOLD, couleurStatut);
                PdfPCell cellStatut = new PdfPCell(new Phrase(s.getStatut(), fontStatut));
                cellStatut.setBackgroundColor(bgColor);
                cellStatut.setPadding(5);
                cellStatut.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(cellStatut);

                lignePaire = !lignePaire;
            }
        }

        doc.add(table);
    }

    /**
     * Ajoute le résumé en bas du document.
     */
    private static void ajouterResume(Document doc, List<Seance> seances, Cours cours)
            throws DocumentException {

        doc.add(Chunk.NEWLINE);
        doc.add(new LineSeparator());
        doc.add(Chunk.NEWLINE);

        Font fontResume = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, COULEUR_TITRE);

        // Calcul des statistiques
        long totalSeances  = seances.size();
        long validees      = seances.stream().filter(s -> "VALIDE".equals(s.getStatut())).count();
        long enAttente     = seances.stream().filter(s -> "EN_ATTENTE".equals(s.getStatut())).count();
        int totalMinutes   = seances.stream().mapToInt(Seance::getDuree).sum();
        int totalHeures    = totalMinutes / 60;
        int restMinutes    = totalMinutes % 60;

        PdfPTable resumeTable = new PdfPTable(4);
        resumeTable.setWidthPercentage(80);
        resumeTable.setHorizontalAlignment(Element.ALIGN_CENTER);

        Font fontLabel = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.WHITE);
        Font fontVal   = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD, COULEUR_TITRE);

        ajouterCelluleResume(resumeTable, "Total séances", String.valueOf(totalSeances), fontLabel, fontVal);
        ajouterCelluleResume(resumeTable, "Séances validées", String.valueOf(validees), fontLabel, fontVal);
        ajouterCelluleResume(resumeTable, "En attente", String.valueOf(enAttente), fontLabel, fontVal);
        ajouterCelluleResume(resumeTable, "Volume horaire effectué",
                totalHeures + "h " + restMinutes + "min", fontLabel, fontVal);

        doc.add(resumeTable);

        // Volume horaire prévu vs effectué
        doc.add(Chunk.NEWLINE);
        Font fontInfo = new Font(Font.FontFamily.HELVETICA, 9, Font.ITALIC, BaseColor.GRAY);
        Paragraph progression = new Paragraph(
            "Volume horaire prévu : " + cours.getVolumeHoraire() + "h   |   " +
            "Heures effectuées (validées) : " + totalHeures + "h " + restMinutes + "min",
            fontInfo);
        progression.setAlignment(Element.ALIGN_CENTER);
        doc.add(progression);
    }

    // ===== MÉTHODES UTILITAIRES =====

    private static void ajouterCelluleInfo(PdfPTable table, String label, Font fontLabel,
                                            Font fontValeur, String valeur) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, fontLabel));
        labelCell.setBackgroundColor(COULEUR_TITRE);
        labelCell.setPadding(6);

        PdfPCell valCell = new PdfPCell(new Phrase(valeur, fontValeur));
        valCell.setPadding(6);

        table.addCell(labelCell);
        table.addCell(valCell);
    }

    private static void ajouterCellule(PdfPTable table, String texte, Font font,
                                        BaseColor bg, int alignement) {
        PdfPCell cell = new PdfPCell(new Phrase(texte, font));
        cell.setBackgroundColor(bg);
        cell.setPadding(5);
        cell.setHorizontalAlignment(alignement);
        table.addCell(cell);
    }

    private static void ajouterCelluleResume(PdfPTable table, String label, String valeur,
                                              Font fontLabel, Font fontVal) {
        PdfPCell lCell = new PdfPCell(new Phrase(label, fontLabel));
        lCell.setBackgroundColor(COULEUR_ENTETE);
        lCell.setPadding(8);
        lCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(lCell);

        PdfPCell vCell = new PdfPCell(new Phrase(valeur, fontVal));
        vCell.setPadding(8);
        vCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(vCell);
    }
}
