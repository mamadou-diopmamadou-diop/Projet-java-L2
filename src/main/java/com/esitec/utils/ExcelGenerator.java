package com.esitec.utils;

import com.esitec.models.Cours;
import com.esitec.models.Seance;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;

import java.io.FileOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Générateur de fiches de suivi en format Excel (.xlsx) avec Apache POI.
 */
public class ExcelGenerator {

    /**
     * Génère un fichier Excel de suivi pédagogique.
     */
    public static boolean genererFicheSuivi(Cours cours, List<Seance> seances,
                                             String nomEnseignant, String cheminFichier) {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            XSSFSheet sheet = workbook.createSheet("Fiche de Suivi");

            // Largeurs des colonnes
            sheet.setColumnWidth(0, 4000);  // Date
            sheet.setColumnWidth(1, 3000);  // Heure
            sheet.setColumnWidth(2, 3000);  // Durée
            sheet.setColumnWidth(3, 10000); // Contenu
            sheet.setColumnWidth(4, 6000);  // Observations
            sheet.setColumnWidth(5, 3500);  // Statut

            // ===== STYLES =====
            CellStyle styleTitre = workbook.createCellStyle();
            XSSFFont fontTitre = workbook.createFont();
            fontTitre.setBold(true);
            fontTitre.setFontHeightInPoints((short) 18);
            fontTitre.setColor(IndexedColors.WHITE.getIndex());
            styleTitre.setFont(fontTitre);
            styleTitre.setFillForegroundColor(new XSSFColor(new byte[]{0, 51, (byte)102}, null));
            styleTitre.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            styleTitre.setAlignment(HorizontalAlignment.CENTER);
            styleTitre.setVerticalAlignment(VerticalAlignment.CENTER);

            CellStyle styleInfo = workbook.createCellStyle();
            XSSFFont fontInfo = workbook.createFont();
            fontInfo.setBold(true);
            fontInfo.setFontHeightInPoints((short) 11);
            styleInfo.setFont(fontInfo);
            styleInfo.setFillForegroundColor(new XSSFColor(new byte[]{(byte)220, (byte)235, (byte)255}, null));
            styleInfo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            styleInfo.setBorderBottom(BorderStyle.THIN);
            styleInfo.setBorderTop(BorderStyle.THIN);

            CellStyle styleEntete = workbook.createCellStyle();
            XSSFFont fontEntete = workbook.createFont();
            fontEntete.setBold(true);
            fontEntete.setColor(IndexedColors.WHITE.getIndex());
            styleEntete.setFont(fontEntete);
            styleEntete.setFillForegroundColor(new XSSFColor(new byte[]{0, (byte)102, (byte)204}, null));
            styleEntete.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            styleEntete.setAlignment(HorizontalAlignment.CENTER);
            styleEntete.setBorderBottom(BorderStyle.THIN);
            styleEntete.setBorderTop(BorderStyle.THIN);
            styleEntete.setBorderLeft(BorderStyle.THIN);
            styleEntete.setBorderRight(BorderStyle.THIN);

            CellStyle styleDonnee = workbook.createCellStyle();
            styleDonnee.setBorderBottom(BorderStyle.THIN);
            styleDonnee.setBorderTop(BorderStyle.THIN);
            styleDonnee.setBorderLeft(BorderStyle.THIN);
            styleDonnee.setBorderRight(BorderStyle.THIN);

            CellStyle styleDonneePaire = workbook.createCellStyle();
            styleDonneePaire.cloneStyleFrom(styleDonnee);
            styleDonneePaire.setFillForegroundColor(new XSSFColor(new byte[]{(byte)235, (byte)244, (byte)255}, null));
            styleDonneePaire.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            CellStyle styleValide = workbook.createCellStyle();
            styleValide.cloneStyleFrom(styleDonnee);
            XSSFFont fVert = workbook.createFont();
            fVert.setBold(true);
            fVert.setColor(new XSSFColor(new byte[]{0, (byte)128, 0}, null));
            styleValide.setFont(fVert);
            styleValide.setAlignment(HorizontalAlignment.CENTER);

            CellStyle styleRejete = workbook.createCellStyle();
            styleRejete.cloneStyleFrom(styleDonnee);
            XSSFFont fRouge = workbook.createFont();
            fRouge.setBold(true);
            fRouge.setColor(new XSSFColor(new byte[]{(byte)180, 0, 0}, null));
            styleRejete.setFont(fRouge);
            styleRejete.setAlignment(HorizontalAlignment.CENTER);

            CellStyle styleAttente = workbook.createCellStyle();
            styleAttente.cloneStyleFrom(styleDonnee);
            XSSFFont fOrange = workbook.createFont();
            fOrange.setBold(true);
            fOrange.setColor(new XSSFColor(new byte[]{(byte)200, (byte)100, 0}, null));
            styleAttente.setFont(fOrange);
            styleAttente.setAlignment(HorizontalAlignment.CENTER);

            int ligne = 0;

            // ===== TITRE =====
            Row rowTitre = sheet.createRow(ligne++);
            rowTitre.setHeight((short) 900);
            Cell cellTitre = rowTitre.createCell(0);
            cellTitre.setCellValue("FICHE DE SUIVI PÉDAGOGIQUE — ESITEC");
            cellTitre.setCellStyle(styleTitre);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 5));

            ligne++; // ligne vide

            // ===== INFOS DU COURS =====
            creerLigneInfo(sheet, ligne++, "Matière", cours.getMatiere(), styleInfo, workbook);
            creerLigneInfo(sheet, ligne++, "Classe", cours.getClasse(), styleInfo, workbook);
            creerLigneInfo(sheet, ligne++, "Enseignant", nomEnseignant, styleInfo, workbook);
            creerLigneInfo(sheet, ligne++, "Volume horaire prévu", cours.getVolumeHoraire() + " heures", styleInfo, workbook);

            ligne++; // ligne vide

            // ===== EN-TÊTES DU TABLEAU =====
            Row rowEntete = sheet.createRow(ligne++);
            rowEntete.setHeight((short) 500);
            String[] entetes = {"Date", "Heure", "Durée (min)", "Contenu du cours", "Observations", "Statut"};
            for (int i = 0; i < entetes.length; i++) {
                Cell c = rowEntete.createCell(i);
                c.setCellValue(entetes[i]);
                c.setCellStyle(styleEntete);
            }

            // ===== DONNÉES =====
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            boolean paire = false;
            int totalMinutes = 0;
            long nbValides = 0, nbAttente = 0, nbRejetes = 0;

            for (Seance s : seances) {
                Row row = sheet.createRow(ligne++);
                CellStyle cs = paire ? styleDonneePaire : styleDonnee;

                row.createCell(0).setCellValue(s.getDate().format(fmt));
                row.getCell(0).setCellStyle(cs);

                row.createCell(1).setCellValue(s.getHeure().toString());
                row.getCell(1).setCellStyle(cs);

                row.createCell(2).setCellValue(s.getDuree());
                row.getCell(2).setCellStyle(cs);

                row.createCell(3).setCellValue(s.getContenu());
                row.getCell(3).setCellStyle(cs);

                row.createCell(4).setCellValue(s.getObservations() != null ? s.getObservations() : "");
                row.getCell(4).setCellStyle(cs);

                Cell cellStatut = row.createCell(5);
                cellStatut.setCellValue(s.getStatut());
                cellStatut.setCellStyle(switch (s.getStatut()) {
                    case "VALIDE"  -> { nbValides++;  totalMinutes += s.getDuree(); yield styleValide; }
                    case "REJETE"  -> { nbRejetes++;  yield styleRejete; }
                    default        -> { nbAttente++;  yield styleAttente; }
                });

                paire = !paire;
            }

            ligne++; // ligne vide

            // ===== RÉSUMÉ =====
            String[] resumeLabels = {"Total séances", "Validées", "En attente", "Rejetées", "Heures effectuées"};
            String[] resumeVals = {
                String.valueOf(seances.size()),
                String.valueOf(nbValides),
                String.valueOf(nbAttente),
                String.valueOf(nbRejetes),
                (totalMinutes / 60) + "h " + (totalMinutes % 60) + "min"
            };

            CellStyle styleResumeLabel = workbook.createCellStyle();
            styleResumeLabel.setFillForegroundColor(new XSSFColor(new byte[]{0, 51, (byte)102}, null));
            styleResumeLabel.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            XSSFFont fResume = workbook.createFont();
            fResume.setBold(true);
            fResume.setColor(IndexedColors.WHITE.getIndex());
            styleResumeLabel.setFont(fResume);
            styleResumeLabel.setAlignment(HorizontalAlignment.CENTER);

            CellStyle styleResumeVal = workbook.createCellStyle();
            XSSFFont fResumeVal = workbook.createFont();
            fResumeVal.setBold(true);
            fResumeVal.setFontHeightInPoints((short) 13);
            styleResumeVal.setFont(fResumeVal);
            styleResumeVal.setAlignment(HorizontalAlignment.CENTER);

            Row rowResumeLabel = sheet.createRow(ligne++);
            Row rowResumeVal   = sheet.createRow(ligne);
            for (int i = 0; i < resumeLabels.length; i++) {
                Cell cl = rowResumeLabel.createCell(i);
                cl.setCellValue(resumeLabels[i]);
                cl.setCellStyle(styleResumeLabel);

                Cell cv = rowResumeVal.createCell(i);
                cv.setCellValue(resumeVals[i]);
                cv.setCellStyle(styleResumeVal);
            }

            // Écriture du fichier
            try (FileOutputStream fos = new FileOutputStream(cheminFichier)) {
                workbook.write(fos);
            }
            return true;

        } catch (IOException e) {
            System.err.println("Erreur génération Excel : " + e.getMessage());
            return false;
        }
    }

    private static void creerLigneInfo(XSSFSheet sheet, int numLigne, String label,
                                        String valeur, CellStyle style, XSSFWorkbook wb) {
        Row row = sheet.createRow(numLigne);
        CellStyle styleLabel = wb.createCellStyle();
        styleLabel.cloneStyleFrom(style);
        XSSFFont f = wb.createFont();
        f.setBold(true);
        styleLabel.setFont(f);

        Cell cLabel = row.createCell(0);
        cLabel.setCellValue(label + " :");
        cLabel.setCellStyle(styleLabel);

        Cell cVal = row.createCell(1);
        cVal.setCellValue(valeur);
        cVal.setCellStyle(style);
        sheet.addMergedRegion(new CellRangeAddress(numLigne, numLigne, 1, 5));
    }
}
