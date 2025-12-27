package raf.graffito.dsw.model.bridge;

public abstract class WindowMode {
    protected ScalingImplementor scaler;

    public WindowMode(ScalingImplementor scaler) {
        this.scaler = scaler;
    }

    public abstract void apply();
}
