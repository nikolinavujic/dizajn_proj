package raf.graffito.dsw.controller;

import raf.graffito.dsw.gui.swing.MyMenuBar;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class AboutUs extends AbstractGraffAction {

    public AboutUs() {
        putValue(NAME, "About Us");
    }

    @Override
    public Icon loadIcon() {
        return null;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        JDialog dijalog = new JDialog();
        dijalog.setTitle("About Us");
        dijalog.setSize(400, 300);
        dijalog.setLocationRelativeTo(null);
        JPanel glavniPanel = new JPanel();
        glavniPanel.setLayout(new GridLayout(1, 2, 10, 0));
        glavniPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        glavniPanel.setBackground(new Color(100, 83, 148));
        JPanel leviPanel = new JPanel();
        leviPanel.setLayout(new BoxLayout(leviPanel, BoxLayout.Y_AXIS));
        leviPanel.setBorder(BorderFactory.createEmptyBorder(40, 0, 0, 0));
        leviPanel.setBackground(new Color(123, 103, 154));
        ImageIcon icon1 = new ImageIcon("src/main/resources/images/nikolina.jpg");
        Image img1 = icon1.getImage().getScaledInstance(110, 120, Image.SCALE_SMOOTH);
        JLabel slika1 = new JLabel(new ImageIcon(img1));
        JLabel ime1 = new JLabel("Nikolina Vujić");
        JLabel indeks1 = new JLabel("SI20/2024");
        slika1.setAlignmentX(Component.CENTER_ALIGNMENT);
        ime1.setAlignmentX(Component.CENTER_ALIGNMENT);
        indeks1.setAlignmentX(Component.CENTER_ALIGNMENT);
        leviPanel.add(slika1);
        leviPanel.add(Box.createVerticalStrut(5));
        leviPanel.add(ime1);
        leviPanel.add(indeks1);

        JPanel desniPanel = new JPanel();
        desniPanel.setLayout(new BoxLayout(desniPanel, BoxLayout.Y_AXIS));
        desniPanel.setBorder(BorderFactory.createEmptyBorder(40, 0, 0, 0));
        desniPanel.setBackground(new Color(123, 103, 154));
        ImageIcon icon2 = new ImageIcon("src/main/resources/images/ksenija.png");
        Image img2 = icon2.getImage().getScaledInstance(110, 120, Image.SCALE_SMOOTH);
        JLabel slika2 = new JLabel(new ImageIcon(img2));
        JLabel ime2 = new JLabel("Ksenija Takić");
        JLabel indeks2 = new JLabel("SI15/2024");
        slika2.setAlignmentX(Component.CENTER_ALIGNMENT);
        ime2.setAlignmentX(Component.CENTER_ALIGNMENT);
        indeks2.setAlignmentX(Component.CENTER_ALIGNMENT);
        desniPanel.add(slika2);
        desniPanel.add(Box.createVerticalStrut(5));
        desniPanel.add(ime2);
        desniPanel.add(indeks2);

        glavniPanel.add(leviPanel);
        glavniPanel.add(desniPanel);

        dijalog.add(glavniPanel);
        dijalog.setVisible(true);
    }
}
