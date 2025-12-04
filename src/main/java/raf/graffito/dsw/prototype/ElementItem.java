package raf.graffito.dsw.prototype;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter

public abstract class ElementItem implements Prototype {
    private String type;
    private int x, y, width, height;
    private double rotation = 0;
    private boolean isSelected = false;

    public ElementItem(int x, int y, int width, int height, String type) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.type = type;
        System.out.println(String.format("Kreiran novi %s na poziciiji, na poziciji (%d %d)", type, x, y));
    }
    @Override
    public abstract Prototype clone();
}
