
import com.toedter.calendar.JDateChooser;

import javax.swing.*;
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
    private final JTextField zeitstempelDatum;
    private final JTextField zeitstempelUhrzeit;
    private final JTextField mahlzeitengroesseEingabe;
    private final JTextField medikationEingabe;
    private final JTextField bemerkungenEingabe;
    private final JTextField nameEingabe;
    private final JTextField vornameEingabe;

    private JTextField blutzuckerwertEingabe;
    private JTextField blutzuckerwertEinheit;
    private JTextField vorerkrankungEingabe;

    private JRadioButton optionMMOL = new JRadioButton("mmol/l");
    private JRadioButton optionMG = new JRadioButton("mg/dl");
    private JRadioButton alkNie = new JRadioButton("nie");
    private JRadioButton alkSelten = new JRadioButton( "selten");
    private ButtonGroup alkGroup;

    private JRadioButton alkOft = new JRadioButton("oft");
    private JRadioButton aktivGering = new JRadioButton("gering");
    private JRadioButton aktivModerat = new JRadioButton("moderat");
    private JRadioButton aktivIntensiv = new JRadioButton("intensiv");
    private ButtonGroup aktivitaetGroup;

    private JRadioButton vorerkrankJa = new JRadioButton("Ja");
    private JRadioButton vorerkrankNein = new JRadioButton("Nein");
    private ButtonGroup vorerkrankungenGroup;

    private JDateChooser dateChooser;
    private JButton auswerten;
    private PdfGenerator pdfGenerator;
    private Date currentDateComparable;



    FrameGuiPraktikum23() {

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(600, 600);
        setTitle("Dokumentation der Blutzuckerwerte");

        ImageIcon image = new ImageIcon(("./resources/medical_logo.jpg"));
        setIconImage(image.getImage());
        setLayout(null);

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

        JLabel mahlzeitengroesseText = new JLabel("Mahlzeitengr\u00F6\u00DFe :");
        mahlzeitengroesseText.setForeground(black);
        mahlzeitengroesseText.setBounds(50, 250, 200, 30);
        this.add(mahlzeitengroesseText);

        JLabel medikationText = new JLabel("Medikation :");
        medikationText.setForeground(black);
        medikationText.setBounds(50, 290, 200, 30);
        this.add(medikationText);

        JLabel koerpAktText = new JLabel("K\u00F6rperliche Aktivit\u00E4t :");
        koerpAktText.setForeground(black);
        koerpAktText.setBounds(50, 330, 400, 30);
        this.add(koerpAktText);

        JLabel vorerkrankungText = new JLabel("Vorerkrankungen:");
        vorerkrankungText.setForeground(black);
        vorerkrankungText.setBounds(50, 370, 400, 30);
        this.add(vorerkrankungText);

        JLabel alkoholkonsumText = new JLabel("Alkoholgenuss :");
        alkoholkonsumText.setForeground(black);
        alkoholkonsumText.setBounds(50, 410, 400, 30);
        this.add(alkoholkonsumText);

        JLabel bemerkungenText = new JLabel("Bemerkungen :");
        bemerkungenText.setForeground(black);
        bemerkungenText.setBounds(50, 450, 400, 30);
        this.add(bemerkungenText);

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
                   pdfGenerator = new PdfGenerator(nameEingabe, vornameEingabe, blutzuckerwertEinheit);
                   pdfGenerator.erstellePdf();
                   clearFelder();
               }
            }
        });

        nameEingabe = new JTextField();
        nameEingabe.setBounds(300, 10, 200, 30);
        this.add(nameEingabe);

        vornameEingabe = new JTextField();
        vornameEingabe.setBounds(300, 50, 200, 30);
        this.add(vornameEingabe);

        dateChooser = new JDateChooser();
        dateChooser.setBounds(300, 90, 200, 30);
        dateChooser.setDateFormatString("dd.MM.y");
        this.add(dateChooser);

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
            currentDateComparable = new Date();
            zeitstempelDatum.setText(currentDate);
            zeitstempelUhrzeit.setText(currentTime);
        });
        timer.start();
        this.add(zeitstempelDatum);
        this.add(zeitstempelUhrzeit);

        blutzuckerwertEingabe = new JTextField();
        blutzuckerwertEingabe.setBounds(300, 210, 150, 30);
        this.add(blutzuckerwertEingabe);

        blutzuckerwertEinheit = new JTextField("mmol/l");
        blutzuckerwertEinheit.setBounds(460, 210, 40, 30);
        blutzuckerwertEinheit.setEditable(false);
        blutzuckerwertEinheit.setBorder(null);
        this.add(blutzuckerwertEinheit);

        mahlzeitengroesseEingabe = new JTextField();
        mahlzeitengroesseEingabe.setBounds(300, 250, 200, 30);
        this.add(mahlzeitengroesseEingabe);

        medikationEingabe = new JTextField();
        medikationEingabe.setBounds(300, 290, 200, 30);
        this.add(medikationEingabe);

        aktivGering.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 11));
        aktivModerat.setFocusable(false);
        aktivGering.setFocusable(false);
        aktivIntensiv.setFocusable(false);
        aktivModerat.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 11));
        aktivIntensiv.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 11));
        aktivGering.setBounds(300, 330, 60, 30); // x=50, y=30, Breite=100, Höhe=20
        aktivModerat.setBounds(360, 330, 70, 30); // x=50, y=60
        aktivIntensiv.setBounds(430, 330, 70, 30); // x=50, y=90
        // Gruppiere die Radiobuttons, damit nur einer ausgewählt werden kann
        aktivitaetGroup = new ButtonGroup();
        aktivitaetGroup.add(aktivGering);
        aktivitaetGroup.add(aktivModerat);
        aktivitaetGroup.add(aktivIntensiv);
        // Füge die Radiobuttons dem JFrame hinzu
        this.add(aktivGering);
        this.add(aktivModerat);
        this.add(aktivIntensiv);


        vorerkrankNein.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 11));
        vorerkrankJa.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 11));
        vorerkrankNein.setFocusable(false);
        vorerkrankJa.setFocusable(false);
        vorerkrankNein.setBounds(300, 370, 60, 30);
        vorerkrankJa.setBounds(360,370, 40, 30);
        vorerkrankungenGroup = new ButtonGroup();
        vorerkrankungenGroup.add(vorerkrankNein);
        vorerkrankungenGroup.add(vorerkrankJa);
        this.add(vorerkrankNein);
        this.add(vorerkrankJa);
        vorerkrankungEingabe = new JTextField();
        vorerkrankungEingabe.setBounds(400, 370, 100, 30);
        vorerkrankungEingabe.setVisible(false);
        this.add(vorerkrankungEingabe);
        ActionListener actionListener = e -> {
            JRadioButton source = (JRadioButton) e.getSource();
            // Überprüfe, welcher Radio Button ausgewählt wurde
            if (source == vorerkrankJa){
                vorerkrankungEingabe.setVisible(true);
            }
            if (source == vorerkrankNein){
                vorerkrankungEingabe.setText("");
                vorerkrankungEingabe.setVisible(false);
            }
        };
        // Füge den ActionListener zu den Buttons hinzu
        vorerkrankJa.addActionListener(actionListener);
        vorerkrankNein.addActionListener(actionListener);

        alkNie.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 11));
        alkNie.setFocusable(false);
        alkSelten.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 11));
        alkSelten.setFocusable(false);
        alkOft.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 11));
        alkOft.setFocusable(false);
        alkNie.setBounds(300, 410, 60,30);
        alkSelten.setBounds(360,410,70,30);
        alkOft.setBounds(430, 410, 70, 30);
        alkGroup = new ButtonGroup();
        alkGroup.add(alkNie);
        alkGroup.add(alkSelten);
        alkGroup.add(alkOft);
        this.add(alkNie);
        this.add(alkSelten);
        this.add(alkOft);

        bemerkungenEingabe = new JTextField();
        bemerkungenEingabe.setBounds(300, 450, 200, 30);
        this.add(bemerkungenEingabe);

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
        try (FileOutputStream fos = new FileOutputStream("./resources/einheit.properties")) {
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

        try (FileInputStream fis = new FileInputStream("./resources/einheit.properties")) {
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
            try (FileOutputStream fos = new FileOutputStream("./resources/einheit.properties")) {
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
        dateChooser.setDate(null);
        blutzuckerwertEingabe.setText("");
        mahlzeitengroesseEingabe.setText("");
        medikationEingabe.setText("");
        bemerkungenEingabe.setText("");
        alkGroup.clearSelection();
        aktivitaetGroup.clearSelection();
        vorerkrankungenGroup.clearSelection();
        vorerkrankungEingabe.setText("");
    }


    public void masseinheitRadioButtonWindow() {
        JFrame radioFrame = new JFrame("Maßeinheit Festlegen");
        radioFrame.setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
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
        optionMMOL.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                FrameGuiPraktikum23.this.blutzuckerwertEinheit.setText("mmol/l");
                double blutzucker = Double.parseDouble(FrameGuiPraktikum23.this.blutzuckerwertEingabe.getText());
                FrameGuiPraktikum23.this.blutzuckerwertEingabe.setText(String.valueOf(blutzucker / 18.0));
            }
        });

        optionMG.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                FrameGuiPraktikum23.this.blutzuckerwertEinheit.setText("mg/dl");
                double blutzucker = Double.parseDouble(FrameGuiPraktikum23.this.blutzuckerwertEingabe.getText());
                FrameGuiPraktikum23.this.blutzuckerwertEingabe.setText(String.valueOf(blutzucker * 18.0));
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
            Date selectedGeburtstag = dateChooser.getDate(); // Datum holen
            String datum = (new SimpleDateFormat("YYYY-MM-DD")).format(currentDateComparable);
            String uhrzeit = zeitstempelUhrzeit.getText();
            String blutzucker = blutzuckerwertEingabe.getText();
            String blutzuckerEinheit = blutzuckerwertEinheit.getText();
            String mahlzeitengroesse = mahlzeitengroesseEingabe.getText();
            String medikation = medikationEingabe.getText();
            String bemerkung = bemerkungenEingabe.getText();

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

            // Neue Radio-Button-Werte und Textfeld extrahieren
            String vorerkrankung = "";
            String vorerkrankungDetails = "";
            if (vorerkrankJa.isSelected()) {
                vorerkrankung = "ja";
                vorerkrankungDetails = vorerkrankungEingabe.getText().trim(); // Nur, wenn "Ja" ausgewählt ist
            } else if (vorerkrankNein.isSelected()) {
                vorerkrankung = "nein";
            }

            // Daten validieren
            if (selectedGeburtstag.compareTo(currentDateComparable) > 0){
                JOptionPane.showMessageDialog(this, "Geben Sie ein gültiges Geburtsdatum ein!"); // Ausgabe: Ungültiger Double-Wert
                return -1;
            }
            try {
                blutzucker = String.valueOf(Double.parseDouble(blutzucker));
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Bitte benutzen Sie zulässige Werte für den Blutzuckerwert!"); // Ausgabe: Ungültiger Double-Wert
                return -1;
            }
            if (name.isEmpty() || vorname.isEmpty() || selectedGeburtstag == null || blutzucker.isEmpty() ||
                    alkoholgenuss.isEmpty() || koerperlicheAktivitaet.isEmpty() || vorerkrankung.isEmpty() ||
                    (vorerkrankung.equals("ja") && vorerkrankungDetails.isEmpty())) {
                JOptionPane.showMessageDialog(this, "Bitte alle Felder ausfüllen !");
                return -1;
            }

            SimpleDateFormat formatter = new SimpleDateFormat("dd.MM.y"); // Format definieren
            String geburtstag = formatter.format(selectedGeburtstag);

            // Verbindung zur SQLite-Datenbank
            String dbUrl = "jdbc:sqlite:resources/PatientenDB.db"; // Relativer Pfad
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
                    "vorerkrankung TEXT NOT NULL, " +
                    "vorerkrankung_details TEXT, " + // Neue Spalte für Details
                    "bemerkung TEXT);";

            Statement stmt = conn.createStatement();
            stmt.execute(createTableSQL); // Tabelle erstellen, falls sie noch nicht existiert

            // SQL zum Einfügen der Daten
            String sql = "INSERT INTO patienten (name, vorname, geburtstag, datum, uhrzeit, blutzucker, blutzucker_einheit, " +
                    "mahlzeitengroesse, medikation, alkoholgenuss, koerperliche_aktivitaet, vorerkrankung, vorerkrankung_details, bemerkung) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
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
            ps.setString(12, vorerkrankung);
            ps.setString(13, vorerkrankungDetails);
            ps.setString(14, bemerkung);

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


}

