package raf.graffito.dsw.core;
import raf.graffito.dsw.gui.swing.MainFrame;

public class ApplicationFramework {
    // Buduća polja za model celog projekta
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
