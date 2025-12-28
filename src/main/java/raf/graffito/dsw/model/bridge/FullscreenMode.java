package raf.graffito.dsw.model.bridge;

import raf.graffito.dsw.gui.swing.view.MainFrame;

public class FullscreenMode extends WindowMode {
    public FullscreenMode(ScalingImplementor scaler) {
        super(scaler);
    }

    @Override
    public void apply() {
        scaler.scale(MainFrame.getInstance(), 1.5);
    }
}
