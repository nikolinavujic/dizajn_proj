package raf.graffito.dsw.model;

import raf.graffito.dsw.observer.Logger;

import java.io.BufferedWriter;
import java.io.FileWriter;

public class FileLogger implements Logger {

    @Override
    public void execute() {
        /*try{
            MessageGenerator messageGenerator = new MessageGenerator();
            FileWriter fileWriter = new FileWriter("log.txt");
            BufferedWriter bufferedWriter = new BufferedWriter(fileWriter);
            bufferedWriter.write(messageGenerator.toString());
            bufferedWriter.newLine();
            bufferedWriter.close();
            fileWriter.close();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }*/
    }
}
