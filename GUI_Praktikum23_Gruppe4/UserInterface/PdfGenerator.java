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
            String dbUrl = "jdbc:sqlite:C:\\Users\\UserKarim\\Documents\\BATIN\\WS2425\\GUI_WS2425\\gui_praktikum\\PatientenDB.db";
            Connection conn = DriverManager.getConnection(dbUrl);

            if (name.isEmpty() || vorname.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Bitte Name und Vorname eingeben, um die PDF zu erstellen.");
                return -1;
            }

            String patientSql = "SELECT geburtstag FROM patienten WHERE name = ? AND vorname = ?";
            PreparedStatement patientStmt = conn.prepareStatement(patientSql);
            patientStmt.setString(1, name);
            patientStmt.setString(2, vorname);
            ResultSet patientRs = patientStmt.executeQuery();

            if (!patientRs.next()) {
                JOptionPane.showMessageDialog(null, "Patient nicht gefunden: " + name + " " + vorname);
                conn.close();
                return -1;
            }

            String geburtstag = patientRs.getString("geburtstag");

            String sql = "SELECT datum, uhrzeit, blutzucker, einheit FROM patienten " +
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
                String dbEinheit = rs.getString("einheit");

                Double bzValue = parseBlutzuckerValue(blutzucker);

                // Konvertiere in die Standard-Einheit, falls nötig
                if (bzValue != null && !dbEinheit.equalsIgnoreCase(blutzuckerEinheit)) {
                    if (dbEinheit.equals("mmol/l") && blutzuckerEinheit.equals("mg/dl")) {
                        bzValue = bzValue * 18; // mmol/l -> mg/dl
                    } else if (dbEinheit.equals("mg/dl") && blutzuckerEinheit.equals("mmol/l")) {
                        bzValue = bzValue / 18; // mg/dl -> mmol/l
                    }
                }

                // Hinzufügen der konvertierten Werte zum Model
                model.addRow(new Object[]{datum, uhrzeit, String.format("%.2f", bzValue)});
            }

            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(null, "Keine Einträge für den Patienten " + name + " " + vorname + " gefunden.");
                conn.close();
                return -1;
            }

            String pdfPath = "C:\\Users\\UserKarim\\Documents\\BATIN\\WS2425\\GUI_WS2425\\gui_praktikum\\PDF_Ausgabe\\BlutzuckerWert_" + name + "_" + vorname + ".pdf";
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(pdfPath));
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
        try {
            return Double.parseDouble(blutzucker);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private BaseColor determineCellColor(Double bzValue, String einheit) {
        if (bzValue == null) return BaseColor.GRAY;
        switch (einheit) {
            case "mmol/l":
                if (bzValue < 3.9) return BaseColor.RED;
                else if (bzValue >= 5 && bzValue <= 6.9) return BaseColor.GREEN;
                else if (bzValue > 8.8) return BaseColor.YELLOW;
                break;
            case "mg/dl":
                if (bzValue < 70) return BaseColor.RED;
                else if (bzValue >= 90 && bzValue <= 125) return BaseColor.GREEN;
                else if (bzValue > 160) return BaseColor.YELLOW;
                break;
            default:
                return BaseColor.GRAY;
        }
        return BaseColor.GRAY;
    }
}
