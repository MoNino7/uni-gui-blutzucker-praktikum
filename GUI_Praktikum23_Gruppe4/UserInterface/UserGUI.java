import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Time;

public class UserGUI extends JFrame{

    JFrame frame;
    JPanel panel;
    JButton speichern,auswerten;
    JMenuBar menuLeiste;
    JMenu dateiMenu;
    JMenuItem beenden,masseinheitMenu;
    JTextField JTName, JTGeburtstag, JTVorname,JTDatum,JTUhrzeit,JTBlutzuckerwert,JTMahlzeitgroesse,JTMedikation,JTBewegung;
    JLabel LName,LGeburtstag,LVorname,LDatum,LUhrzeit,LBlutzuckerwert,LMahlzeitgroesse,LMedikation,LBewegung,auswahl;

    int masseinheit=2;


    UserGUI(){

        panel = new JPanel();

        menuLeiste = new JMenuBar();
        dateiMenu = new JMenu("Datei");
        beenden= new JMenuItem("Beenden");
        masseinheitMenu= new JMenuItem("Masseinheit festlegen");

        speichern=new JButton("Speichern");
        auswerten=new JButton("Auswerten");

        JTName = new JTextField();
        JTGeburtstag = new JTextField();
        JTVorname = new JTextField();
        JTDatum=new JTextField();
        JTUhrzeit=new JTextField();
        JTBlutzuckerwert= new JTextField();
        JTMahlzeitgroesse= new JTextField();
        JTMedikation= new JTextField();
        JTBewegung=new JTextField();

        LName= new JLabel("Name:");
        LVorname= new JLabel("Vorname:");
        LGeburtstag=new JLabel("Geburtstag:");
        LDatum=new JLabel("Datum:");
        LUhrzeit= new JLabel("Uhrzeit:");
        LBlutzuckerwert= new JLabel("Gemessener Blutzuckerwert:");
        LMahlzeitgroesse= new JLabel("Mahlzeit Groesse:");
        LMedikation= new JLabel("Medikation:");
        LBewegung= new JLabel("Koerperliche Bewegung:");
        auswahl = new JLabel("Ausgewählte Maßeinheit: " + (masseinheit == 1 ? "mmol" : "mg/dL"));

        Dimension textFieldDimension = new Dimension(200, 20);
        setTextFieldSize(JTName, textFieldDimension);
        setTextFieldSize(JTGeburtstag, textFieldDimension);
        setTextFieldSize(JTVorname, textFieldDimension);
        setTextFieldSize(JTDatum, textFieldDimension);
        setTextFieldSize(JTUhrzeit, textFieldDimension);
        setTextFieldSize(JTBlutzuckerwert, textFieldDimension);
        setTextFieldSize(JTMahlzeitgroesse, textFieldDimension);
        setTextFieldSize(JTMedikation, textFieldDimension);
        setTextFieldSize(JTBewegung, textFieldDimension);
          
        frame = new JFrame("Blutzucker-Dokumentation");
        frame.setBounds(100, 100, 600, 600);

        frame.add(panel);
        frame.setJMenuBar(menuLeiste);
        dateiMenu.add(beenden);
        menuLeiste.add(dateiMenu);
        menuLeiste.add(masseinheitMenu);

        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.add(LName);
        panel.add(JTName);
        panel.add(Box.createVerticalStrut(10));

        panel.add(LVorname);
        panel.add(JTVorname);
        panel.add(Box.createVerticalStrut(10));

        panel.add(LGeburtstag);
        panel.add(JTGeburtstag);
        panel.add(Box.createVerticalStrut(10));

        panel.add(LDatum);
        panel.add(JTDatum);
        panel.add(Box.createVerticalStrut(10));

        panel.add(LUhrzeit);
        panel.add(JTUhrzeit);
        panel.add(Box.createVerticalStrut(10));

        panel.add(LMedikation);
        panel.add(JTMedikation);
        panel.add(Box.createVerticalStrut(10));

        panel.add(LBewegung);
        panel.add(JTBewegung);
        panel.add(Box.createVerticalStrut(10));

        panel.add(LBlutzuckerwert);
        panel.add(JTBlutzuckerwert);
        panel.add(Box.createVerticalStrut(10));

        panel.add(LMahlzeitgroesse);
        panel.add(JTMahlzeitgroesse);
        panel.add(Box.createVerticalStrut(10));

        panel.add(auswahl);
        panel.add(Box.createVerticalStrut(10));
        panel.add(Box.createVerticalStrut(10));

        panel.add(speichern);
        panel.add(Box.createVerticalStrut(10));

        panel.add(auswerten);

        panel.setVisible(true);
        frame.setVisible(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        beenden.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);

            }
        });

        masseinheitMenu.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFrame masseinheitFenster = new JFrame("Masseinheit Festlegen");
                masseinheitFenster.setBounds(100, 100, 600, 600);

                JPanel panelEinheit= new JPanel();
                panelEinheit.setLayout(new FlowLayout());

                JRadioButton mgdl = new JRadioButton("mg/dl");
                JRadioButton mmol= new JRadioButton("mmol/l");

                panelEinheit.add(Box.createVerticalStrut(10));

                JButton uebernehmen=new JButton("OK");

                ButtonGroup group = new ButtonGroup();
                group.add(mgdl);
                group.add(mmol);

                panelEinheit.add(mgdl);
                panelEinheit.add(mmol);
                panelEinheit.add(uebernehmen);

                masseinheitFenster.add(panelEinheit);

                masseinheitFenster.setVisible(true);
                panelEinheit.setVisible(true);
                masseinheitFenster.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

                mmol.addActionListener(evt -> masseinheit = 1);
                mgdl.addActionListener(evt -> masseinheit = 2);

                uebernehmen.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        auswahl.setText("Ausgewählte Maßeinheit: " + (masseinheit == 1 ? "mmol" : "mg/dL"));
                        masseinheitFenster.dispose();
                    }
                });
            }
        });
    }
    private void setTextFieldSize(JTextField textField, Dimension dimension) {
        textField.setPreferredSize(dimension);
        textField.setMaximumSize(dimension);
    }
}
