package raf.graffito.dsw.controller;

import lombok.Getter;

@Getter

public class ActionManager {
    private ExitAction exitAction;
    private AboutUs aboutUs;
    private NewNodeAction newNodeAction;

    public ActionManager() {
        init();
    }

    public void init(){
        exitAction = new ExitAction();
        aboutUs = new AboutUs();
        newNodeAction = new NewNodeAction();
    }
}
