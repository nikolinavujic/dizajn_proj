package raf.graffito.dsw.model.decorator;

import lombok.Getter;

@Getter
public class ColorR extends ColorDecorator {

    public ColorR(GraffColor decoratedColor) {
        super(decoratedColor);
    }
}
