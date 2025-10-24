package raf.graffito.dsw.model;

import raf.graffito.dsw.observer.Logger;

public class ConsoleLogger implements Logger {
    private MessageGenerator messageGenerator;
    public ConsoleLogger(){

    }

    @Override
    public void execute() {
        System.out.println(messageGenerator.toString());
    }
}
