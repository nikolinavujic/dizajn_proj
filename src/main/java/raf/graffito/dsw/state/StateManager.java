package raf.graffito.dsw.state;

import lombok.Getter;
import lombok.Setter;
import raf.graffito.dsw.view.SlideView;
import raf.graffito.dsw.prototype.ElementItem;

@Getter
@Setter
public class StateManager {
    private State currentState;
    private AddState addState;
    private SelectState selectState;
    private ResizeState resizeState;
    private RotateState rotateState;
    private MoveState moveState;
    private ZoomState zoomState;
    private DeleteState deleteState;
    private DuplicateState duplicateState;

    private String addMode = "image";

    public StateManager() {
        initStates();
    }

    private void initStates() {
        addState = new AddState();
        selectState = new SelectState();
        resizeState = new ResizeState(); // target se postavlja kasnije
        rotateState = new RotateState();
        moveState = new MoveState();
        zoomState = new ZoomState();
        deleteState = new DeleteState();
        duplicateState = new DuplicateState();
        currentState = addState;
    }

    public void setCurrentState(State newState, SlideView sv) {
        if (currentState != null) currentState.onExit(sv);
        currentState = newState;
        if (currentState != null) currentState.onEnter(sv);
    }

    public void setModeByName(String mode, SlideView sv) {
        switch (mode.toLowerCase()) {
            case "add" -> setCurrentState(addState, sv);
            case "select" -> setCurrentState(selectState, sv);
            case "resize" -> setCurrentState(resizeState, sv);
            case "rotate" -> setCurrentState(rotateState, sv);
            case "move" -> setCurrentState(moveState, sv);
            case "zoom" -> setCurrentState(zoomState, sv);
            case "delete" -> setCurrentState(deleteState, sv);
            case "duplicate" -> setCurrentState(duplicateState, sv);
            default -> setCurrentState(selectState, sv);
        }
    }
}
