package net.makecoffee.items.data;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.makecoffee.items.Constants;
import net.makecoffee.items.MinestomExtension;
import net.makecoffee.items.instance.ItemInstance;
import net.minestom.server.component.DataComponents;
import net.minestom.server.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

@ExtendWith(MinestomExtension.class)
class ItemDataTest {

    @Test
    void shouldApplyComponents() {
        ItemStack is = generate("""
                {"id": "x", "material": "bread", "display": {"name": "x", "components": {
                  "use_cooldown": {"seconds": 5.0},
                  "enchantments": {"sharpness": 5},
                  "!food": {}
                }}}""");
        Assertions.assertEquals(5, is.get(DataComponents.USE_COOLDOWN).seconds());
        Assertions.assertEquals(1, is.get(DataComponents.ENCHANTMENTS).enchantments().size());
        Assertions.assertFalse(is.has(DataComponents.FOOD));
    }

    @Test
    void shouldFormatNameAndDescription() {
        ItemStack is = generate("""
                {"id": "x", "material": "bread", "display": {"name": "<green>Bread", "description": ["<red>Line"]}}""");
        Assertions.assertEquals(withoutItalic("Bread", NamedTextColor.GREEN), is.get(DataComponents.CUSTOM_NAME));
        Assertions.assertEquals(List.of(withoutItalic("Line", NamedTextColor.RED)), is.get(DataComponents.LORE));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '`', textBlock = """
            bread           | {}                     | 64
            netherite_sword | {}                     | 1
            bread           | {"max_stack_size": 16} | 16
            """)
    void shouldUseMaterialStackSizeUnlessOverridden(String material, String components, int expected) {
        ItemStack is = generate("""
                {"id": "x", "material": "%s", "display": {"name": "x", "components": %s}}"""
                .formatted(material, components));
        Assertions.assertEquals(expected, is.maxStackSize());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '`', textBlock = """
            {"material": "bread", "display": {"name": "x"}}              | Missing item id
            {"id": "x", "display": {"name": "x"}}                        | Unknown or missing material in item: x
            {"id": "x", "material": "nope", "display": {"name": "x"}}    | Unknown or missing material in item: x
            {"id": "x", "material": "bread"}                             | Missing display in item: x
            {"id": "x", "material": "bread", "display": {}}              | Missing display name
            {"id": "x", "material": "bread", "display": {"name": "x"}, "use_message": {}} | Missing message in use_message
            """)
    void shouldRejectInvalidItem(String json, String expectedMessage) {
        RuntimeException ex = Assertions.assertThrows(RuntimeException.class, () -> parse(json));
        Assertions.assertEquals(expectedMessage, ex.getCause().getMessage());
    }

    @Test
    void shouldRejectUnknownUseMessageType() {
        Assertions.assertThrows(RuntimeException.class, () -> parse("""
                {"id": "x", "material": "bread", "display": {"name": "x"},
                 "use_message": {"type": "finsh", "message": "x"}}"""));
    }

    private static ItemData parse(String json) {
        return Constants.GSON.fromJson(json, ItemData.class);
    }

    private static @NotNull ItemStack generate(String json) {
        return new ItemInstance(parse(json)).generate(1);
    }

    private static @NotNull Component withoutItalic(String text, NamedTextColor color) {
        return Component.text(text, color).decoration(TextDecoration.ITALIC, false);
    }
}
