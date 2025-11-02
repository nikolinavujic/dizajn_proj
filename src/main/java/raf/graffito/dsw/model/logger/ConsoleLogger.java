package raf.graffito.dsw.model.logger;

import raf.graffito.dsw.model.message.MessageGenerator;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ConsoleLogger implements Logger {
    private final MessageGenerator mg;

    public ConsoleLogger(MessageGenerator mg) {
        this.mg = mg;
        mg.addSubscriber(this);
    }

    @Override
    public void updateState() {
        System.out.println("[" + mg.getType() + "]" + "[" + mg.getTimestamp() + "]" + mg.getContent());
    }

}
