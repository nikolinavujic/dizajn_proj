package raf.graffito.dsw.gui.swing.logger;

import raf.graffito.dsw.gui.swing.message.MessageGenerator;

public class LoggerFactory {

    public Logger kreirajLogger(String tipLogera, MessageGenerator mg) {
        if (tipLogera == null || mg == null) {
            return null;
        }

        return switch (tipLogera.toLowerCase()) {
            case "consolelogger" -> new ConsoleLogger(mg);
            case "filelogger" -> new FileLogger(mg);
            default -> null;
        };
    }
}
