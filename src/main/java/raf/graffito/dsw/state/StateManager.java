package raf.graffito.dsw.state;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class StateManager {
    private State currentState;
    private AddState addState;
    private DeleteState deleteState;
    private ResizeState resizeState;
    private RotateState rotateState;
    private SelectState selectState;
    private ZoomState zoomState;

    public StateManager() {
        initStates();
    }

    private void initStates() {
        addState = new AddState();
        deleteState = new DeleteState();
        resizeState = new ResizeState();
        rotateState = new RotateState();
        selectState = new SelectState();
        zoomState = new ZoomState();
        currentState = (State) addState;
    }
}
