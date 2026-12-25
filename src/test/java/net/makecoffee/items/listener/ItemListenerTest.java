package net.makecoffee.items.listener;

import net.makecoffee.items.repository.ItemRepository;
import net.makecoffee.items.service.ItemService;
import net.makecoffee.items.util.CooldownManager;
import net.minestom.server.MinecraftServer;
import net.minestom.server.component.DataComponents;
import net.minestom.server.entity.Player;
import net.minestom.server.entity.PlayerHand;
import net.minestom.server.event.Event;
import net.minestom.server.event.EventNode;
import net.minestom.server.event.item.PlayerBeginItemUseEvent;
import net.minestom.server.event.item.PlayerFinishItemUseEvent;
import net.minestom.server.item.ItemAnimation;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.item.component.UseCooldown;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.UUID;

class ItemListenerTest {

    private EventNode<Event> node;
    private Player player;

    @BeforeAll
    static void setup() {
        MinecraftServer.init();
    }

    @AfterAll
    static void shutdown() {
        MinecraftServer.stopCleanly();
    }

    @BeforeEach
    void createListener() {
        node = EventNode.all("test");
        new ItemListener(node, new CooldownManager(), new ItemService(new ItemRepository()));
        player = Mockito.mock(Player.class);
        Mockito.when(player.getUuid()).thenReturn(UUID.randomUUID());
    }

    @Test
    void shouldShareCooldownWithinGroup() {
        finishUse(item(Material.BREAD, "food"));
        Assertions.assertTrue(isUseCancelled(item(Material.BREAD, "food")));
        Assertions.assertTrue(isUseCancelled(item(Material.APPLE, "food")));
        Assertions.assertFalse(isUseCancelled(item(Material.BREAD, "other")));
    }

    @Test
    void shouldUseMaterialWhenGroupIsMissing() {
        Assertions.assertFalse(isUseCancelled(item(Material.BREAD, null)));
        finishUse(item(Material.BREAD, null));
        Assertions.assertTrue(isUseCancelled(item(Material.BREAD, null)));
        Assertions.assertFalse(isUseCancelled(item(Material.APPLE, null)));
        Assertions.assertFalse(isUseCancelled(item(Material.BREAD, "food")));
    }

    @Test
    void shouldIgnoreItemsWithoutCooldown() {
        finishUse(ItemStack.of(Material.BREAD));
        Assertions.assertFalse(isUseCancelled(ItemStack.of(Material.BREAD)));
    }

    private static @NotNull ItemStack item(Material material, @Nullable String group) {
        return ItemStack.of(material).with(DataComponents.USE_COOLDOWN, new UseCooldown(60, group));
    }

    private void finishUse(ItemStack is) {
        node.call(new PlayerFinishItemUseEvent(player, PlayerHand.MAIN, is, 32));
    }

    private boolean isUseCancelled(ItemStack is) {
        PlayerBeginItemUseEvent event = new PlayerBeginItemUseEvent(player, PlayerHand.MAIN, is, ItemAnimation.EAT, 32);
        node.call(event);
        return event.isCancelled();
    }
}
