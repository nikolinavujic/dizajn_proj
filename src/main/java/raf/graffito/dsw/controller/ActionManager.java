package raf.graffito.dsw.controller;

import lombok.Getter;

@Getter

public class ActionManager {
    private ExitAction exitAction;
    private AboutUs aboutUs;
    private NewNodeAction newNodeAction;
    private DeleteNodeAction deleteNodeAction;
    private ChangeNameAction changeNameAction;
    private UndoAction undoAction;
    private RedoAction redoAction;
    private SaveAsProjectAction saveAsProjectAction;
    private SaveProjectAction saveProjectAction;
    private LoadProjectAction loadProjectAction;
    private SaveTemplateAction saveTemplateAction;
    private LoadTemplateAction loadTemplateAction;


    public ActionManager() {
        init();
    }

    public void init() {
        exitAction = new ExitAction();
        aboutUs = new AboutUs();
        newNodeAction = new NewNodeAction();
        deleteNodeAction = new DeleteNodeAction();
        changeNameAction = new ChangeNameAction();
        undoAction = new UndoAction();
        redoAction = new RedoAction();
        saveAsProjectAction = new SaveAsProjectAction();
        saveProjectAction = new SaveProjectAction();
        loadProjectAction = new LoadProjectAction();
        saveTemplateAction = new SaveTemplateAction();
        loadTemplateAction = new LoadTemplateAction();
    }
}
