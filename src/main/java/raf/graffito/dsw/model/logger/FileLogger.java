package raf.graffito.dsw.model.logger;

import raf.graffito.dsw.model.message.MessageGenerator;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FileLogger implements Logger {
    private final MessageGenerator mg;

    public FileLogger(MessageGenerator mg) {
        this.mg = mg;
        mg.addSubscriber(this);
    }

    @Override
    public void updateState() {
        String msg = "[" + mg.getType() + "]" + "[" + mg.getTimestamp() + "]" + mg.getContent();
        try(BufferedWriter bw = new BufferedWriter(new FileWriter("src/main/resources/log.txt"))){
            bw.write(msg);
            bw.newLine();
        } catch (Exception e) {
            System.out.println("Doslo je do greske pri upisu: " + e.getMessage());;
        }
    }
}
