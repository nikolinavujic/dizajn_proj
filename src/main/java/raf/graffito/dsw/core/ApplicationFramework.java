package raf.graffito.dsw.core;
import lombok.Getter;
import lombok.Setter;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.gui.swing.logger.Logger;
import raf.graffito.dsw.gui.swing.logger.LoggerFactory;
import raf.graffito.dsw.gui.swing.message.MessageGenerator;
import raf.graffito.dsw.model.repository.GraffRepository;

@Getter
@Setter

public class ApplicationFramework {
    private static ApplicationFramework instance;
    protected GraffRepository graffRepository;
    private MessageGenerator messageGenerator;

    public static ApplicationFramework getInstance() {
        if(instance == null){
            instance = new ApplicationFramework();
        }
        return instance;
    }

    private ApplicationFramework(){
    }

    public void initialize(GraffRepository graffRepository){
        this.graffRepository = graffRepository;
        messageGenerator = new MessageGenerator();
        MainFrame mainFrame = MainFrame.getInstance();
        mainFrame.setMg(messageGenerator);
        LoggerFactory loggerFactory = new LoggerFactory();
        Logger cl = loggerFactory.kreirajLogger("consolelogger", messageGenerator);
        Logger fl = loggerFactory.kreirajLogger("filelogger", messageGenerator);
        messageGenerator.addSubscriber(cl);
        messageGenerator.addSubscriber(fl);
        mainFrame.setVisible(true);
        if(messageGenerator != null) this.messageGenerator.addSubscriber(mainFrame);
    }
}
