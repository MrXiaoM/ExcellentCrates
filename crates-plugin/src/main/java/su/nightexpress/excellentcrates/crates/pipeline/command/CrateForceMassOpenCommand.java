package su.nightexpress.excellentcrates.crates.pipeline.command;

import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;

import su.nightexpress.excellentcrates.api.crate.Crate;
import su.nightexpress.excellentcrates.api.crate.command.CrateCommand;
import su.nightexpress.excellentcrates.api.crate.dispatcher.CrateMessageDispatcher;
import su.nightexpress.excellentcrates.api.crate.pipeline.component.PipelineComponentKeys;
import su.nightexpress.excellentcrates.core.crate.permission.CratePerms;
import su.nightexpress.excellentcrates.crates.batch.pipeline.component.DefaultCrateBatchPipelineComponent;
import su.nightexpress.excellentcrates.crates.lang.CratesLang;
import su.nightexpress.excellentcrates.crates.pipeline.CratePipelineService;
import su.nightexpress.excellentcrates.crates.pipeline.component.DefaultFastOpenPipelineComponent;
import su.nightexpress.excellentcrates.crates.pipeline.component.DefaultFreeOpenComponent;
import su.nightexpress.nightcore.commands.Arguments;
import su.nightexpress.nightcore.commands.Commands;
import su.nightexpress.nightcore.commands.tree.ExecutableNode;
import su.nightexpress.nightcore.util.placeholder.CommonPlaceholders;

@NullMarked
public final class CrateForceMassOpenCommand implements CrateCommand {

    private static final int MAX_AMOUNT = 100;

    private final CratePipelineService pipeline;
    private final CrateMessageDispatcher dispatcher;

    public CrateForceMassOpenCommand(CratePipelineService pipeline, CrateMessageDispatcher dispatcher) {
        this.pipeline = pipeline;
        this.dispatcher = dispatcher;
    }

    @Override
    public ExecutableNode createCommand() {
        return Commands.literal("force-mass-open", builder -> builder
            .permission(CratePerms.COMMAND_FORCE_MASS_OPEN)
            .description(CratesLang.COMMAND_FORCE_MASS_OPEN_DESCRIPTION)
            .withArguments(Arguments.argument("crate", Crate.class), Arguments.integer("amount", 1), Arguments.player("player"))
            .executes((context, arguments) -> {
                Crate crate = arguments.get("crate", Crate.class);
                Player target = arguments.getPlayer("player");
                int amount = arguments.getInt("amount", 1);
                var sender = context.getSender();
                if (amount < 1 || amount > MAX_AMOUNT) {
                    this.dispatcher.sendBase(sender, crate, CratesLang.COMMAND_FORCE_MASS_OPEN_LIMIT, ctx -> ctx
                        .with(CommonPlaceholders.GENERIC_AMOUNT, () -> String.valueOf(MAX_AMOUNT)));
                    return false;
                }

                var batch = new DefaultCrateBatchPipelineComponent(amount);
                batch.setSelectedAmount(amount);
                this.pipeline.startPipeline(target, crate, ctx -> {
                    ctx.putComponent(PipelineComponentKeys.BATCH, batch);
                    ctx.putComponent(PipelineComponentKeys.FAST_OPEN, new DefaultFastOpenPipelineComponent());
                    ctx.putComponent(PipelineComponentKeys.FREE_OPEN, new DefaultFreeOpenComponent());
                }, () -> this.dispatcher.sendBase(sender, crate, CratesLang.COMMAND_FORCE_MASS_OPEN_RESULT, ctx -> ctx
                    .with(CommonPlaceholders.PLAYER_NAME, target::getName)
                    .with(CommonPlaceholders.GENERIC_AMOUNT, () -> String.valueOf(batch.getGrantedCount()))));
                return true;
            })
        );
    }
}
