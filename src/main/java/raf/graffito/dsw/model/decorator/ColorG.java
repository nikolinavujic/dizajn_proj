package raf.graffito.dsw.model.decorator;

import lombok.Getter;

@Getter
public class ColorG extends ColorDecorator {

    public ColorG(GraffColor decoratedColor) {
        super(decoratedColor);
    }
}
