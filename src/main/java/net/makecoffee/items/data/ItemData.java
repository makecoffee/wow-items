package net.makecoffee.items.data;

import com.google.gson.annotations.SerializedName;
import net.makecoffee.items.Constants;
import net.minestom.server.item.Material;

import java.util.Objects;

public record ItemData(String id, Material material, ItemDisplayData display, int maxStackSize,
                       @SerializedName("use_message") UseMessage useMessage) {

    public ItemData {
        // 'cause Material.CODEC decodes unknown materials to null
        Objects.requireNonNull(material, () -> "Unknown or missing material in item: " + id);

        if (maxStackSize == 0) {
            maxStackSize = Constants.ITEM_MAX_STACK_SIZE;
        }

        if (useMessage == null) {
            useMessage = UseMessage.empty();
        }
    }
}
