import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.FontUIResource;
import javax.swing.text.StyleContext;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Locale;

public class myGUI extends JDialog {
    private JTextField tfName;
    private JTextField tfVorname;
    private JTextField tfGeburtstag;
    private JTextField tfDatum;
    private JTextField tfUhrzeit;
    private JTextField tfBlutzuckerwert;
    private JTextField tfMahlzeitg;
    private JTextField tfMedikation;
    private JTextField tfKoerperlicheB;
    private JButton speichernButton;
    private JButton auswertenButton;
    private JLabel lName;
    private JLabel lVorname;
    private JLabel lGeburtstag;
    private JLabel lDatum;
    private JLabel lUhrzeit;
    private JLabel lBlutzuckerwert;
    private JLabel lMahlzeitg;
    private JLabel lMedikation;
    private JLabel lKoerperlicheb;
    private JPanel HauptPanel;
    private JLabel lAktEinheit;
    private String maßeinheit = "mmol/l";

    public myGUI(JFrame parent) {
        super(parent);
        setTitle("Blutzucker wert");
        setContentPane(HauptPanel);
        setMinimumSize(new Dimension(450, 474));
        setModal(true);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JMenuBar menueleiste = new JMenuBar();

        JMenu dateiMenu = new JMenu("Datei");
        JMenuItem beendenMenuItem = new JMenuItem("Beenden");
        beendenMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });


        dateiMenu.add(beendenMenuItem);
        JMenuItem einheitMenuItem = new JMenuItem("Maßeinheit festlegen");
        einheitMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                einheitFestlegen();
            }
        });


        menueleiste.add(dateiMenu);
        menueleiste.add(einheitMenuItem);

        setJMenuBar(menueleiste);
        menueleiste.setVisible(true);


        speichernButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                speichereDaten();
            }
        });

        setVisible(true);
    }

    public static void main(String[] args) {
        // Starten der GUI im Event-Dispatch-Thread
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new myGUI(null);
            }
        });
    }

    private void einheitFestlegen() {
        // Erstelle ein neues benutzerdefiniertes Dialogfenster
        JDialog einheitDialog = new JDialog(this, "Maßeinheit festlegen", true);
        einheitDialog.setLayout(new FlowLayout());
        einheitDialog.setSize(300, 180);
        einheitDialog.setLocationRelativeTo(this);

        // Beschriftung
        JLabel label = new JLabel("Wählen Sie eine Maßeinheit:");
        einheitDialog.add(label);

        // Radio-Buttons für "mg/dl" und "mmol/l"
        JRadioButton radioButtonMmol = new JRadioButton("mmol/l");
        JRadioButton radioButtonMgdL = new JRadioButton("mg/dl");
        radioButtonMmol.setSelected(maßeinheit.equals("mmol/l"));
        radioButtonMgdL.setSelected(maßeinheit.equals("mg/dl"));

        // ButtonGroup zum Gruppieren der Radio-Buttons
        ButtonGroup group = new ButtonGroup();
        group.add(radioButtonMmol);
        group.add(radioButtonMgdL);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(2, 1));
        buttonPanel.add(radioButtonMmol);
        buttonPanel.add(radioButtonMgdL);

        einheitDialog.add(buttonPanel);

        // Bestätigungsbutton
        JButton confirmButton = new JButton("Bestätigen");
        confirmButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Eingabewert prüfen
                String inputText = tfBlutzuckerwert.getText();
                if (inputText.isEmpty()) {
                    JOptionPane.showMessageDialog(einheitDialog, "Bitte geben Sie einen Blutzuckerwert ein.");
                    return;
                }

                double blutzuckerwert;
                try {
                    blutzuckerwert = Double.parseDouble(inputText);
                    if (blutzuckerwert <= 0) {
                        throw new NumberFormatException(); // Ungültiger Wert (nicht positiv)
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(einheitDialog, "Ungültiger Blutzuckerwert! Bitte eine gültige Zahl eingeben.");
                    return;
                }

                // Umrechnung je nach Auswahl der Maßeinheit
                if (radioButtonMmol.isSelected()) {
                    maßeinheit = "mmol/l";
                    blutzuckerwert = mgdlToMmol(blutzuckerwert); // Umrechnung, falls nötig
                    JOptionPane.showMessageDialog(einheitDialog, "Die Maßeinheit wurde auf mmol/l gesetzt. " +
                            "Der Wert wurde umgerechnet: " + blutzuckerwert + " mmol/l.");
                } else if (radioButtonMgdL.isSelected()) {
                    maßeinheit = "mg/dl";
                    blutzuckerwert = mmolToMgdl(blutzuckerwert); // Umrechnung, falls nötig
                    JOptionPane.showMessageDialog(einheitDialog, "Die Maßeinheit wurde auf mg/dl gesetzt. " +
                            "Der Wert wurde umgerechnet: " + blutzuckerwert + " mg/dl.");
                }

                updateLabelMitMaßeinheit();

                einheitDialog.dispose(); // Schließe das Dialogfenster nach der Auswahl
            }
        });
        einheitDialog.add(confirmButton, BorderLayout.SOUTH);

        einheitDialog.setVisible(true); // Zeige das Dialogfenster an
    }

    private void updateLabelMitMaßeinheit() {
        if (lAktEinheit != null) {
            lAktEinheit.setText("Aktuelle Maßeinheit: " + maßeinheit);
        }
    }

    private double mgdlToMmol(double mmol) {
        return mmol * 18.0;
    }

    private double mmolToMgdl(double mgdl) {
        return mgdl / 18.0;
    }

    private void speichereDaten() {
        String name = tfName.getText();
        String vorname = tfVorname.getText();
        String geburtstag = tfGeburtstag.getText();
        String datum = tfDatum.getText();
        String uhrzeit = tfUhrzeit.getText();
        String blutzuckerwert = tfBlutzuckerwert.getText();
        String mahlzeitgroesse = tfMahlzeitg.getText();
        String medikation = tfMedikation.getText();
        String koerperlicheb = tfKoerperlicheB.getText();
        patient = addPatientDB(name, vorname, geburtstag, datum, uhrzeit, blutzuckerwert, mahlzeitgroesse, mahlzeitgroesse, medikation, koerperlicheb);

    }

    public Patient patient;

    private Patient addPatientDB(String name, String vorname, String geburtstag, String datum, String uhrzeit, String blutzuckerwert, String mahlzeitgroesse, String mahlzeitgroesse1, String medikation, String koerperlicheb) {

        Patient patient = null;
        final String DB_URL = "";
        final String USERNAME = "";
        final String PASSWORD = "";

        try {
            Connection conn = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);

            Statement stmt = conn.createStatement();
            String sql = "INSERT INTO patienten(name,vorname,geburtstag,datum,uhrzeit,blutzuckerwert,mahlzeitgroesse,medikation,koerperlicheb)" +
                    "VALUES (?,?,?,?,?,?,?,?,?)";
            PreparedStatement preparedStatement = conn.prepareStatement(sql);
            preparedStatement.setString(1, name);
            preparedStatement.setString(2, vorname);
            preparedStatement.setString(3, geburtstag);
            preparedStatement.setString(4, datum);
            preparedStatement.setString(5, uhrzeit);
            preparedStatement.setString(6, blutzuckerwert);
            preparedStatement.setString(7, mahlzeitgroesse);
            preparedStatement.setString(8, medikation);
            preparedStatement.setString(9, koerperlicheb);


            int reihen = preparedStatement.executeUpdate();
            if (reihen > 0) {
                patient = new Patient();
                patient.name = name;
                patient.vorname = vorname;
                patient.geburtstag = geburtstag;
                patient.uhrzeit = uhrzeit;
                patient.datum = datum;
                patient.blutzuckerwert = blutzuckerwert;
                patient.medikation = medikation;
                patient.mahlzeitgroesse = mahlzeitgroesse;
                patient.koerperlicheb = koerperlicheb;
            }

            stmt.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }


        return patient;
    }

    {
// GUI initializer generated by IntelliJ IDEA GUI Designer
// >>> IMPORTANT!! <<<
// DO NOT EDIT OR ADD ANY CODE HERE!
        $$$setupUI$$$();
    }

    /**
     * Method generated by IntelliJ IDEA GUI Designer
     * >>> IMPORTANT!! <<<
     * DO NOT edit this method OR call it in your code!
     *
     * @noinspection ALL
     */
    private void $$$setupUI$$$() {
        HauptPanel = new JPanel();
        HauptPanel.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(11, 3, new Insets(0, 0, 0, 0), -1, -1));
        HauptPanel.setBackground(new Color(-197121));
        HauptPanel.setBorder(BorderFactory.createTitledBorder(null, "Patienten Dokumentation", TitledBorder.LEFT, TitledBorder.ABOVE_TOP, this.$$$getFont$$$("Fira Code Medium", -1, -1, HauptPanel.getFont()), new Color(-16777216)));
        lName = new JLabel();
        Font lNameFont = this.$$$getFont$$$("Dialog", Font.PLAIN, -1, lName.getFont());
        if (lNameFont != null) lName.setFont(lNameFont);
        lName.setText("Name");
        HauptPanel.add(lName, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        lVorname = new JLabel();
        Font lVornameFont = this.$$$getFont$$$("Dialog", Font.PLAIN, -1, lVorname.getFont());
        if (lVornameFont != null) lVorname.setFont(lVornameFont);
        lVorname.setText("Vorname");
        HauptPanel.add(lVorname, new com.intellij.uiDesigner.core.GridConstraints(1, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        lGeburtstag = new JLabel();
        Font lGeburtstagFont = this.$$$getFont$$$("Dialog", Font.PLAIN, -1, lGeburtstag.getFont());
        if (lGeburtstagFont != null) lGeburtstag.setFont(lGeburtstagFont);
        lGeburtstag.setText("Geburtstag");
        HauptPanel.add(lGeburtstag, new com.intellij.uiDesigner.core.GridConstraints(2, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        lDatum = new JLabel();
        Font lDatumFont = this.$$$getFont$$$("Dialog", Font.PLAIN, -1, lDatum.getFont());
        if (lDatumFont != null) lDatum.setFont(lDatumFont);
        lDatum.setText("Datum");
        HauptPanel.add(lDatum, new com.intellij.uiDesigner.core.GridConstraints(3, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        lUhrzeit = new JLabel();
        Font lUhrzeitFont = this.$$$getFont$$$("Dialog", Font.PLAIN, -1, lUhrzeit.getFont());
        if (lUhrzeitFont != null) lUhrzeit.setFont(lUhrzeitFont);
        lUhrzeit.setText("Uhrzeit");
        HauptPanel.add(lUhrzeit, new com.intellij.uiDesigner.core.GridConstraints(4, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        lBlutzuckerwert = new JLabel();
        Font lBlutzuckerwertFont = this.$$$getFont$$$("Dialog", Font.PLAIN, -1, lBlutzuckerwert.getFont());
        if (lBlutzuckerwertFont != null) lBlutzuckerwert.setFont(lBlutzuckerwertFont);
        lBlutzuckerwert.setText("Gemessenen Blutzuckerwert");
        HauptPanel.add(lBlutzuckerwert, new com.intellij.uiDesigner.core.GridConstraints(5, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        lMahlzeitg = new JLabel();
        Font lMahlzeitgFont = this.$$$getFont$$$("Dialog", Font.PLAIN, -1, lMahlzeitg.getFont());
        if (lMahlzeitgFont != null) lMahlzeitg.setFont(lMahlzeitgFont);
        lMahlzeitg.setText("Mahlzeit Größe");
        HauptPanel.add(lMahlzeitg, new com.intellij.uiDesigner.core.GridConstraints(6, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        lMedikation = new JLabel();
        Font lMedikationFont = this.$$$getFont$$$("Dialog", Font.PLAIN, -1, lMedikation.getFont());
        if (lMedikationFont != null) lMedikation.setFont(lMedikationFont);
        lMedikation.setText("Medikation");
        HauptPanel.add(lMedikation, new com.intellij.uiDesigner.core.GridConstraints(7, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        lKoerperlicheb = new JLabel();
        Font lKoerperlichebFont = this.$$$getFont$$$("Dialog", Font.PLAIN, -1, lKoerperlicheb.getFont());
        if (lKoerperlichebFont != null) lKoerperlicheb.setFont(lKoerperlichebFont);
        lKoerperlicheb.setText("Körperliche Bewegung");
        HauptPanel.add(lKoerperlicheb, new com.intellij.uiDesigner.core.GridConstraints(8, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        tfName = new JTextField();
        Font tfNameFont = this.$$$getFont$$$("DialogInput", -1, -1, tfName.getFont());
        if (tfNameFont != null) tfName.setFont(tfNameFont);
        HauptPanel.add(tfName, new com.intellij.uiDesigner.core.GridConstraints(0, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        tfVorname = new JTextField();
        Font tfVornameFont = this.$$$getFont$$$("DialogInput", -1, -1, tfVorname.getFont());
        if (tfVornameFont != null) tfVorname.setFont(tfVornameFont);
        HauptPanel.add(tfVorname, new com.intellij.uiDesigner.core.GridConstraints(1, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        tfGeburtstag = new JTextField();
        Font tfGeburtstagFont = this.$$$getFont$$$("DialogInput", -1, -1, tfGeburtstag.getFont());
        if (tfGeburtstagFont != null) tfGeburtstag.setFont(tfGeburtstagFont);
        HauptPanel.add(tfGeburtstag, new com.intellij.uiDesigner.core.GridConstraints(2, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        tfDatum = new JTextField();
        Font tfDatumFont = this.$$$getFont$$$("DialogInput", -1, -1, tfDatum.getFont());
        if (tfDatumFont != null) tfDatum.setFont(tfDatumFont);
        HauptPanel.add(tfDatum, new com.intellij.uiDesigner.core.GridConstraints(3, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        tfUhrzeit = new JTextField();
        Font tfUhrzeitFont = this.$$$getFont$$$("DialogInput", -1, -1, tfUhrzeit.getFont());
        if (tfUhrzeitFont != null) tfUhrzeit.setFont(tfUhrzeitFont);
        HauptPanel.add(tfUhrzeit, new com.intellij.uiDesigner.core.GridConstraints(4, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        tfBlutzuckerwert = new JTextField();
        Font tfBlutzuckerwertFont = this.$$$getFont$$$("DialogInput", -1, -1, tfBlutzuckerwert.getFont());
        if (tfBlutzuckerwertFont != null) tfBlutzuckerwert.setFont(tfBlutzuckerwertFont);
        HauptPanel.add(tfBlutzuckerwert, new com.intellij.uiDesigner.core.GridConstraints(5, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        tfMahlzeitg = new JTextField();
        Font tfMahlzeitgFont = this.$$$getFont$$$("DialogInput", -1, -1, tfMahlzeitg.getFont());
        if (tfMahlzeitgFont != null) tfMahlzeitg.setFont(tfMahlzeitgFont);
        HauptPanel.add(tfMahlzeitg, new com.intellij.uiDesigner.core.GridConstraints(6, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        tfMedikation = new JTextField();
        Font tfMedikationFont = this.$$$getFont$$$("DialogInput", -1, -1, tfMedikation.getFont());
        if (tfMedikationFont != null) tfMedikation.setFont(tfMedikationFont);
        HauptPanel.add(tfMedikation, new com.intellij.uiDesigner.core.GridConstraints(7, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        tfKoerperlicheB = new JTextField();
        Font tfKoerperlicheBFont = this.$$$getFont$$$("DialogInput", -1, -1, tfKoerperlicheB.getFont());
        if (tfKoerperlicheBFont != null) tfKoerperlicheB.setFont(tfKoerperlicheBFont);
        tfKoerperlicheB.setText("");
        HauptPanel.add(tfKoerperlicheB, new com.intellij.uiDesigner.core.GridConstraints(8, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        final com.intellij.uiDesigner.core.Spacer spacer1 = new com.intellij.uiDesigner.core.Spacer();
        HauptPanel.add(spacer1, new com.intellij.uiDesigner.core.GridConstraints(10, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, 1, null, null, null, 0, false));
        speichernButton = new JButton();
        speichernButton.setBackground(new Color(-197121));
        Font speichernButtonFont = this.$$$getFont$$$("Bahnschrift", -1, -1, speichernButton.getFont());
        if (speichernButtonFont != null) speichernButton.setFont(speichernButtonFont);
        speichernButton.setText("Speichern");
        HauptPanel.add(speichernButton, new com.intellij.uiDesigner.core.GridConstraints(9, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(100, 30), new Dimension(100, -1), 0, false));
        auswertenButton = new JButton();
        auswertenButton.setBackground(new Color(-1));
        Font auswertenButtonFont = this.$$$getFont$$$("Bahnschrift", -1, -1, auswertenButton.getFont());
        if (auswertenButtonFont != null) auswertenButton.setFont(auswertenButtonFont);
        auswertenButton.setText("Auswerten");
        HauptPanel.add(auswertenButton, new com.intellij.uiDesigner.core.GridConstraints(9, 2, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(100, 30), new Dimension(100, 30), 0, false));
        lAktEinheit = new JLabel();
        Font lAktEinheitFont = this.$$$getFont$$$("DialogInput", -1, 8, lAktEinheit.getFont());
        if (lAktEinheitFont != null) lAktEinheit.setFont(lAktEinheitFont);
        lAktEinheit.setText("Aktuelle Einheit:");
        HauptPanel.add(lAktEinheit, new com.intellij.uiDesigner.core.GridConstraints(5, 2, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
    }

    /**
     * @noinspection ALL
     */
    private Font $$$getFont$$$(String fontName, int style, int size, Font currentFont) {
        if (currentFont == null) return null;
        String resultName;
        if (fontName == null) {
            resultName = currentFont.getName();
        } else {
            Font testFont = new Font(fontName, Font.PLAIN, 10);
            if (testFont.canDisplay('a') && testFont.canDisplay('1')) {
                resultName = fontName;
            } else {
                resultName = currentFont.getName();
            }
        }
        Font font = new Font(resultName, style >= 0 ? style : currentFont.getStyle(), size >= 0 ? size : currentFont.getSize());
        boolean isMac = System.getProperty("os.name", "").toLowerCase(Locale.ENGLISH).startsWith("mac");
        Font fontWithFallback = isMac ? new Font(font.getFamily(), font.getStyle(), font.getSize()) : new StyleContext().getFont(font.getFamily(), font.getStyle(), font.getSize());
        return fontWithFallback instanceof FontUIResource ? fontWithFallback : new FontUIResource(fontWithFallback);
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return HauptPanel;
    }


}

