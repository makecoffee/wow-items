package net.makecoffee.items.data;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.minestom.server.component.DataComponentMap;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.Objects;

@SuppressWarnings("UnstableApiUsage")
public record ItemDisplayData(Component name, List<Component> description, DataComponentMap components) {

    public ItemDisplayData {
        Objects.requireNonNull(name, "Missing display name");

        if (description == null) {
            description = List.of();
        }

        if (components == null) {
            components = DataComponentMap.EMPTY;
        }
    }

    public @NotNull Component formattedName() {
        return applyDecoration(name);
    }

    public @NonNull @Unmodifiable List<Component> formattedDescription() {
        return description.stream()
                .map(this::applyDecoration)
                .toList();
    }

    private @NotNull Component applyDecoration(@NotNull Component component) {
        return component.decoration(TextDecoration.ITALIC, false);
    }
}
