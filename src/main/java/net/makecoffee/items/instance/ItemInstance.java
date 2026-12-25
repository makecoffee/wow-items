package net.makecoffee.items.instance;

import net.kyori.adventure.nbt.CompoundBinaryTag;
import net.makecoffee.items.Constants;
import net.makecoffee.items.data.ItemData;
import net.makecoffee.items.data.ItemDisplayData;
import net.minestom.server.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public record ItemInstance(ItemData data) {

    @SuppressWarnings("UnstableApiUsage")
    public @NotNull ItemStack generate(int amount) {
        ItemDisplayData display = data.display();
        return ItemStack.of(data.material(), amount, display.components())
                .withCustomName(display.formattedName())
                .withLore(display.formattedDescription())
                .withMaxStackSize(data.maxStackSize())
                .withoutExtraTooltip()
                .withTag(Constants.ITEM_TAG, CompoundBinaryTag.builder()
                        .putString(Constants.ITEM_ID_KEY, data.id())
                        .build());
    }
}
