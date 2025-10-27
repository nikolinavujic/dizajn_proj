package raf.graffito.dsw.model.message;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class Poruka {
    private String content;
    private TipPoruke type;

    public Poruka(String content, TipPoruke type) {
        this.content = content;
        this.type = type;
    }
}
