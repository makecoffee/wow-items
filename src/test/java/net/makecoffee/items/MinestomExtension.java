package net.makecoffee.items;

import net.minestom.server.MinecraftServer;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * Initializes Minestom registries once for all test classes.
 */
public final class MinestomExtension implements BeforeAllCallback {

    @Override
    public void beforeAll(ExtensionContext context) {
        if (MinecraftServer.process() == null) {
            MinecraftServer.init();
        }
    }
}
