package raf.graffito.dsw.model.logger;

import raf.graffito.dsw.model.message.Poruka;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ConsoleLogger implements Logger {

    @Override
    public void update(Poruka poruka) {
        LocalDateTime datumVreme = LocalDateTime.now();
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd.MM.yyyy. HH:mm");
        String timestamp = datumVreme.format(format);
        System.out.println("[" + poruka.getType() + "]" + "[" + timestamp + "]" + poruka.getContent());
    }

}
