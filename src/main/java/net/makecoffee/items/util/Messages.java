package net.makecoffee.items.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.makecoffee.items.Constants;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class Messages {

    private Messages() {
    }

    public static @NotNull Component error(@NotNull String template, @Nullable Object @NotNull ... args) {
        TagResolver[] resolvers = new TagResolver[args.length];
        for (int i = 0; i < args.length; i++) {
            String tag = "arg" + i;
            template = template.replaceFirst("\\{}", "<red><" + tag + "></red>");
            resolvers[i] = args[i] instanceof Component component
                    ? Placeholder.component(tag, component)
                    : Placeholder.unparsed(tag, String.valueOf(args[i]));
        }

        return Constants.MM.deserialize("<dark_red>" + template, resolvers);
    }
}
