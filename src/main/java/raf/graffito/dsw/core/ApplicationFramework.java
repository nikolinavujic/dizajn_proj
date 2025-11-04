package raf.graffito.dsw.core;
import lombok.Getter;
import lombok.Setter;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.model.repository.GraffRepository;
import raf.graffito.dsw.gui.swing.logger.Logger;
import raf.graffito.dsw.gui.swing.logger.LoggerFactory;
import raf.graffito.dsw.gui.swing.message.MessageGenerator;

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
        MessageGenerator mg = new MessageGenerator();
        this.messageGenerator = mg;
        MainFrame mainFrame = MainFrame.getInstance();
        mainFrame.setMg(messageGenerator);
        LoggerFactory loggerFactory = new LoggerFactory();
        Logger cl = loggerFactory.kreirajLogger("consolelogger", mg);
        Logger fl = loggerFactory.kreirajLogger("filelogger", mg);
        mg.addSubscriber(cl);
        mg.addSubscriber(fl);
        mainFrame.setVisible(true);
        if(messageGenerator != null) this.messageGenerator.addSubscriber(mainFrame);
    }
}
