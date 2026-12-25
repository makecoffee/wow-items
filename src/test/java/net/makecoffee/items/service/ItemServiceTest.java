package net.makecoffee.items.service;

import com.google.gson.JsonParser;
import net.kyori.adventure.text.Component;
import net.makecoffee.items.MinestomExtension;
import net.makecoffee.items.data.ItemData;
import net.makecoffee.items.data.ItemDisplayData;
import net.makecoffee.items.instance.ItemInstance;
import net.makecoffee.items.repository.ItemRepository;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.*;

@ExtendWith(MinestomExtension.class)
class ItemServiceTest {

    private final ItemRepository itemRepository = new ItemRepository();
    private final ItemService itemService = new ItemService(itemRepository);

    @Test
    void shouldLoadEveryBundledItem() throws IOException {
        itemService.loadFromJson();
        InputStream resource = ItemService.class.getResourceAsStream("/items.json");
        Assertions.assertNotNull(resource);
        try (Reader reader = new InputStreamReader(resource)) {
            int expected = JsonParser.parseReader(reader).getAsJsonArray().size();
            Assertions.assertEquals(expected, itemRepository.all().size());
        }
    }

    @Test
    void shouldSkipOnlyInvalidItems() {
        itemService.load(new StringReader("""
                [
                  {"id": "first", "material": "bread", "display": {"name": "x"}},
                  {"id": "broken", "material": "nope", "display": {"name": "x"}},
                  {"id": "last", "material": "stone", "display": {"name": "x"}}
                ]"""));
        Assertions.assertNotNull(itemRepository.get("first"));
        Assertions.assertNull(itemRepository.get("broken"));
        Assertions.assertNotNull(itemRepository.get("last"));
    }

    @Test
    void shouldRecognizeOwnItemStack() {
        ItemInstance instance = new ItemInstance(new ItemData(
                "bread",
                Material.BREAD,
                new ItemDisplayData(Component.text("Bread"), null, null),
                null)
        );
        ItemStack is = instance.generate(1);
        Assertions.assertNull(
                itemService.createInstanceFromItemStack(is),
                "item is not registered yet"
        );

        itemRepository.add(instance.data());
        Assertions.assertEquals(instance, itemService.createInstanceFromItemStack(is));
    }

    @Test
    void shouldIgnoreForeignItemStack() {
        Assertions.assertNull(itemService.createInstanceFromItemStack(ItemStack.AIR));
        Assertions.assertNull(itemService.createInstanceFromItemStack(ItemStack.of(Material.BREAD)));
    }
}
