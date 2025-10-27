package raf.graffito.dsw.model.logger;

import raf.graffito.dsw.model.message.Poruka;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FileLogger implements Logger {

    @Override
    public void update(Poruka poruka) {
        LocalDateTime datumVreme = LocalDateTime.now();
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd.MM.yyyy. HH:mm");
        String timestamp = datumVreme.format(format);
        String message = "[" + poruka.getType() + "]" + "[" + timestamp + "]" + poruka.getContent();
        try(BufferedWriter bw = new BufferedWriter(new FileWriter("src/main/resources/log.txt"))){
            bw.write(message);
            bw.newLine();
        } catch (Exception e) {
            System.out.println("Doslo je do greske pri upisu: " + e.getMessage());;
        }
    }
}
