import com.itextpdf.text.*;
import com.itextpdf.text.Font;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Properties;

import static java.awt.Color.*;

public class FrameGuiPraktikum23 extends JFrame {

    // Globale Variablen
    private final JTextField geburtstagEingabe;
    private final JTextField zeitstempelDatum;
    private final JTextField zeitstempelUhrzeit;
    private final JTextField mahlzeitengroesseEingabe;
    private final JTextField medikationEingabe;
    private final JTextField Angaben1;
    private final JTextField nameEingabe;
    private final JTextField vornameEingabe;

    private JTextField blutzuckerwertEingabe;
    private JTextField blutzuckerwertEinheit;
    private JTextField vorerkrankungEingabe;


    private JRadioButton optionMMOL = new JRadioButton("mmol/l");
    private JRadioButton optionMG = new JRadioButton("mg/dl");
    private JRadioButton alkNie = new JRadioButton("nie");
    private JRadioButton alkSelten = new JRadioButton( "selten");
    private JRadioButton alkOft = new JRadioButton("oft");
    private JRadioButton aktivGering = new JRadioButton("gering");
    private JRadioButton aktivModerat = new JRadioButton("moderat");
    private JRadioButton aktivIntensiv = new JRadioButton("intensiv");
    private JRadioButton vorerkrankJa = new JRadioButton("Ja");
    private JRadioButton vorerkrankNein = new JRadioButton("Nein");

    private JButton auswerten;


