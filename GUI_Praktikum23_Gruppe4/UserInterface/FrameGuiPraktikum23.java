import javax.swing.*;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.Date;

import static java.awt.Color.*;

public class FrameGuiPraktikum23 extends JFrame {
    private JTextField blutzuckerwertEingabe;
    private JTextField blutzuckerwertEinheit;
    private JButton auswerten;

    FrameGuiPraktikum23() {

        this.setDefaultCloseOperation(3);
        this.setSize(600, 500);
        this.setTitle("Dokumentation der Blutzuckerwerte");

        ImageIcon image = new ImageIcon("medical_logo.jpg");
        this.setIconImage(image.getImage());
        this.getContentPane().setBackground(new Color(255, 255, 255));
        this.setResizable(false);
        this.setLayout((LayoutManager)null);

        JLabel nameText = new JLabel("Name:");
        nameText.setForeground(Color.black);
        nameText.setBounds(50, 10, 200, 30);
        this.add(nameText);

        JLabel vornameText = new JLabel("Vorname :");
        vornameText.setForeground(Color.black);
        vornameText.setBounds(50, 50, 200, 30);
        this.add(vornameText);

        JLabel geburtstagText = new JLabel("Geburtstag :");
        geburtstagText.setForeground(Color.black);
        geburtstagText.setBounds(50, 90, 200, 30);
        this.add(geburtstagText);

        JLabel zeitstempelDatumText = new JLabel("Datum :");
        zeitstempelDatumText.setForeground(Color.black);
        zeitstempelDatumText.setBounds(50, 130, 200, 30);
        this.add(zeitstempelDatumText);

        JLabel zeitstempelUhrzeitText = new JLabel("Uhrzeit :");
        zeitstempelUhrzeitText.setForeground(Color.black);
        zeitstempelUhrzeitText.setBounds(50, 170, 200, 30);
        this.add(zeitstempelUhrzeitText);

        JLabel blutzuckerwertText = new JLabel("Blutzuckerwert :");
        blutzuckerwertText.setForeground(Color.black);
        blutzuckerwertText.setBounds(50, 210, 200, 30);
        this.add(blutzuckerwertText);

        JLabel mahlzeitengroesseText = new JLabel("Mahlzeitengröße :");
        mahlzeitengroesseText.setForeground(Color.black);
        mahlzeitengroesseText.setBounds(50, 250, 200, 30);
        this.add(mahlzeitengroesseText);

        JLabel medikationText = new JLabel("Medikation :");
        medikationText.setForeground(Color.black);
        medikationText.setBounds(50, 290, 200, 30);
        this.add(medikationText);

        JLabel Angaben = new JLabel("Bemerkungen :");
        Angaben.setForeground(Color.black);
        Angaben.setBounds(50, 330, 400, 30);
        this.add(Angaben);

        this.auswerten = new JButton("Auswerten");
        this.auswerten.setForeground(Color.black);
        this.auswerten.setBounds(50, 370, 400, 30);
        this.add(this.auswerten);

        JTextField nameEingabe = new JTextField();
        nameEingabe.setBounds(300, 10, 200, 30);
        this.add(nameEingabe);

        JTextField vornameEingabe = new JTextField();
        vornameEingabe.setBounds(300, 50, 200, 30);
        //vornameEingabe.setBorder(null);
        this.add(vornameEingabe);

        JTextField geburtstagEingabe = new JTextField();
        geburtstagEingabe.setBounds(300, 90, 200, 30);
        this.add(geburtstagEingabe);

        JTextField zeitstempelDatum = new JTextField();
        zeitstempelDatum.setBounds(300, 130, 200, 30);
        zeitstempelDatum.setBackground(white);
        zeitstempelDatum.setBorder(null);
        zeitstempelDatum.setEditable(false);

        JTextField zeitstempelUhrzeit = new JTextField();
        zeitstempelUhrzeit.setBounds(300, 170, 200, 30);
        zeitstempelUhrzeit.setBackground(white);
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

        this.blutzuckerwertEingabe = new JTextField();
        this.blutzuckerwertEingabe.setBounds(300, 210, 150, 30);
        this.add(this.blutzuckerwertEingabe);

        this.blutzuckerwertEinheit = new JTextField("mmol/l");
        this.blutzuckerwertEinheit.setBounds(450, 210, 50, 30);
        this.blutzuckerwertEinheit.setEditable(false);
        this.blutzuckerwertEinheit.setBackground(white);
        this.blutzuckerwertEinheit.setBorder(null);
        this.add(this.blutzuckerwertEinheit);

        JTextField mahlzeitengroesseEingabe = new JTextField();
        mahlzeitengroesseEingabe.setBounds(300, 250, 200, 30);
        this.add(mahlzeitengroesseEingabe);

        JTextField medikationEingabe = new JTextField();
        medikationEingabe.setBounds(300, 290, 200, 30);
        this.add(medikationEingabe);

        JTextField Angaben1 = new JTextField();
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
        this.setVisible(true);
    }

    public void masseinheitRadioButtonWindow() {
        JFrame radioFrame = new JFrame("RadioButton Auswahl");
        radioFrame.setDefaultCloseOperation(2);
        radioFrame.setSize(300, 200);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, 1));

        JRadioButton optionMMOL = new JRadioButton("mmol/l");
        JRadioButton optionMG = new JRadioButton("mg/dl");

        optionMMOL.setSelected(true);

        optionMMOL.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == 1) {
                    FrameGuiPraktikum23.this.blutzuckerwertEinheit.setText("mmol/l");
                    double blutzucker = Double.parseDouble(FrameGuiPraktikum23.this.blutzuckerwertEingabe.getText());
                    FrameGuiPraktikum23.this.blutzuckerwertEingabe.setText(String.valueOf(blutzucker / 18.0));
                }

            }
        });

        optionMG.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == 1) {
                    FrameGuiPraktikum23.this.blutzuckerwertEinheit.setText("mg/dl");
                    double blutzucker = Double.parseDouble(FrameGuiPraktikum23.this.blutzuckerwertEingabe.getText());
                    FrameGuiPraktikum23.this.blutzuckerwertEingabe.setText(String.valueOf(blutzucker * 18.0));
                }

            }
        });

        ButtonGroup group = new ButtonGroup();

        group.add(optionMMOL);
        group.add(optionMG);
        panel.add(optionMMOL);
        panel.add(optionMG);
        radioFrame.add(panel);
        radioFrame.setVisible(true);
    }
}
