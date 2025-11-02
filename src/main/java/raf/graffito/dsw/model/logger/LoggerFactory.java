package raf.graffito.dsw.model.logger;

import raf.graffito.dsw.model.message.MessageGenerator;

public class LoggerFactory {

    public Logger kreirajLogger(String tipLogera, MessageGenerator mg) {
        if(tipLogera == null || mg == null){
            return null;
        }
        //moze da se zameni obicnim switchom
        return switch (tipLogera.toLowerCase()) {
            case "consolelogger" -> new ConsoleLogger(mg);
            case "filelogger" -> new FileLogger(mg);
            default -> null;
        };
    }
}
