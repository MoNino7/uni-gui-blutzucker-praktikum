import javax.swing.*;

import java.awt.*;

public class UserGUI extends JFrame{

    JFrame frame;
    JPanel Panel;
    JButton button;

    JTextField JTName, JTGeburtstag, JTVorname,JTDatum,JTUhrzeit,JTBlutzuckerwert,JTMahlzeitgroesse,JTMedikation,JTBewegung;
    JLabel LName,LGeburtstag,LVorname,LDatum,LUhrzeit,LBlutzuckerwert,LMahlzeitgroesse,LMedikation,LBewegung;


    UserGUI(){

        Panel= new JPanel();

        button=new JButton();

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
        LMedikation= new JLabel("Medikation");
        LBewegung= new JLabel("Koerperliche Bewegung");



        frame = new JFrame("Blutzucker-Dokumentation");
        frame.setBounds(100, 100, 600, 600);

        frame.add(Panel);
        Panel.setLayout(new GridLayout(10,2));

        Panel.add(LName);
        Panel.add(JTName);

        Panel.add(LVorname);
        Panel.add(JTVorname);

        Panel.add(LGeburtstag);
        Panel.add(JTGeburtstag);

        Panel.add(LDatum);
        Panel.add(JTDatum);

        Panel.add(LUhrzeit);
        Panel.add(JTUhrzeit);

        Panel.add(LMedikation);
        Panel.add(JTMedikation);

        Panel.add(LBewegung);
        Panel.add(JTBewegung);

        Panel.add(LBlutzuckerwert);
        Panel.add(JTBlutzuckerwert);

        Panel.add(LMahlzeitgroesse);
        Panel.add(JTMahlzeitgroesse);


        Panel.setVisible(true);
        frame.setVisible(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

}
