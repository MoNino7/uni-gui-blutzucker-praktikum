import com.itextpdf.text.*;
import com.itextpdf.text.Font;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.FileOutputStream;
import java.sql.*;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import static java.awt.Color.*;
import static java.awt.SystemColor.text;

public class FrameGuiPraktikum23 extends JFrame {

    // Globale Variablen
    private final JTextField geburtstagEingabe;
    private final JTextField zeitstempelDatum;
    private final JTextField zeitstempelUhrzeit;
    private final JTextField mahlzeitengroesseEingabe;
    private final JTextField medikationEingabe;
    private final JTextField Angaben1;
    public Patient patient;
    private final JTextField nameEingabe;
    private final JTextField vornameEingabe;

    private JTextField blutzuckerwertEingabe;
    private JTextField blutzuckerwertEinheit;
    private JButton auswerten;


    FrameGuiPraktikum23() {

        setDefaultCloseOperation(3);
        setSize(600, 500);
        setTitle("Dokumentation der Blutzuckerwerte");

        ImageIcon image = new ImageIcon(getClass().getResource("medical_logo.jpg"));
        setIconImage(image.getImage());
        setLayout((LayoutManager) null);

        JLabel nameText = new JLabel("Name:");
        nameText.setForeground(black);
        nameText.setBounds(50, 10, 200, 30);
        this.add(nameText);

        JLabel vornameText = new JLabel("Vorname :");
        vornameText.setForeground(black);
        vornameText.setBounds(50, 50, 200, 30);
        this.add(vornameText);

        JLabel geburtstagText = new JLabel("Geburtstag :");
        geburtstagText.setForeground(black);
        geburtstagText.setBounds(50, 90, 200, 30);
        this.add(geburtstagText);

        JLabel zeitstempelDatumText = new JLabel("Datum :");
        zeitstempelDatumText.setForeground(black);
        zeitstempelDatumText.setBounds(50, 130, 200, 30);
        this.add(zeitstempelDatumText);

        JLabel zeitstempelUhrzeitText = new JLabel("Uhrzeit :");
        zeitstempelUhrzeitText.setForeground(black);
        zeitstempelUhrzeitText.setBounds(50, 170, 200, 30);
        this.add(zeitstempelUhrzeitText);

        JLabel blutzuckerwertText = new JLabel("Blutzuckerwert :");
        blutzuckerwertText.setForeground(black);
        blutzuckerwertText.setBounds(50, 210, 200, 30);
        this.add(blutzuckerwertText);

        JLabel mahlzeitengroesseText = new JLabel("Mahlzeitengröße :");
        mahlzeitengroesseText.setForeground(black);
        mahlzeitengroesseText.setBounds(50, 250, 200, 30);
        this.add(mahlzeitengroesseText);

        JLabel medikationText = new JLabel("Medikation :");
        medikationText.setForeground(black);
        medikationText.setBounds(50, 290, 200, 30);
        this.add(medikationText);

        JLabel Angaben = new JLabel("Bemerkungen :");
        Angaben.setForeground(black);
        Angaben.setBounds(50, 330, 400, 30);
        this.add(Angaben);

        auswerten = new JButton("Auswerten");
        auswerten.setForeground(white);
        auswerten.setBackground(new Color(154, 154, 154));
        auswerten.setBounds(300, 400, 200, 30);
        auswerten.setFocusable(false);
        add(this.auswerten);
        auswerten.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                speichereDaten();
                PdfErstellen();
            }
        });


        nameEingabe = new JTextField();
        nameEingabe.setBounds(300, 10, 200, 30);
        this.add(nameEingabe);

        vornameEingabe = new JTextField();
        vornameEingabe.setBounds(300, 50, 200, 30);
        this.add(vornameEingabe);

        geburtstagEingabe = new JTextField();
        geburtstagEingabe.setBounds(300, 90, 200, 30);
        this.add(geburtstagEingabe);

        zeitstempelDatum = new JTextField();
        zeitstempelDatum.setBounds(300, 130, 200, 30);
        zeitstempelDatum.setBorder(null);
        zeitstempelDatum.setEditable(false);

        zeitstempelUhrzeit = new JTextField();
        zeitstempelUhrzeit.setBounds(300, 170, 200, 30);
        zeitstempelUhrzeit.setBorder(null);
        zeitstempelUhrzeit.setEditable(false);

        Timer timer = new Timer(1000, (e) -> {
            String currentDate = (new SimpleDateFormat("dd.MM.yyyy")).format(new Date());
            String currentTime = (new SimpleDateFormat("HH:mm:ss")).format(new Date());
            zeitstempelDatum.setText(currentDate);
            zeitstempelUhrzeit.setText(currentTime);
        });
        timer.start();
        this.add(zeitstempelDatum);
        this.add(zeitstempelUhrzeit);

        blutzuckerwertEingabe = new JTextField();
        blutzuckerwertEingabe.setBounds(300, 210, 150, 30);
        this.add(this.blutzuckerwertEingabe);

        blutzuckerwertEinheit = new JTextField("mmol/l");
        blutzuckerwertEinheit.setBounds(460, 210, 40, 30);
        blutzuckerwertEinheit.setEditable(false);
        blutzuckerwertEinheit.setBorder(null);
        this.add(this.blutzuckerwertEinheit);

        mahlzeitengroesseEingabe = new JTextField();
        mahlzeitengroesseEingabe.setBounds(300, 250, 200, 30);
        this.add(mahlzeitengroesseEingabe);

        medikationEingabe = new JTextField();
        medikationEingabe.setBounds(300, 290, 200, 30);
        this.add(medikationEingabe);

        Angaben1 = new JTextField();
        Angaben1.setBounds(300, 330, 200, 30);
        this.add(Angaben1);

        JMenuBar menuBar = new JMenuBar();
        JMenu dateiMenu = new JMenu("Datei");

        JMenu masseinheitMenu = new JMenu("Maßeinheit festlegen");
        JMenuItem beenden = new JMenuItem("Beenden");
        dateiMenu.add(beenden);
        menuBar.add(dateiMenu);
        menuBar.add(masseinheitMenu);
        this.setJMenuBar(menuBar);

        beenden.addActionListener((e) -> {
            System.exit(0);
        });

        masseinheitMenu.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                FrameGuiPraktikum23.this.masseinheitRadioButtonWindow();
            }
        });
        this.setLocationRelativeTo(null);
        this.setVisible(true);
    }

    private void PdfErstellen() {
        try {
            // Verbindung zur SQLite-Datenbank herstellen
            String dbUrl = "jdbc:sqlite:/home/mo/Uni/3Semester/gui_praktikum/PatientenDB.db";
            Connection conn = DriverManager.getConnection(dbUrl);

            String sql = "SELECT datum, uhrzeit, blutzucker FROM patienten WHERE datum >= date('now', '-31 days') ORDER BY datum, uhrzeit";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            // JTable-Model initialisieren
            DefaultTableModel model = new DefaultTableModel(new String[]{"Datum", "Uhrzeit", "Blutzucker"}, 0);

            while (rs.next()) {
                String datum = rs.getString("datum");
                String uhrzeit = rs.getString("uhrzeit");
                String blutzucker = rs.getString("blutzucker");

                model.addRow(new Object[]{datum, uhrzeit, blutzucker});
            }

            //JTable table = new JTable(model);
           // JOptionPane.showMessageDialog(null, new JScrollPane(table), "Tabellarische Übersicht", JOptionPane.INFORMATION_MESSAGE);

            // PDF-Erstellung mit farbigen Zellen
            String pdfPath = "/home/mo/Uni/3Semester/gui_praktikum/BlutzuckerWert.pdf"; // Absoluter Pfad
            System.out.println("Speichere PDF unter: " + pdfPath); // Debugging-Ausgabe

            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(pdfPath));
            document.open();

            PdfPTable pdfTable = new PdfPTable(3);
            pdfTable.setWidthPercentage(100);
            pdfTable.addCell(createHeaderCell("Datum"));
            pdfTable.addCell(createHeaderCell("Uhrzeit"));
            pdfTable.addCell(createHeaderCell("Blutzuckerwert"));

            for (int i = 0; i < model.getRowCount(); i++) {
                String datum = model.getValueAt(i, 0).toString();
                String uhrzeit = model.getValueAt(i, 1).toString();
                String blutzucker = model.getValueAt(i, 2).toString();

                // Fehlerbehandlung für das Parsen von Blutzuckerwerten
                Double BZ = null;
                try {
                    BZ = Double.parseDouble(blutzucker);
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(null, "Fehler beim Parsen des Blutzuckerwertes: " + blutzucker, "Fehler", JOptionPane.ERROR_MESSAGE);
                    continue; // Überspringe diese Zeile bei Fehlern
                }

                
                String blutzuckerwertEinheitAkt= blutzuckerwertEinheit.getText();
                BaseColor cellColor = null;
                switch (blutzuckerwertEinheitAkt) {
                    case "mmol/l": {
                        // Hypoglykämie: Unterzuckerung (unter 3.9 mmol/l)
                        if (BZ < 3.9) {
                            cellColor = BaseColor.RED; // Rot für Hypoglykämie
                        }
                        // Normalbereich: Normaler Blutzucker (zwischen 5 und 6.9 mmol/l)
                        else if (BZ >= 5 && BZ <= 6.9) {
                            cellColor = BaseColor.GREEN; // Grün für Normalbereich
                        }
                        // Hyperglykämie: Überzuckerung (über 8.8 mmol/l)
                        else if (BZ > 8.8) {
                            cellColor = BaseColor.YELLOW; // Gelb für Hyperglykämie
                        }
                        break;
                    }

                    case "mg/dl": {
                        // Hypoglykämie: Unterzuckerung (unter 70 mg/dl)
                        if (BZ < 70) {
                            cellColor = BaseColor.RED; // Rot für Hypoglykämie
                        }
                        // Normalbereich: Normaler Blutzucker (zwischen 90 und 125 mg/dl)
                        else if (BZ >= 90 && BZ <= 125) {
                            cellColor = BaseColor.GREEN; // Grün für Normalbereich
                        }
                        // Hyperglykämie: Überzuckerung (über 160 mg/dl)
                        else if (BZ > 160) {
                            cellColor = BaseColor.YELLOW; // Gelb für Hyperglykämie
                        }
                        break;
                    }

                    default:
                        // Standardfall: Keine gültige Einheit
                        cellColor = BaseColor.GRAY; // Grau, falls keine gültige Einheit angegeben wurde
                        break;
                }

                pdfTable.addCell(createStandardCell(datum));
                pdfTable.addCell(createStandardCell(uhrzeit));
                pdfTable.addCell(createColoredCell(String.valueOf(blutzucker), cellColor));
            }

            document.add(pdfTable);
            document.close();

            JOptionPane.showMessageDialog(null, "PDF wurde erfolgreich aktualisiert: " + pdfPath, "Erfolg", JOptionPane.INFORMATION_MESSAGE);

            conn.close();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Fehler beim Exportieren: " + ex.getMessage(), "Fehler", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }



    public void masseinheitRadioButtonWindow() {
        JFrame radioFrame = new JFrame("RadioButton Auswahl");
        radioFrame.setDefaultCloseOperation(2);
        radioFrame.setSize(300, 200);
        radioFrame.setLayout(new BorderLayout());

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS)); // Vertikale Anordnung

        JRadioButton optionMMOL = new JRadioButton("mmol/l");
        JRadioButton optionMG = new JRadioButton("mg/dl");
        optionMMOL.setFocusable(false);
        optionMG.setFocusable(false);

        if(blutzuckerwertEinheit.getText().equals("mmol/l")){
            optionMMOL.setSelected(true);
        }

        if(blutzuckerwertEinheit.getText().equals("mg/dl")){
            optionMG.setSelected(true);
        }

        // Event-Listener für die Radio-Buttons
        optionMMOL.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    FrameGuiPraktikum23.this.blutzuckerwertEinheit.setText("mmol/l");
                    double blutzucker = Double.parseDouble(FrameGuiPraktikum23.this.blutzuckerwertEingabe.getText());
                    FrameGuiPraktikum23.this.blutzuckerwertEingabe.setText(String.valueOf(blutzucker / 18.0));
                }
            }
        });

        optionMG.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    FrameGuiPraktikum23.this.blutzuckerwertEinheit.setText("mg/dl");
                    double blutzucker = Double.parseDouble(FrameGuiPraktikum23.this.blutzuckerwertEingabe.getText());
                    FrameGuiPraktikum23.this.blutzuckerwertEingabe.setText(String.valueOf(blutzucker * 18.0));
                }
            }
        });

        // ButtonGroup für die Radio-Buttons
        ButtonGroup group = new ButtonGroup();
        group.add(optionMMOL);
        group.add(optionMG);

        // Panel füllt die Radio-Buttons hinzu
        panel.add(optionMMOL);
        panel.add(optionMG);

        // Bestätigungs-Button
        JButton bestaetigenButton = new JButton("Bestätigen");
        bestaetigenButton.setForeground(white);
        bestaetigenButton.setBackground(new Color(154, 154, 154));
        bestaetigenButton.setFocusable(false);
        bestaetigenButton.addActionListener(e -> radioFrame.dispose());

        // Hinzufügen der Elemente zum JFrame
        radioFrame.add(panel, BorderLayout.CENTER); // Mittig platzieren
        radioFrame.add(bestaetigenButton, BorderLayout.SOUTH); // Knopf unten platzieren

        radioFrame.setLocationRelativeTo(null); // Fenster mittig auf dem Bildschirm anzeigen
        radioFrame.setVisible(true);
    }


    private void speichereDaten() {
        try {
            // Lade den SQLite JDBC-Treiber
            Class.forName("org.sqlite.JDBC");

            // Eingabewerte aus Formularen holen
            String name = nameEingabe.getText();
            String vorname = vornameEingabe.getText();
            String geburtstag = geburtstagEingabe.getText();
            String datum = zeitstempelDatum.getText();
            String uhrzeit = zeitstempelUhrzeit.getText();
            String blutzucker = blutzuckerwertEingabe.getText();
            String bemerkung = Angaben1.getText();

            // Daten validieren
            if (name.isEmpty() || vorname.isEmpty() || geburtstag.isEmpty() || blutzucker.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Bitte alle Felder ausfüllen!");
                return;
            }

            // Verbindung zur SQLite-Datenbank
            String dbUrl = "jdbc:sqlite:/home/mo/Uni/3Semester/gui_praktikum/PatientenDB.db";
            Connection conn = DriverManager.getConnection(dbUrl);

            // SQL zum Erstellen der Tabelle, falls sie noch nicht existiert
            String createTableSQL = "CREATE TABLE IF NOT EXISTS patienten (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL, " +
                    "vorname TEXT NOT NULL, " +
                    "geburtstag TEXT NOT NULL, " +
                    "datum TEXT NOT NULL, " +
                    "uhrzeit TEXT NOT NULL, " +
                    "blutzucker TEXT NOT NULL, " +
                    "bemerkung TEXT);";

            Statement stmt = conn.createStatement();
            stmt.execute(createTableSQL);  // Tabelle erstellen, falls sie noch nicht existiert

            // SQL zum Einfügen der Daten
            String sql = "INSERT INTO patienten (name, vorname, geburtstag, datum, uhrzeit, blutzucker, bemerkung) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, vorname);
            ps.setString(3, geburtstag);
            ps.setString(4, datum);
            ps.setString(5, uhrzeit);
            ps.setString(6, blutzucker);
            ps.setString(7, bemerkung);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Daten erfolgreich gespeichert!");
            conn.close(); // Verbindung schließen

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Fehler beim Speichern: " + ex.getMessage());
            ex.printStackTrace();  // Optional, um den Stacktrace für Debugging zu sehen
        }



    }

    // Methode zur Erstellung von Kopfzellen
    private PdfPCell createHeaderCell(String text) {
        Font font = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.BLACK);
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
        cell.setPadding(5);
        return cell;
    }

    // Methode zur Erstellung von Standardzellen

    private PdfPCell createStandardCell(String text) {
        Font font = FontFactory.getFont(FontFactory.HELVETICA, 12, BaseColor.BLACK);
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(5);
        return cell;
    }
    // Methode zur Erstellung von farbigen Zellen
    private PdfPCell createColoredCell(String text, BaseColor color) {
        Font font = FontFactory.getFont(FontFactory.HELVETICA, 12, BaseColor.BLACK);
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(color); // Hintergrundfarbe der Zelle
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(5);
        return cell;
    }


    // Main-Methode
    public static void main(String[] args) {
        new FrameGuiPraktikum23();
    }



}
