package su.nightexpress.excellentcrates.reward.evaluation.placeholder;

import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;

import su.nightexpress.engine.placeholder.PlaceholderApplier;
import su.nightexpress.excellentcrates.api.crate.Crate;
import su.nightexpress.excellentcrates.api.crate.placeholder.CratePlaceholder;
import su.nightexpress.excellentcrates.core.SharedPlaceholders;
import su.nightexpress.excellentcrates.reward.evaluation.CrateGuaranteedBonusService;
import su.nightexpress.excellentcrates.reward.evaluation.RewardEvaluationService;
import su.nightexpress.excellentcrates.reward.evaluation.CrateDrawSettingsExtension;
import su.nightexpress.excellentcrates.reward.evaluation.UniquePriceListStage;
import su.nightexpress.nightcore.util.NumberUtil;

@NullMarked
public class CrateTotalWeightPlaceholder implements CratePlaceholder {

    private final RewardEvaluationService evaluationService;

    private final CrateGuaranteedBonusService guaranteedBonus;

    public CrateTotalWeightPlaceholder(RewardEvaluationService evaluationService, CrateGuaranteedBonusService guaranteedBonus) {
        this.guaranteedBonus = guaranteedBonus;
        this.evaluationService = evaluationService;
    }

    @Override
    public PlaceholderApplier apply(Crate crate) {
        return ctx -> {
            ctx.with("%crate_guaranteed_bonus_threshold%", () -> String.valueOf(this.guaranteedBonus.threshold(crate)));
            ctx.with(SharedPlaceholders.CRATE_TOTAL_REWARDS_WEIGHT, () -> {
                return NumberUtil.format(this.evaluationService.getTotalWeight(crate));
            });
        };
    }

    @Override
    public PlaceholderApplier apply(Crate crate, Player player) {
        return ctx -> ctx
            .with("%crate_unique_price%", () -> UniquePriceListStage.price(
                CrateDrawSettingsExtension.get(crate).uniquePriceList(), this.guaranteedBonus.collected(crate, player).size())
                .stripTrailingZeros().toPlainString())
            .with("%crate_can_win%", () -> {
                var collected = this.guaranteedBonus.unique(crate) ? this.guaranteedBonus.collected(crate, player) : java.util.Set.<String>of();
                return String.valueOf(this.evaluationService.resolveAvailableRewards(crate, player).stream()
                    .anyMatch(reward -> !collected.contains(reward.reward().id().rewardId().toString())));
            })
            .with("%crate_guaranteed_bonus_progress%", () -> String.valueOf(this.guaranteedBonus.progress(crate, player)))
            .with("%crate_guaranteed_bonus_remaining%", () -> String.valueOf(this.guaranteedBonus.threshold(crate) - this.guaranteedBonus.progress(crate, player)));
    }
}
