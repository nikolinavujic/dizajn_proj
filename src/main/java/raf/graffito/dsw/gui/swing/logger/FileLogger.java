package raf.graffito.dsw.gui.swing.logger;

import raf.graffito.dsw.gui.swing.message.MessageGenerator;

import java.io.BufferedWriter;
import java.io.FileWriter;

public class FileLogger implements Logger {
    private final MessageGenerator mg;

    public FileLogger(MessageGenerator mg) {
        this.mg = mg;
        mg.addSubscriber(this);
    }

    @Override
    public void updateState() {
        String msg = "[" + mg.getType() + "]" + "[" + mg.getTimestamp() + "]" + mg.getContent();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("src/main/resources/log.txt", true))) {
            bw.write(msg);
            bw.newLine();
        } catch (Exception e) {
            System.out.println("Doslo je do greske pri upisu: " + e.getMessage());
            ;
        }
    }
}
