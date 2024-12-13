import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;

public class newGui extends JDialog {
    private JPanel HauptPanel;
    private JTextField tfMedikation;
    private JTextField tfVorname;
    private JTextField tfName;
    private JTextField tfMahlzeitg;
    private JTextField tfBlutzuckerwert;
    private JTextField tfUhrzeit;
    private JTextField tfDatum;
    private JTextField tfGeburtstag;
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
    private JLabel lAktEinheit;
    private String maßeinheit = "mmol/l";

    public newGui(JFrame parent){
        super(parent);
        setTitle("Blutzucker wert");
        setContentPane(HauptPanel);
        setMinimumSize(new Dimension(450, 474));
        setModal(true);
        setLocationRelativeTo(parent);
        setVisible(true);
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
                new newGui(null);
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

}
