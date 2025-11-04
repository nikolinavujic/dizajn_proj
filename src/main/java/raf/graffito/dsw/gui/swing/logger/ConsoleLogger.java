package raf.graffito.dsw.gui.swing.logger;

import raf.graffito.dsw.gui.swing.message.MessageGenerator;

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
