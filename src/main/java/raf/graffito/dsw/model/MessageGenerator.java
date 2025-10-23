package raf.graffito.dsw.model;
import raf.graffito.dsw.observer.IMessageGenerator;
import raf.graffito.dsw.observer.TipErrora;

import javax.swing.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MessageGenerator implements IMessageGenerator{
    private TipErrora tipErrora;
    private LocalDateTime datumVreme;
    private String content;

    public MessageGenerator(TipErrora tipErrora, String poruka) {
        this.tipErrora = tipErrora;
        this.datumVreme = LocalDateTime.now();
        this.content = content;
        init();
    }
    private void init() {
        JDialog dijalog = new JDialog();
        dijalog.setSize(400, 300);
        dijalog.setLocationRelativeTo(null);
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        String formatiranoVreme = datumVreme.format(format);
        String celaPoruka = String.format("[" + tipErrora + "]" + "["+ formatiranoVreme + "]" + content);
        JOptionPane.showMessageDialog(dijalog, celaPoruka);
    }

   /* @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb = sb.append("[" + tipErrora + "]" + "["+ datumVreme + "]" + poruka);
        return sb.toString();
    }*/
}
