package raf.graffito.dsw.model.message;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class Poruka {
    private TipPoruke type;
    private String content;

    public Poruka(TipPoruke type, String content) {
        this.type = type;
        this.content = content;
    }
}
