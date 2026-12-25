package net.makecoffee.items;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import net.kyori.adventure.nbt.BinaryTag;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.makecoffee.items.data.UseMessage;
import net.minestom.server.MinecraftServer;
import net.minestom.server.codec.Codec;
import net.minestom.server.codec.Transcoder;
import net.minestom.server.component.DataComponent;
import net.minestom.server.component.DataComponentMap;
import net.minestom.server.item.Material;
import net.minestom.server.registry.RegistryTranscoder;
import net.minestom.server.tag.Tag;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

public final class Constants {

    public static final MiniMessage MM = MiniMessage.miniMessage();
    private static final Codec<Component> MM_CODEC = Codec.STRING.transform(MM::deserialize, MM::serialize);

    @SuppressWarnings("UnstableApiUsage")
    public static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(Material.class, fromCodec(Material.CODEC))
            .registerTypeAdapter(DataComponentMap.class, fromCodec(DataComponent.PATCH_CODEC))
            .registerTypeAdapter(Component.class, fromCodec(MM_CODEC))
            .registerTypeAdapter(UseMessage.Type.class, fromCodec(
                    Codec.Enum(UseMessage.Type.class))
            )
            .setPrettyPrinting()
            .create();

    public static final Logger LOGGER = MinecraftServer.LOGGER;
    public static final int ITEM_MAX_STACK_SIZE = 64;
    public static final String ITEM_ID_KEY = "id";
    public static final Tag<BinaryTag> ITEM_TAG = Tag.NBT("wow-item-tag");

    private Constants() {
    }

    private static <T> @NotNull JsonDeserializer<T> fromCodec(Codec<T> codec) {
        return (json, _, _) -> codec
                .decode(new RegistryTranscoder<>(
                                Transcoder.JSON,
                                MinecraftServer.process()
                        ),
                        json
                )
                .orElseThrow();
    }
}
