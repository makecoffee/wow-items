package net.makecoffee.items.command;

import net.kyori.adventure.text.Component;
import net.makecoffee.items.data.ItemData;
import net.makecoffee.items.data.ItemDisplayData;
import net.makecoffee.items.repository.ItemRepository;
import net.makecoffee.items.service.ItemService;
import net.makecoffee.items.util.Messages;
import net.minestom.server.MinecraftServer;
import net.minestom.server.command.CommandManager;
import net.minestom.server.entity.Player;
import net.minestom.server.inventory.PlayerInventory;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;

class ItemCommandTest {

    private CommandManager commandManager;
    private Player player;
    private PlayerInventory inventory;

    @BeforeAll
    static void setup() {
        MinecraftServer.init();
    }

    @AfterAll
    static void shutdown() {
        MinecraftServer.stopCleanly();
    }

    @BeforeEach
    void registerCommand() {
        ItemRepository itemRepository = new ItemRepository();
        itemRepository.add(new ItemData("bread", Material.BREAD,
                new ItemDisplayData(Component.text("Bread"), null, null),
                null));
        commandManager = new CommandManager();
        commandManager.register(new ItemCommand(itemRepository, new ItemService(itemRepository)));

        inventory = Mockito.mock(PlayerInventory.class);
        player = Mockito.mock(Player.class);
        Mockito.when(player.getInventory()).thenReturn(inventory);
    }

    @ParameterizedTest
    @CsvSource({"item bread, 1", "item bread 5, 5", "item bread 64, 64"})
    void shouldGiveItem(String input, int expectedAmount) {
        commandManager.execute(player, input);
        Mockito.verify(inventory).addItemStack(
                Mockito.argThat((ItemStack is) -> is.material() == Material.BREAD
                        && is.amount() == expectedAmount));
        Mockito.verify(player, Mockito.never()).sendMessage(Mockito.any(Component.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {"item bread 0", "item bread 65", "item bread abc"})
    void shouldReportInvalidAmount(String input) {
        commandManager.execute(player, input);
        Mockito.verify(player).sendMessage(
                Messages.error("Amount must be between {} and {}.", 1, 64));
        Mockito.verifyNoInteractions(inventory);
    }

    @Test
    void shouldReportUnknownItem() {
        commandManager.execute(player, "item nope");
        Mockito.verify(player).sendMessage(Messages.error("Item with id {} not found.", "nope"));
        Mockito.verifyNoInteractions(inventory);
    }

    @Test
    void shouldShowUsageWithoutId() {
        commandManager.execute(player, "item");
        Mockito.verify(player).sendMessage(Messages.error("Usage: /item <id> [amount]"));
        Mockito.verifyNoInteractions(inventory);
    }
}
