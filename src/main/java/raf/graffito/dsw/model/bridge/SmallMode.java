package raf.graffito.dsw.model.bridge;

import raf.graffito.dsw.gui.swing.view.MainFrame;

public class SmallMode extends WindowMode {

    public SmallMode(ScalingImplementor scaler) {
        super(scaler);
    }

    @Override
    public void apply() {
        scaler.scale(MainFrame.getInstance(),0.5);
    }
}
