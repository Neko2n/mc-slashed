package nekotune.minecraft.slashed.common.core;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import nekotune.minecraft.slashed.common.core.definition.WeaponCapability;
import nekotune.minecraft.slashed.common.core.extension.SlashedItem_;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class SlashedCommands {

    public static final Command<CommandSourceStack> CMD_LOG_HELD_WEAPON_TYPE = new Command<>() {
        @Override
        public int run(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
            final CommandSourceStack source = context.getSource();
            final ServerPlayer player = source.getPlayerOrException();
            final SlashedItem_ slashedItem = SlashedItem_.get(player.getMainHandItem().getItem());
            final WeaponCapability capability = slashedItem.asWeapon();
            source.sendSuccess(() -> Component.literal("Held weapon type: " + capability), false);
            return Command.SINGLE_SUCCESS;
        }
    };

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher,
            final CommandBuildContext context) {
        final LiteralArgumentBuilder<CommandSourceStack> builder = Commands.literal("slashed")
                .then(Commands.literal("log")
                        .then(Commands.literal("hand").executes(CMD_LOG_HELD_WEAPON_TYPE).build()).build());

        dispatcher.register(builder);
    }

    private SlashedCommands() {
    }
}
