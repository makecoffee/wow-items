package net.makecoffee.items.service;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.kyori.adventure.nbt.BinaryTag;
import net.kyori.adventure.nbt.CompoundBinaryTag;
import net.makecoffee.items.Constants;
import net.makecoffee.items.data.ItemData;
import net.makecoffee.items.instance.ItemInstance;
import net.makecoffee.items.repository.ItemRepository;
import net.minestom.server.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

public final class ItemService {

    private static final String ITEMS_FILE_NAME = "items.json";
    private final ItemRepository itemRepository;
    private final Map<ItemData, ItemInstance> cache = new WeakHashMap<>();

    public ItemService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    public void loadFromJson() {
        InputStream is = getItemsInputStream();
        assert is != null;
        try (InputStreamReader isr = new InputStreamReader(is)) {
            load(isr);
            Constants.LOGGER.info("Loaded {} items", itemRepository.all().size());
        } catch (Exception ex) {
            Constants.LOGGER.error("Failed to load {}", ITEMS_FILE_NAME, ex);
        }
    }

    void load(@NotNull Reader reader) {
        for (JsonElement element : JsonParser.parseReader(reader).getAsJsonArray()) {
            try {
                itemRepository.add(Constants.GSON.fromJson(element, ItemData.class));
            } catch (RuntimeException ex) {
                Constants.LOGGER.error("Skipping invalid item {}", element, ex);
            }
        }
    }

    private InputStream getItemsInputStream() {
        return ItemService.class.getClassLoader().getResourceAsStream(ITEMS_FILE_NAME);
    }

    public @Nullable ItemInstance createInstanceFromId(@NotNull String id) {
        return Optional.ofNullable(itemRepository.get(id))
                .map(ItemInstance::new)
                .orElse(null);
    }

    public @Nullable ItemInstance createInstanceFromTag(@NotNull CompoundBinaryTag tag) {
        if (tag.isEmpty()) {
            return null;
        }

        String id = tag.getString(Constants.ITEM_ID_KEY);
        ItemData data = itemRepository.get(id);
        if (data == null) {
            return null;
        }

        return cache.computeIfAbsent(data, ItemInstance::new);
    }

    public @Nullable ItemInstance createInstanceFromItemStack(@Nullable ItemStack is) {
        if (is == null || is.isAir()) {
            return null;
        }

        BinaryTag tag = is.getTag(Constants.ITEM_TAG);
        if (tag == null) {
            return null;
        }

        if (!(tag instanceof CompoundBinaryTag compoundBinaryTag) || compoundBinaryTag.isEmpty()) {
            return null;
        }

        return createInstanceFromTag(compoundBinaryTag);
    }
}
