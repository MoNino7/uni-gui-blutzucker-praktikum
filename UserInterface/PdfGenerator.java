import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class PdfGenerator {

    private String name;
    private String vorname;
    private String blutzuckerEinheit;

    // Konstruktor
    public PdfGenerator(JTextField nameEingabe, JTextField vornameEingabe, JTextField blutzuckerwertEinheit) {
        this.name = nameEingabe.getText().trim();
        this.vorname = vornameEingabe.getText().trim();
        this.blutzuckerEinheit = blutzuckerwertEinheit.getText();
    }

    public int erstellePdf() {
        try {
            String dbUrl = "jdbc:sqlite:resources/PatientenDB.db"; // Relativer Pfad;
            Connection conn = DriverManager.getConnection(dbUrl);

            if (name.isEmpty() || vorname.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Bitte Name und Vorname eingeben, um die PDF zu erstellen.");
                return -1;
            }

            String patientSql = "SELECT geburtstag FROM patienten WHERE name = ? AND vorname = ?";
            PreparedStatement patientSmt = conn.prepareStatement(patientSql);
            patientSmt.setString(1, name);
            patientSmt.setString(2, vorname);
            ResultSet patientRs = patientSmt.executeQuery();


            if (!patientRs.next()) {
                JOptionPane.showMessageDialog(null, "Patient nicht gefunden: " + name + " " + vorname);
                conn.close();
                return -1;
            }

            String geburtstag = patientRs.getString("geburtstag");

            String sql = "SELECT datum, uhrzeit, blutzucker, blutzucker_einheit FROM patienten " +
                    "WHERE name = ? AND vorname = ? AND datum >= date('now', '-31 days') ORDER BY datum, uhrzeit";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setString(2, vorname);
            ResultSet rs = stmt.executeQuery();

            DefaultTableModel model = new DefaultTableModel(new String[]{"Datum", "Uhrzeit", "Blutzucker"}, 0);

            while (rs.next()) {
                String datum = rs.getString("datum");
                String uhrzeit = rs.getString("uhrzeit");
                String blutzucker = rs.getString("blutzucker");
                String dbEinheit = rs.getString("blutzucker_einheit");

                Double bzValue = parseBlutzuckerValue(blutzucker);

                // Konvertiere in die Standard-Einheit, falls nötig
                if (bzValue != null && !dbEinheit.equalsIgnoreCase(blutzuckerEinheit)) {
                    if ("mmol/l".equalsIgnoreCase(dbEinheit) && "mg/dl".equalsIgnoreCase(blutzuckerEinheit)) {
                        bzValue = bzValue * 18; // mmol/l -> mg/dl
                    } else if ("mg/dl".equalsIgnoreCase(dbEinheit) && "mmol/l".equalsIgnoreCase(blutzuckerEinheit)) {
                        bzValue = bzValue / 18; // mg/dl -> mmol/l
                    }
                }

                System.out.println("Datum: " + datum + ", Uhrzeit: " + uhrzeit + ", Wert: " + bzValue + " " + blutzuckerEinheit);
                model.addRow(new Object[]{datum, uhrzeit, String.format("%.2f", bzValue)});
            }

            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(null, "Keine Einträge für den Patienten " + name + " " + vorname + " gefunden.");
                conn.close();
                return -1;
            }

            String pdfPath = "./resources/PDF_Ausgabe/BlutzuckerWert_" + name + "_" + vorname + ".pdf";
            Document document = new Document();
            FileOutputStream fos = new FileOutputStream(pdfPath);
            PdfWriter writer = PdfWriter.getInstance(document, fos);
            document.open();

            Paragraph header = new Paragraph("Patienteninformationen\n\n", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16));
            header.add(new Paragraph("Name: " + name, FontFactory.getFont(FontFactory.HELVETICA, 12)));
            header.add(new Paragraph("Vorname: " + vorname, FontFactory.getFont(FontFactory.HELVETICA, 12)));
            header.add(new Paragraph("Geburtstag: " + geburtstag + "\n\n", FontFactory.getFont(FontFactory.HELVETICA, 12)));
            document.add(header);

            PdfPTable pdfTable = new PdfPTable(3);
            pdfTable.setWidthPercentage(100);
            pdfTable.addCell(createHeaderCell("Datum"));
            pdfTable.addCell(createHeaderCell("Uhrzeit"));
            pdfTable.addCell(createHeaderCell("Blutzuckerwert"));

            for (int i = 0; i < model.getRowCount(); i++) {
                String datum = model.getValueAt(i, 0).toString();
                String uhrzeit = model.getValueAt(i, 1).toString();
                String bzValue = model.getValueAt(i, 2).toString();

                Double bzValueDouble = parseBlutzuckerValue(bzValue);
                BaseColor cellColor = determineCellColor(bzValueDouble, blutzuckerEinheit);

                pdfTable.addCell(createStandardCell(datum));
                pdfTable.addCell(createStandardCell(uhrzeit));
                pdfTable.addCell(createColoredCell(bzValue, cellColor));
            }

            document.add(pdfTable);
            document.close();
            conn.close();
            fos.flush(); // Stellt sicher, dass der Stream geflasht wird
            fos.close(); // Schließt den Stream
            return 0;

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Fehler beim Exportieren: " + ex.getMessage(), "Fehler", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
            return -1;
        }
    }

    private PdfPCell createHeaderCell(String text) {
        Font font = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.BLACK);
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
        cell.setPadding(5);
        return cell;
    }

    private PdfPCell createStandardCell(String text) {
        Font font = FontFactory.getFont(FontFactory.HELVETICA, 12, BaseColor.BLACK);
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(5);
        return cell;
    }

    private PdfPCell createColoredCell(String text, BaseColor color) {
        Font font = FontFactory.getFont(FontFactory.HELVETICA, 12, BaseColor.BLACK);
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(color);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(5);
        return cell;
    }

    private Double parseBlutzuckerValue(String blutzucker) {
        if (blutzucker == null || blutzucker.isEmpty()) {
            return null;
        }
        try {
            // Konvertiert das Komma zu einem Punkt, wenn nötig
            blutzucker = blutzucker.replace(",", ".");
            return Double.parseDouble(blutzucker);
        } catch (NumberFormatException e) {
            System.out.println("Ungültiger Blutzuckerwert: " + blutzucker);
            return null;
        }
    }


    private BaseColor determineCellColor(Double bzValue, String einheit) {
        if (bzValue == null) return BaseColor.GRAY;

        if ("mmol/l".equalsIgnoreCase(einheit)) {
            if (bzValue < 3.9) return BaseColor.RED; // Niedrig
            else if (bzValue >= 3.9 && bzValue <= 6.9) return BaseColor.GREEN; // Normal
            else return BaseColor.YELLOW; // Hoch
        } else if ("mg/dl".equalsIgnoreCase(einheit)) {
            if (bzValue < 70) return BaseColor.RED; // Niedrig
            else if (bzValue >= 70 && bzValue <= 125) return BaseColor.GREEN; // Normal
            else return BaseColor.YELLOW; // Hoch
        }

        return BaseColor.GRAY; // Standardfarbe
    }
}
