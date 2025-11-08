package raf.graffito.dsw.model.decorator;

import lombok.Getter;

@Getter
public class ColorB extends ColorDecorator {

    public ColorB(GraffColor decoratedColor) {
        super(decoratedColor);
    }
}
