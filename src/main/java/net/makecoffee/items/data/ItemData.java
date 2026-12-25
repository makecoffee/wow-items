package net.makecoffee.items.data;

import com.google.gson.annotations.SerializedName;
import net.minestom.server.item.Material;

import java.util.Objects;

public record ItemData(String id, Material material, ItemDisplayData display,
                       @SerializedName("use_message") UseMessage useMessage) {

    public ItemData {
        Objects.requireNonNull(id, "Missing item id");
        // 'cause Material.CODEC decodes unknown materials to null
        Objects.requireNonNull(material, () -> "Unknown or missing material in item: " + id);
        Objects.requireNonNull(display, () -> "Missing display in item: " + id);

        if (useMessage == null) {
            useMessage = UseMessage.empty();
        }
    }
}
