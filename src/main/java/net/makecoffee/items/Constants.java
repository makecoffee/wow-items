package net.makecoffee.items;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import net.kyori.adventure.nbt.BinaryTag;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.makecoffee.items.adapter.*;
import net.minestom.server.MinecraftServer;
import net.minestom.server.codec.Transcoder;
import net.minestom.server.component.DataComponent;
import net.minestom.server.component.DataComponentMap;
import net.minestom.server.item.Material;
import net.minestom.server.registry.RegistryTranscoder;
import net.minestom.server.tag.Tag;
import org.slf4j.Logger;

public final class Constants {

    @SuppressWarnings("UnstableApiUsage")
    public static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(Material.class, MaterialAdapter.INSTANCE)
            .registerTypeAdapter(
                    DataComponentMap.class,
                    (JsonDeserializer<DataComponentMap>) (json, _, _) ->
                            DataComponent.PATCH_CODEC
                                    .decode(new RegistryTranscoder<>(
                                                    Transcoder.JSON,
                                                    MinecraftServer.process()),
                                            json
                                    )
                                    .orElseThrow())
            .registerTypeAdapter(Component.class, ComponentAdapter.INSTANCE)
            .setPrettyPrinting()
            .create();

    public static final MiniMessage MM = MiniMessage.miniMessage();
    public static final Logger LOGGER = MinecraftServer.LOGGER;
    public static final int ITEM_MAX_STACK_SIZE = 64;
    public static final String ITEM_ID_KEY = "id";
    public static final Tag<BinaryTag> ITEM_TAG = Tag.NBT("wow-item-tag");

    private Constants() {
    }
}
