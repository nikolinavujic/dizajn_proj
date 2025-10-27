package raf.graffito.dsw.model.logger;

public class LoggerFactory {

    public Logger kreirajLogger(String tipLogera) {
        if (tipLogera.equalsIgnoreCase("consolelogger")) {
            return new ConsoleLogger();
        }
        else if (tipLogera.equalsIgnoreCase("filelogger")){
            return new FileLogger();
        }
        else return null;
    }
}
