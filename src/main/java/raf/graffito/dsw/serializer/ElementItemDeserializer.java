package raf.graffito.dsw.serializer;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.prototype.ElementItem;
import raf.graffito.dsw.prototype.ImageItem;
import raf.graffito.dsw.prototype.LogoItem;
import raf.graffito.dsw.prototype.TextItem;

import java.io.IOException;

public class ElementItemDeserializer extends StdDeserializer<ElementItem> {

    public ElementItemDeserializer() {
        super(ElementItem.class);
    }

    @Override
    public ElementItem deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {

        JsonNode node = p.getCodec().readTree(p);

        // -------------------------
        // PARENT = SLIDE
        // -------------------------
        Object parentObj = ctxt.getAttribute("parent");
        if (!(parentObj instanceof Slide slide)) {
            throw new IOException("Slide parent nije postavljen za ElementItem");
        }

        // -------------------------
        // ZAJEDNIČKA POLJA
        // -------------------------
        String type = node.get("type").asText();

        int x = node.get("x").asInt();
        int y = node.get("y").asInt();
        int width = node.get("width").asInt();
        int height = node.get("height").asInt();
        double rotation = node.has("rotation")
                ? node.get("rotation").asDouble()
                : 0.0;

        // -------------------------
        // KONKRETNI TIP
        // -------------------------
        ElementItem element;

        switch (type.toLowerCase()) {

            case "image" -> {
                ImageItem img = new ImageItem(
                        type, slide,
                        x, y, width, height, rotation
                );

                // 🔥 KLJUČNA STVAR KOJA TI JE FALILA
                if (node.has("imagePath")) {
                    img.setImagePath(node.get("imagePath").asText());
                    img.loadImage(); // 🔥 učitaj image iz imagePath
                }

                element = img;
            }

            case "logo" -> {
                element = new LogoItem(
                        type, slide,
                        x, y, width, height, rotation
                );
            }

            case "text" -> {
                TextItem textItem = new TextItem(
                        type, slide,
                        x, y, width, height, rotation
                );

                if (node.has("text")) {
                    textItem.setText(node.get("text").asText());
                }

                element = textItem;
            }

            default -> throw new IOException("Nepoznat ElementItem type: " + type);
        }

        return element;
    }
}
