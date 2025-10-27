package raf.graffito.dsw;

import raf.graffito.dsw.core.ApplicationFramework;
import raf.graffito.dsw.model.logger.ConsoleLogger;
import raf.graffito.dsw.model.logger.FileLogger;
import raf.graffito.dsw.model.logger.Logger;
import raf.graffito.dsw.model.logger.LoggerFactory;
import raf.graffito.dsw.model.message.MessageGenerator;
import raf.graffito.dsw.model.message.TipPoruke;

public class AppCore {
    public static void main(String[] args) {
        ApplicationFramework appCore = ApplicationFramework.getInstance();
        /* Kreiramo generator poruka (Publisher)
        MessageGenerator generator = new MessageGenerator();

        // Kreiramo logere (Subscribers)
        Logger consoleLogger = new ConsoleLogger();
        Logger fileLogger = new FileLogger();

        // Pretplatimo ih na generator
        generator.addSubscriber(consoleLogger);
        generator.addSubscriber(fileLogger);

        // Generišemo par test poruka
        generator.generisiPoruku("Sistem se uspešno pokrenuo.", TipPoruke.OBAVESTENJE);
        generator.generisiPoruku("Nedostaje konfiguracioni fajl!", TipPoruke.UPOZORENJE);
        generator.generisiPoruku("Neuspešno čuvanje projekta!", TipPoruke.GRESKA);*/
    }
}