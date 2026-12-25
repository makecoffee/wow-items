package net.makecoffee.items.listener;

import net.kyori.adventure.text.Component;
import net.makecoffee.items.MinestomExtension;
import net.makecoffee.items.data.ItemData;
import net.makecoffee.items.data.ItemDisplayData;
import net.makecoffee.items.data.UseMessage;
import net.makecoffee.items.instance.ItemInstance;
import net.makecoffee.items.repository.ItemRepository;
import net.makecoffee.items.service.ItemService;
import net.makecoffee.items.util.CooldownManager;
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
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;

import java.util.UUID;

@ExtendWith(MinestomExtension.class)
class ItemListenerTest {

    private ItemRepository itemRepository;
    private EventNode<Event> node;
    private Player player;

    @BeforeEach
    void createListener() {
        itemRepository = new ItemRepository();
        node = EventNode.all("test");
        new ItemListener(node, new CooldownManager(), new ItemService(itemRepository));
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

    @ParameterizedTest
    @CsvSource({"BEGIN, 1, 0", "FINISH, 0, 1", "DO_NOT_CARE, 1, 1"})
    void shouldSendUseMessageOnMatchingEvent(UseMessage.Type type, int onBegin, int onFinish) {
        Component message = Component.text("Yup!");
        ItemData data = new ItemData(
                "bread",
                Material.BREAD,
                new ItemDisplayData(Component.text("Bread"), null, null),
                new UseMessage(type, message)
        );
        itemRepository.add(data);
        ItemStack is = new ItemInstance(data).generate(1);

        Assertions.assertFalse(isUseCancelled(is));
        Mockito.verify(player, Mockito.times(onBegin)).sendMessage(message);

        finishUse(is);
        Mockito.verify(player, Mockito.times(onBegin + onFinish))
                .sendMessage(message);
    }

    private static @NotNull ItemStack item(Material material, @Nullable String group) {
        return ItemStack.of(material)
                .with(DataComponents.USE_COOLDOWN, new UseCooldown(60, group));
    }

    private void finishUse(ItemStack is) {
        node.call(new PlayerFinishItemUseEvent(player, PlayerHand.MAIN, is, 32));
    }

    private boolean isUseCancelled(ItemStack is) {
        PlayerBeginItemUseEvent event = new PlayerBeginItemUseEvent(
                player,
                PlayerHand.MAIN,
                is,
                ItemAnimation.EAT,
                32
        );
        node.call(event);
        return event.isCancelled();
    }
}
