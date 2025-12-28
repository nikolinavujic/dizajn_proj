package raf.graffito.dsw.model.bridge;

import lombok.Getter;

@Getter

public class WindowModeMediator {
    private WindowMode currentMode;

    public void setMode(WindowMode mode) {
        currentMode = mode;
        if (currentMode != null) currentMode.apply();
    }
}
