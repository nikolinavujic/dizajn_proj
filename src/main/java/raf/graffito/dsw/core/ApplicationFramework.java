package raf.graffito.dsw.core;
import lombok.Getter;
import lombok.Setter;
import raf.graffito.dsw.gui.swing.MainFrame;
import raf.graffito.dsw.model.composite.GraffRepository;
import raf.graffito.dsw.model.composite.GraffRepositoryImpl;
import raf.graffito.dsw.model.message.MessageGenerator;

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
        graffRepository = new GraffRepositoryImpl();
        initialize();
    }

    public void initialize(){
        messageGenerator = new MessageGenerator();
        MainFrame mainFrame = MainFrame.getInstance();
        mainFrame.setMg(messageGenerator);
        mainFrame.setVisible(true);
    }
}
