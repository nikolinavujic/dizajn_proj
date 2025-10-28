package raf.graffito.dsw.model.logger;

public class LoggerFactory {

    public Logger kreirajLogger(String tipLogera) {
        if(tipLogera==null){
            return null;
        }
        //moze da se zameni obicnim switchom
        return switch (tipLogera.toLowerCase()) {
            case "consolelogger" -> new ConsoleLogger();
            case "filelogger" -> new FileLogger();
            default -> null;
        };
    }
}