    FrameGuiPraktikum23() {

        setDefaultCloseOperation(3);
        setSize(600, 600);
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

        JLabel koerpAkt = new JLabel("K\u00F6rperliche Aktivit\u00E4t :");
        koerpAkt.setForeground(black);
        koerpAkt.setBounds(50, 330, 400, 30);
        this.add(koerpAkt);

        JLabel vorerkrankung = new JLabel("Vorerkrankungen:");
        vorerkrankung.setForeground(black);
        vorerkrankung.setBounds(50, 370, 400, 30);
        this.add(vorerkrankung);

        JLabel alkoholkonsum = new JLabel("Alkoholgenuss :");
        alkoholkonsum.setForeground(black);
        alkoholkonsum.setBounds(50, 410, 400, 30);
        this.add(alkoholkonsum);

        JLabel Angaben = new JLabel("Bemerkungen :");
        Angaben.setForeground(black);
        Angaben.setBounds(50, 450, 400, 30);
        this.add(Angaben);

        auswerten = new JButton("Auswerten");
        auswerten.setForeground(white);
        auswerten.setBackground(new Color(154, 154, 154));
        auswerten.setBounds(300, 500, 200, 30);
        auswerten.setFocusable(false);
        add(this.auswerten);
        auswerten.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
               if( speichereDaten()==0) {
                   if(PdfErstellen()==0){
                       clearFelder();
                   }
               }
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

        aktivGering.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 11));
        aktivModerat.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 11));
        aktivIntensiv.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 11));
        aktivGering.setBounds(300, 330, 60, 30); // x=50, y=30, Breite=100, Höhe=20
        aktivModerat.setBounds(360, 330, 70, 30); // x=50, y=60
        aktivIntensiv.setBounds(430, 330, 70, 30); // x=50, y=90
        // Gruppiere die Radio Buttons, damit nur einer ausgewählt werden kann
        ButtonGroup group = new ButtonGroup();
        group.add(aktivGering);
        group.add(aktivModerat);
        group.add(aktivIntensiv);
        // Füge die Radio Buttons dem JFrame hinzu
        this.add(aktivGering);
        this.add(aktivModerat);
        this.add(aktivIntensiv);


        vorerkrankNein.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 11));
        vorerkrankJa.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 11));
        vorerkrankNein.setBounds(300, 370, 60, 30);
        vorerkrankJa.setBounds(360,370, 40, 30);
        ButtonGroup vorerkrankungen = new ButtonGroup();
        vorerkrankungen.add(vorerkrankNein);
        vorerkrankungen.add(vorerkrankJa);
        this.add(vorerkrankNein);
        this.add(vorerkrankJa);
        vorerkrankungEingabe = new JTextField();
        vorerkrankungEingabe.setBounds(400, 370, 100, 30);
        vorerkrankungEingabe.setVisible(false);
        this.add(vorerkrankungEingabe);
        ActionListener actionListener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JRadioButton source = (JRadioButton) e.getSource();
                // Überprüfe, welcher Radio Button ausgewählt wurde
                if (source == vorerkrankJa){
                    vorerkrankungEingabe.setVisible(true);
                }
                if (source == vorerkrankNein){
                    vorerkrankungEingabe.setText("");
                    vorerkrankungEingabe.setVisible(false);
                }
            }
        };
        // Füge den ActionListener zu den Buttons hinzu
        vorerkrankJa.addActionListener(actionListener);
        vorerkrankNein.addActionListener(actionListener);

        alkNie.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 11));
        alkSelten.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 11));
        alkOft.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 11));
        alkNie.setBounds(300, 410, 60,30);
        alkSelten.setBounds(360,410,70,30);
        alkOft.setBounds(430, 410, 70, 30);
        ButtonGroup alkGroup = new ButtonGroup();
        alkGroup.add(alkNie);
        alkGroup.add(alkSelten);
        alkGroup.add(alkOft);
        this.add(alkNie);
        this.add(alkSelten);
        this.add(alkOft);

        Angaben1 = new JTextField();
        Angaben1.setBounds(300, 450, 200, 30);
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
            speicherEinheit();
            System.exit(0);
        });

        masseinheitMenu.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                FrameGuiPraktikum23.this.masseinheitRadioButtonWindow();
            }
        });

        ladeEinheit();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                speicherEinheit();
                System.exit(0);
            }
        });

        this.setLocationRelativeTo(null);
        this.setVisible(true);
    }




    private void speicherEinheit() {
        // Erstellen eines Properties-Objekts
        Properties properties = new Properties();
        String einheit = blutzuckerwertEinheit.getText();

        // Validierung der Einheit
        if (einheit == null || einheit.isEmpty() || (!einheit.equals("mmol/l") && !einheit.equals("mg/dl"))) {
            System.err.println("Ungültige Einheit. Speichern abgebrochen.");
            return;
        }

        properties.setProperty("blutzuckerEinheit", einheit);

        // Speichern der Einheit in der Datei
        try (FileOutputStream fos = new FileOutputStream("einheit.properties")) {
            properties.store(fos, "Blutzucker Einheiten");
            System.out.println("Einheit erfolgreich gespeichert: " + einheit);
        } catch (IOException e) {
            System.err.println("Fehler beim Speichern der Einheit: " + e.getMessage());
        }
    }

    public void ladeEinheit() {
        // Erstellen eines Properties-Objekts
        Properties properties = new Properties();
        String standardEinheit = "mmol/l";

        try (FileInputStream fis = new FileInputStream("einheit.properties")) {
            properties.load(fis);

            // Die gespeicherte Einheit abrufen
            String gespeicherteEinheit = properties.getProperty("blutzuckerEinheit", standardEinheit).trim();

            // Validierung der geladenen Einheit
            if (!gespeicherteEinheit.equals("mmol/l") && !gespeicherteEinheit.equals("mg/dl")) {
                System.err.println("Ungültige gespeicherte Einheit. Standardwert wird gesetzt.");
                gespeicherteEinheit = standardEinheit;
            }

            // Die Textfeld-Einheit und den RadioButton setzen
            blutzuckerwertEinheit.setText(gespeicherteEinheit);
            if (gespeicherteEinheit.equals("mmol/l")) {
                optionMMOL.setSelected(true);
            } else {
                optionMG.setSelected(true);
            }

            System.out.println("Einheit erfolgreich geladen: " + gespeicherteEinheit);

        } catch (FileNotFoundException e) {
            System.err.println("Die Datei 'einheit.properties' wurde nicht gefunden. Sie wird neu erstellt mit Standardwert.");

            // Standardwert setzen
            blutzuckerwertEinheit.setText(standardEinheit);
            optionMMOL.setSelected(true);

            // Neue Datei erstellen und Standardwert speichern
            properties.setProperty("blutzuckerEinheit", standardEinheit);
            try (FileOutputStream fos = new FileOutputStream("einheit.properties")) {
                properties.store(fos, "Blutzucker Einheiten");
                System.out.println("Neue Datei 'einheit.properties' wurde erstellt mit Standardwert: " + standardEinheit);
            } catch (IOException ioException) {
                System.err.println("Fehler beim Erstellen der Datei: " + ioException.getMessage());
            }

        } catch (IOException e) {
            System.err.println("Fehler beim Laden der Einheit: " + e.getMessage());
        }
    }


    private void clearFelder() {
        nameEingabe.setText("");
        vornameEingabe.setText("");
        geburtstagEingabe.setText("");
        blutzuckerwertEingabe.setText("");
        mahlzeitengroesseEingabe.setText("");
        medikationEingabe.setText("");
        Angaben1.setText("");
    }


    private int PdfErstellen() {
        try {
            // Verbindung zur SQLite-Datenbank herstellen
            String dbUrl = "jdbc:sqlite:/home/mo/Uni/3Semester/gui_praktikum/PatientenDB.db";
            Connection conn = DriverManager.getConnection(dbUrl);

            // Eingabewerte holen
            String name = nameEingabe.getText().trim();
            String vorname = vornameEingabe.getText().trim();

            // Daten validieren
            if (name.isEmpty() || vorname.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Bitte Name und Vorname eingeben, um die PDF zu erstellen.");
                return -1;
            }

            // SQL-Abfrage für den Geburtstag des Patienten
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

            // SQL-Abfrage für die Blutzuckerwerte
            String sql = "SELECT datum, uhrzeit, blutzucker FROM patienten " +
                    "WHERE name = ? AND vorname = ? AND datum >= date('now', '-31 days') ORDER BY datum, uhrzeit";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setString(2, vorname);
            ResultSet rs = stmt.executeQuery();

            // JTable-Model initialisieren
            DefaultTableModel model = new DefaultTableModel(new String[]{"Datum", "Uhrzeit", "Blutzucker"}, 0);

            while (rs.next()) {
                String datum = rs.getString("datum");
                String uhrzeit = rs.getString("uhrzeit");
                String blutzucker = rs.getString("blutzucker");

                model.addRow(new Object[]{datum, uhrzeit, blutzucker});
            }

            // Prüfen, ob Daten für diesen Patienten vorhanden sind
            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(null, "Keine Einträge für den Patienten " + name + " " + vorname + " gefunden.");
                conn.close();
                return -1;
            }

            // PDF-Erstellung
            String pdfPath = "/home/mo/Uni/3Semester/gui_praktikum/BlutzuckerWert_" + name + "_" + vorname + ".pdf";
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(pdfPath));
            document.open();

            // Patienteninformationen hinzufügen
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
                String blutzucker = model.getValueAt(i, 2).toString();

                // Blutzuckerwert analysieren und Zellenfarbe bestimmen
                Double BZ = null;
                try {
                    BZ = (Double) Double.parseDouble(blutzucker);
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(null, "Fehler beim Parsen des Blutzuckerwertes: " + blutzucker, "Fehler", JOptionPane.ERROR_MESSAGE);
                    continue;
                }

                String blutzuckerwertEinheitAkt = blutzuckerwertEinheit.getText();
                BaseColor cellColor = null;
                switch (blutzuckerwertEinheitAkt) {
                    case "mmol/l":
                        if (BZ < 3.9) cellColor = BaseColor.RED;
                        else if (BZ >= 5 && BZ <= 6.9) cellColor = BaseColor.GREEN;
                        else if (BZ > 8.8) cellColor = BaseColor.YELLOW;
                        break;
                    case "mg/dl":
                        if (BZ < 70) cellColor = BaseColor.RED;
                        else if (BZ >= 90 && BZ <= 125) cellColor = BaseColor.GREEN;
                        else if (BZ > 160) cellColor = BaseColor.YELLOW;
                        break;
                    default:
                        cellColor = BaseColor.GRAY;
                        break;
                }

                pdfTable.addCell(createStandardCell(datum));
                pdfTable.addCell(createStandardCell(uhrzeit));
                pdfTable.addCell(createColoredCell(String.valueOf(blutzucker), cellColor));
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


    private int speichereDaten() {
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
            String blutzuckerEinheit = blutzuckerwertEinheit.getText();
            String mahlzeitengroesse = mahlzeitengroesseEingabe.getText();
            String medikation = medikationEingabe.getText();
            String bemerkung = Angaben1.getText();

            // Radio-Button-Werte extrahieren
            String alkoholgenuss = "";
            if (alkNie.isSelected()) {
                alkoholgenuss = "nie";
            } else if (alkSelten.isSelected()) {
                alkoholgenuss = "selten";
            } else if (alkOft.isSelected()) {
                alkoholgenuss = "oft";
            }

            String koerperlicheAktivitaet = "";
            if (aktivGering.isSelected()) {
                koerperlicheAktivitaet = "gering";
            } else if (aktivModerat.isSelected()) {
                koerperlicheAktivitaet = "moderat";
            } else if (aktivIntensiv.isSelected()) {
                koerperlicheAktivitaet = "intensiv";
            }

            // Daten validieren
            if (name.isEmpty() || vorname.isEmpty() || geburtstag.isEmpty() || blutzucker.isEmpty() ||
                    alkoholgenuss.isEmpty() || koerperlicheAktivitaet.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Bitte alle Felder ausfüllen !");
                return -1;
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
                    "blutzucker_einheit TEXT NOT NULL, " +
                    "mahlzeitengroesse TEXT NOT NULL, " +
                    "medikation TEXT NOT NULL, " +
                    "alkoholgenuss TEXT NOT NULL, " +
                    "koerperliche_aktivitaet TEXT, " +
                    "bemerkung TEXT);";

            Statement stmt = conn.createStatement();
            stmt.execute(createTableSQL); // Tabelle erstellen, falls sie noch nicht existiert

            // SQL zum Einfügen der Daten
            String sql = "INSERT INTO patienten (name, vorname, geburtstag, datum, uhrzeit, blutzucker, blutzucker_einheit, " +
                    "mahlzeitengroesse, medikation, alkoholgenuss, koerperliche_aktivitaet, bemerkung) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, vorname);
            ps.setString(3, geburtstag);
            ps.setString(4, datum);
            ps.setString(5, uhrzeit);
            ps.setString(6, blutzucker);
            ps.setString(7, blutzuckerEinheit);
            ps.setString(8, mahlzeitengroesse);
            ps.setString(9, medikation);
            ps.setString(10, alkoholgenuss);
            ps.setString(11, koerperlicheAktivitaet);
            ps.setString(12, bemerkung);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Daten erfolgreich gespeichert!");
            conn.close(); // Verbindung schließen
            return 0;

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Fehler beim Speichern: " + ex.getMessage());
            ex.printStackTrace(); // Optional, um den Stacktrace für Debugging zu sehen
            return -1;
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
