package raf.graffito.dsw.model.bridge;

import raf.graffito.dsw.gui.swing.view.MainFrame;

public abstract class WindowMode {
    protected ScalingImplementor scaler;

    public WindowMode(ScalingImplementor scaler) {
        this.scaler = scaler;
    }

    public abstract void apply();
}
