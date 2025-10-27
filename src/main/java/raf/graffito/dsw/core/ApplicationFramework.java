package raf.graffito.dsw.core;
import raf.graffito.dsw.gui.swing.MainFrame;

public class ApplicationFramework {
    private static ApplicationFramework instance;

    public static ApplicationFramework getInstance() {
        if(instance == null){
            instance = new ApplicationFramework();
        }
        return instance;
    }

    private ApplicationFramework(){
        initialize();
    }

    public void initialize(){
        MainFrame mainFrame = MainFrame.getInstance();
        mainFrame.setVisible(true);
    }
}
