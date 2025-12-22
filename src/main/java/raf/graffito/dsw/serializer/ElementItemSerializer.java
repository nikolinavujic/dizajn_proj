package raf.graffito.dsw.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import raf.graffito.dsw.prototype.ElementItem;
import raf.graffito.dsw.prototype.ImageItem;
import raf.graffito.dsw.prototype.TextItem;

import java.io.IOException;

public class ElementItemSerializer extends StdSerializer<ElementItem> {

    public ElementItemSerializer() {
        super(ElementItem.class);
    }

    @Override
    public void serialize(ElementItem el, JsonGenerator gen, SerializerProvider provider) throws IOException {

        gen.writeStartObject();
        gen.writeStringField("type", el.getType());
        gen.writeNumberField("x", el.getX());
        gen.writeNumberField("y", el.getY());
        gen.writeNumberField("width", el.getWidth());
        gen.writeNumberField("height", el.getHeight());
        gen.writeNumberField("rotation", el.getRotation());
        if (el instanceof TextItem textItem) {
            gen.writeStringField("text", textItem.getText());
        }else if (el instanceof ImageItem imgItem) {
            // 🔥 dodaj imagePath
            gen.writeStringField("imagePath", imgItem.getImagePath());
        }
        gen.writeEndObject();
    }
}
