package net.makecoffee.items.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class MessagesTest {

    @Test
    void shouldHighlightArguments() {
        Component expected = Component.text("Between ", NamedTextColor.DARK_RED)
                .append(Component.text("1", NamedTextColor.RED))
                .append(Component.text(" and "))
                .append(Component.text("64", NamedTextColor.RED))
                .append(Component.text("."));
        Assertions.assertEquals(expected.compact(),
                Messages.error("Between {} and {}.", 1, 64));
    }

    @Test
    void shouldInsertArgumentsAsPlainText() {
        Component expected = Component.text("Id ", NamedTextColor.DARK_RED)
                .append(Component.text("<green>{}", NamedTextColor.RED))
                .append(Component.text(""));
        Assertions.assertEquals(expected.compact(), Messages.error("Id {}", "<green>{}"));
    }

    @Test
    void shouldKeepComponentStyle() {
        Component expected = Component.text("", NamedTextColor.DARK_RED)
                .append(Component.text("Bread", NamedTextColor.GREEN))
                .append(Component.text(" or "))
                .append(Component.text("Stone", NamedTextColor.RED))
                .append(Component.text("?"));
        Assertions.assertEquals(expected.compact(), Messages.error("{} or {}?",
                Component.text("Bread", NamedTextColor.GREEN), Component.text("Stone")));
    }

    @Test
    void shouldAcceptNullArgument() {
        Assertions.assertEquals(
                Messages.error("Id {}.", "null"),
                Messages.error("Id {}.", (Object) null)
        );
    }

    @Test
    void shouldKeepUnknownTagsInTemplate() {
        Assertions.assertEquals(
                Component.text("Usage: /item <id> [amount]", NamedTextColor.DARK_RED),
                Messages.error("Usage: /item <id> [amount]")
        );
    }
}
