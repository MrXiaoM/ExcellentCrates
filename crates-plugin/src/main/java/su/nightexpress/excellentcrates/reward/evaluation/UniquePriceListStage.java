package su.nightexpress.excellentcrates.reward.evaluation;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import su.nightexpress.engine.id.IdentifierParser;
import su.nightexpress.excellentcrates.api.CratesPlugin;
import su.nightexpress.excellentcrates.api.crate.Crate;
import su.nightexpress.excellentcrates.api.crate.batch.BatchPipelineComponent;
import su.nightexpress.excellentcrates.api.crate.component.CrateComponentKeys;
import su.nightexpress.excellentcrates.api.reward.selectable.SelectableRewardsComponent;
import su.nightexpress.excellentcrates.api.crate.pipeline.PipelineChain;
import su.nightexpress.excellentcrates.api.crate.pipeline.PipelineStage;
import su.nightexpress.excellentcrates.api.crate.pipeline.component.PipelineComponentKeys;
import su.nightexpress.excellentcrates.api.crate.pipeline.context.PipelineContext;
import su.nightexpress.excellentcrates.api.key.KeysAPI;
import su.nightexpress.nightcore.integration.currency.EconomyBridge;

@NullMarked
public final class UniquePriceListStage implements PipelineStage {

    private final CratesPlugin plugin;
    private final CrateGuaranteedBonusService progress;
    private final Set<UUID> pending = ConcurrentHashMap.newKeySet();
    private @Nullable KeysAPI keys;

    public UniquePriceListStage(CratesPlugin plugin, CrateGuaranteedBonusService progress) {
        this.plugin = plugin;
        this.progress = progress;
    }

    public void setKeys(KeysAPI keys) {
        this.keys = keys;
    }

    public static boolean applies(Crate crate) {
        var settings = CrateDrawSettingsExtension.get(crate);
        return settings.unique() && settings.uniquePriceListEnabled()
            && !crate.getComponent(CrateComponentKeys.SELECTABLE_REWARDS).map(SelectableRewardsComponent::isEnabled).orElse(false);
    }

    public static BigDecimal price(Map<Integer, BigDecimal> prices, int collected) {
        return prices.getOrDefault(collected + 1, prices.getOrDefault(1, BigDecimal.ZERO));
    }

    @Override
    public void intercept(Player player, Crate crate, PipelineContext context, PipelineChain chain) {
        var settings = CrateDrawSettingsExtension.get(crate);
        if (!applies(crate) || context.hasComponent(PipelineComponentKeys.FREE_OPEN)) {
            chain.proceed(player, context);
            return;
        }
        var rewards = context.getComponentOrNull(PipelineComponentKeys.REWARDS);
        var prices = settings.uniquePriceList();
        var currency = settings.uniqueCurrency();
        if (rewards == null || rewards.getTargetRewards().isEmpty() || !prices.containsKey(1) || currency.isBlank()) {
            this.reject(player, chain);
            return;
        }

        Set<String> collected = this.progress.collected(crate, player);
        int openings = context.getComponent(PipelineComponentKeys.BATCH).map(BatchPipelineComponent::getSelectedAmount).orElse(1);
        int rollCount = crate.getComponent(CrateComponentKeys.REWARDS).map(value -> value.getRollCount()).orElse(1);
        BigDecimal total = BigDecimal.ZERO;
        for (int index = 0; index < openings; index++) {
            total = total.add(price(prices, collected.size() + index * rollCount));
        }
        BigDecimal quoted = total;
        var decided = new java.util.concurrent.atomic.AtomicBoolean();
        long opened = this.progress.openedTimes(crate);
        int bonus = this.progress.progress(crate, player);
        var options = ClickCallback.Options.builder().uses(1).lifetime(Duration.ofSeconds(30)).build();
        var confirm = ActionButton.builder(Component.translatable("gui.yes")).action(DialogAction.customClick((response, audience) -> {
            if (!(audience instanceof Player clicked) || !clicked.getUniqueId().equals(player.getUniqueId())) return;
            if (!decided.compareAndSet(false, true)) return;
            if (!player.isOnline() || !this.pending.add(player.getUniqueId())) {
                this.reject(player, chain);
                return;
            }
            if (!collected.equals(this.progress.collected(crate, player)) || opened != this.progress.openedTimes(crate)
                || bonus != this.progress.progress(crate, player)) {
                this.pending.remove(player.getUniqueId());
                this.reject(player, chain);
                return;
            }
            this.take(player, currency, quoted).whenComplete((success, error) -> this.plugin.runTask(() -> {
                try {
                    if (error == null && Boolean.TRUE.equals(success)) {
                        chain.proceed(player, context);
                    }
                    else this.reject(player, chain);
                } finally {
                    this.pending.remove(player.getUniqueId());
                }
            }));
        }, options)).build();
        var cancel = ActionButton.builder(Component.translatable("gui.cancel")).action(DialogAction.customClick((response, audience) -> {
            if (audience instanceof Player clicked && clicked.getUniqueId().equals(player.getUniqueId()) && decided.compareAndSet(false, true)) chain.abort();
        }, options)).build();
        String label = currency;
        if (EconomyBridge.initialized() && !currency.startsWith("key:")) {
            label = EconomyBridge.api().currency(currency).map(value -> value.getName()).orElse(currency);
        }
        String quote = quoted.stripTrailingZeros().toPlainString() + " " + label;
        player.showDialog(Dialog.create(factory -> factory.empty()
            .base(DialogBase.builder(Component.text(quote)).body(List.of(DialogBody.plainMessage(Component.text("× " + openings)))).build())
            .type(DialogType.confirmation(confirm, cancel))));
    }

    private CompletableFuture<Boolean> take(Player player, String currency, BigDecimal total) {
        try {
            if (currency.startsWith("key:")) {
                if (this.keys == null) return CompletableFuture.completedFuture(false);
                var id = IdentifierParser.parse(currency.substring(4)).orElse(null);
                var key = id == null ? null : this.keys.getRegistry().resolveKey(id);
                if (key == null || !key.getBase().isVirtual()) return CompletableFuture.completedFuture(false);
                int amount = total.intValueExact();
                return CompletableFuture.completedFuture(amount == 0 || this.keys.getBalanceAPI().removeKey(player, key, amount).success());
            }
            if (!EconomyBridge.initialized()) return CompletableFuture.completedFuture(false);
            var provider = EconomyBridge.api().currency(currency).orElse(null);
            double amount = total.doubleValue();
            if (provider == null || provider.isDummy() || !Double.isFinite(amount) || amount < 0
                || provider.rounded(total).compareTo(total) != 0 || provider.floorIfNeeded(amount) != amount) {
                return CompletableFuture.completedFuture(false);
            }
            if (amount == 0) return CompletableFuture.completedFuture(true);
            return provider.canAffordAsync(player, amount).thenCompose(affordable -> Boolean.TRUE.equals(affordable)
                ? provider.withdrawAsync(player, amount) : CompletableFuture.completedFuture(false));
        } catch (RuntimeException exception) {
            return CompletableFuture.failedFuture(exception);
        }
    }

    private void reject(Player player, PipelineChain chain) {
        player.sendMessage(Component.translatable("gui.cancel"));
        chain.abort();
    }
}
