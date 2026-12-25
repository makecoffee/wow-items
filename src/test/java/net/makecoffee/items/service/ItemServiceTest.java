package net.makecoffee.items.service;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.makecoffee.items.Constants;
import net.makecoffee.items.data.ItemData;
import net.makecoffee.items.data.ItemDisplayData;
import net.makecoffee.items.data.UseMessage;
import net.makecoffee.items.instance.ItemInstance;
import net.makecoffee.items.repository.ItemRepository;
import net.minestom.server.MinecraftServer;
import net.minestom.server.color.DyeColor;
import net.minestom.server.component.DataComponent;
import net.minestom.server.component.DataComponentMap;
import net.minestom.server.component.DataComponents;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @InjectMocks
    private ItemService itemService;

    @Mock
    private ItemRepository itemRepository;

    @BeforeAll
    static void setup() {
        MinecraftServer.init();
    }

    @AfterAll
    static void shutdown() {
        MinecraftServer.stopCleanly();
    }

    @Test
    void shouldLoadItemsFromJson() {
        itemService.loadFromJson();
        Mockito.verify(itemRepository, Mockito.times(1))
                .add(Mockito.any(ItemData.class));
    }

    @Test
    void shouldApplyComponentsFromJson() {
        ItemStack is = generate("""
                {"id": "x", "material": "bread", "display": {"name": "x", "components": {
                  "use_cooldown": {"seconds": 5.0, "cooldown_group": "delicious"},
                  "enchantments": {"sharpness": 5},
                  "!food": {}
                }}}""");
        Assertions.assertEquals(5, is.amount());
        Assertions.assertEquals(5.0f, is.get(DataComponents.USE_COOLDOWN).seconds());
        Assertions.assertEquals(1, is.get(DataComponents.ENCHANTMENTS).enchantments().size());
        Assertions.assertFalse(is.has(DataComponents.FOOD));
    }

    @Test
    void shouldGenerateItemWithoutComponents() {
        ItemStack is = generate("""
                {"id": "x", "material": "bread", "display": {"name": "x"}}""");
        Assertions.assertTrue(is.has(DataComponents.FOOD));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            """
            {"id": "broken", "material": "nope", "display": {"name": "x"}}""",
            """
            {"id": "broken", "display": {"name": "x"}}"""
    })
    void shouldRejectUnknownOrMissingMaterial(String json) {
        RuntimeException ex = Assertions.assertThrows(RuntimeException.class, () -> generate(json));
        Throwable cause = ex.getCause() == null ? ex : ex.getCause();
        Assertions.assertEquals("Unknown or missing material in item: broken", cause.getMessage());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '`', textBlock = """
            {"material": "bread", "display": {"name": "x"}} | Missing item id
            {"id": "broken", "material": "bread"} | Missing display in item: broken
            {"id": "broken", "material": "bread", "display": {}} | Missing display name
            {"id": "broken", "material": "bread", "display": {"name": "x"}, "use_message": {}} | Missing message in use_message
            """)
    void shouldRejectMissingFields(String json, String expected) {
        RuntimeException ex = Assertions.assertThrows(RuntimeException.class, () -> generate(json));
        Throwable cause = ex.getCause() == null ? ex : ex.getCause();
        Assertions.assertEquals(expected, cause.getMessage());
    }

    @Test
    void shouldParseUseMessageTypeIgnoringCaseAndRejectUnknown() {
        String json = """
                {"type": "%s", "message": "x"}""";
        Assertions.assertEquals(UseMessage.Type.FINISH,
                Constants.GSON.fromJson(json.formatted("FINISH"), UseMessage.class).type());
        Assertions.assertEquals(UseMessage.Type.FINISH,
                Constants.GSON.fromJson(json.formatted("finish"), UseMessage.class).type());
        Assertions.assertEquals(UseMessage.Type.DO_NOT_CARE,
                Constants.GSON.fromJson("{\"message\": \"x\"}", UseMessage.class).type());
        Assertions.assertThrows(RuntimeException.class,
                () -> Constants.GSON.fromJson(json.formatted("finsh"), UseMessage.class));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '`', textBlock = """
            bread | {} | 64
            netherite_sword | {} | 1
            bread | {"max_stack_size": 16} | 16
            """)
    void shouldUseMaterialStackSizeUnlessOverridden(String material, String components, int expected) {
        ItemStack is = generate("""
                {"id": "x", "material": "%s", "display": {"name": "x", "components": %s}}"""
                .formatted(material, components));
        Assertions.assertEquals(expected, is.maxStackSize());
    }

    @Test
    void shouldSkipOnlyInvalidItems() {
        itemService.load(new StringReader("""
                [
                  {"id": "first", "material": "bread", "display": {"name": "x"}},
                  {"id": "broken", "material": "nope", "display": {"name": "x"}},
                  {"id": "last", "material": "stone", "display": {"name": "x"}}
                ]"""));
        Mockito.verify(itemRepository).add(Mockito.argThat(data -> data.id().equals("first")));
        Mockito.verify(itemRepository).add(Mockito.argThat(data -> data.id().equals("last")));
        Mockito.verifyNoMoreInteractions(itemRepository);
    }

    @Test
    void shouldRestoreInstanceFromItemStack() {
        ItemData data = Constants.GSON.fromJson("""
                {"id": "x", "material": "bread", "display": {"name": "x"}}""", ItemData.class);
        ItemInstance instance = new ItemInstance(data);
        Mockito.when(itemRepository.get("x")).thenReturn(data, (ItemData) null);
        Assertions.assertEquals(instance,
                itemService.createInstanceFromItemStack(instance.generate(1)));
        Assertions.assertNull(itemService.createInstanceFromItemStack(instance.generate(1)));
    }

    @Test
    void shouldIgnoreForeignItemStacks() {
        Assertions.assertNull(itemService.createInstanceFromItemStack(null));
        Assertions.assertNull(itemService.createInstanceFromItemStack(ItemStack.AIR));
        Assertions.assertNull(itemService.createInstanceFromItemStack(ItemStack.of(Material.BREAD)));
    }

    @Test
    void shouldParseMiniMessage() {
        ItemData data = Constants.GSON.fromJson("""
                {"id": "x", "material": "bread", "display": {"name": "<green>Bread", "description": ["<red>Line"]}}""",
                ItemData.class);
        Assertions.assertEquals(Component.text("Bread", NamedTextColor.GREEN), data.display().name());
        Assertions.assertEquals(List.of(Component.text("Line", NamedTextColor.RED)), data.display().description());
    }

    private static @NotNull ItemStack generate(String json) {
        return new ItemInstance(Constants.GSON.fromJson(json, ItemData.class)).generate(5);
    }

    @ParameterizedTest
    @MethodSource("provideIds")
    void createInstanceFromId_returnsExpected(String id, @Nullable ItemData data) {
        Mockito.when(itemRepository.get(id)).thenReturn(data);
        ItemInstance result = itemService.createInstanceFromId(id);
        Assertions.assertEquals(
                Optional.ofNullable(data).map(ItemInstance::new).orElse(null),
                result
        );
    }

    static @NotNull Stream<Arguments> provideIds() {
        ItemData item1 = new ItemData(
                "item1",
                Material.STONE,
                new ItemDisplayDataBuilder()
                        .name(Component.text("Rock"))
                        .description(Component.text("Line1"), Component.text("Line2"))
                        .component(DataComponents.DAMAGE, 10)
                        .build(),
                UseMessage.empty()
        );

        ItemData item2 = new ItemData(
                "item2",
                Material.STONE,
                new ItemDisplayDataBuilder()
                        .name(Component.text("Beautiful rock"))
                        .description(Component.text("Line1"))
                        .component(DataComponents.DYED_COLOR, DyeColor.LIME)
                        .build(),
                UseMessage.empty()
        );

        return Stream.of(
                Arguments.of("item1", item1),
                Arguments.of("item2", item2),
                Arguments.of("nonexistent", null)
        );
    }

    static class ItemDisplayDataBuilder {
        private Component name = Component.empty();
        private List<Component> description = new ArrayList<>();
        private final DataComponentMap.PatchBuilder components = DataComponentMap.patchBuilder();

        ItemDisplayDataBuilder name(Component name) {
            this.name = name;
            return this;
        }

        ItemDisplayDataBuilder description(Component... lines) {
            description = Arrays.asList(lines);
            return this;
        }

        <T> ItemDisplayDataBuilder component(DataComponent<T> component, T value) {
            components.set(component, value);
            return this;
        }

        ItemDisplayData build() {
            return new ItemDisplayData(name, description, components.build());
        }
    }
}
