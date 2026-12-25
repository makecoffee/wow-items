package net.makecoffee.items.command;

import net.makecoffee.items.Constants;
import net.makecoffee.items.instance.ItemInstance;
import net.makecoffee.items.repository.ItemRepository;
import net.makecoffee.items.service.ItemService;
import net.makecoffee.items.util.Messages;
import net.minestom.server.command.CommandSender;
import net.minestom.server.command.builder.Command;
import net.minestom.server.command.builder.CommandContext;
import net.minestom.server.command.builder.arguments.Argument;
import net.minestom.server.command.builder.arguments.ArgumentString;
import net.minestom.server.command.builder.arguments.ArgumentType;
import net.minestom.server.command.builder.condition.Conditions;
import net.minestom.server.command.builder.suggestion.SuggestionEntry;
import net.minestom.server.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class ItemCommand extends Command {

    private final ItemService itemService;
    private final ArgumentString idArgument;
    private final Argument<Integer> amountArgument;

    public ItemCommand(ItemRepository itemRepository, ItemService itemService) {
        super("item", "items", "i");
        this.itemService = itemService;

        setCondition(Conditions::playerOnly);
        setDefaultExecutor((sender, _) -> {
            sender.sendMessage(Messages.error("Usage: /item <id> [amount]"));
        });

        idArgument = ArgumentType.String("id");
        idArgument.setSuggestionCallback((_, _, suggestion) -> {
            itemRepository.all()
                    .stream()
                    .map(data -> new SuggestionEntry(data.id(), data.display().name()))
                    .forEach(suggestion::addEntry);
        });

        amountArgument = ArgumentType.Integer("amount")
                .between(1, Constants.ITEM_MAX_STACK_SIZE)
                .setDefaultValue(1);

        addSyntax(this::give, idArgument, amountArgument);
    }

    private void give(CommandSender sender, @NotNull CommandContext context) {
        String id = context.get(idArgument);
        ItemInstance instance = itemService.createInstanceFromId(id);
        if (instance == null) {
            sender.sendMessage(Messages.error("Item with id {} not found.", id));
            return;
        }

        if (!context.has(amountArgument)) {
            sender.sendMessage(Messages.error(
                    "Amount must be between {} and {}.", 1, Constants.ITEM_MAX_STACK_SIZE)
            );
            return;
        }

        int amount = context.get(amountArgument);
        ((Player) sender).getInventory().addItemStack(instance.generate(amount));
    }
}