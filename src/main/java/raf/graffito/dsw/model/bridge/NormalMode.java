package raf.graffito.dsw.model.bridge;

import raf.graffito.dsw.gui.swing.view.MainFrame;

public class NormalMode extends WindowMode {

    public NormalMode(ScalingImplementor scaler) {
        super(scaler);
    }

    @Override
    public void apply() {
        scaler.scale(MainFrame.getInstance(), 1.0);
    }
}
