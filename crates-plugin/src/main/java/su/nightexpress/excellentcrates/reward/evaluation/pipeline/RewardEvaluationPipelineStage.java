package su.nightexpress.excellentcrates.reward.evaluation.pipeline;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.function.ToDoubleFunction;
import java.util.Set;

import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;

import su.nightexpress.excellentcrates.api.crate.Crate;
import su.nightexpress.excellentcrates.api.crate.batch.BatchPipelineComponent;
import su.nightexpress.excellentcrates.api.crate.component.CrateComponentKeys;
import su.nightexpress.excellentcrates.api.crate.pipeline.PipelineChain;
import su.nightexpress.excellentcrates.api.crate.pipeline.PipelineStage;
import su.nightexpress.excellentcrates.api.crate.pipeline.component.CrateRewardsPipelineComponent;
import su.nightexpress.excellentcrates.api.crate.pipeline.component.PipelineComponentKeys;
import su.nightexpress.excellentcrates.api.crate.pipeline.context.PipelineContext;
import su.nightexpress.excellentcrates.api.crate.pipeline.reward.PipelineReward;
import su.nightexpress.excellentcrates.api.reward.Reward;
import su.nightexpress.excellentcrates.api.reward.dispatcher.RewardMessageDispatcher;
import su.nightexpress.excellentcrates.api.reward.selectable.SelectableRewardsComponent;
import su.nightexpress.excellentcrates.crates.pipeline.DefaultPipelineReward;
import su.nightexpress.excellentcrates.reward.evaluation.CrateDrawSettingsExtension;
import su.nightexpress.excellentcrates.reward.evaluation.CrateGuaranteedBonusService;
import su.nightexpress.excellentcrates.reward.evaluation.RewardEvaluationService;
import su.nightexpress.excellentcrates.reward.evaluation.RollableReward;
import su.nightexpress.excellentcrates.reward.lang.RewardsLang;
import su.nightexpress.excellentcrates.util.WeightedRandomSelector;
import su.nightexpress.nightcore.util.Randomizer;

@NullMarked
public class RewardEvaluationPipelineStage implements PipelineStage {

    private final RewardEvaluationService evaluationService;
    private final RewardMessageDispatcher dispatcher;
    private final CrateGuaranteedBonusService guaranteedBonus;

    public RewardEvaluationPipelineStage(RewardEvaluationService evaluationService,
                                         RewardMessageDispatcher dispatcher, CrateGuaranteedBonusService guaranteedBonus) {
        this.guaranteedBonus = guaranteedBonus;
        this.evaluationService = evaluationService;
        this.dispatcher = dispatcher;
    }

    @Override
    public void intercept(Player player, Crate crate, PipelineContext context, PipelineChain chain) {
        // Check if there are any available rewards in the pool
        Set<RollableReward> pool = this.evaluationService.resolveAvailableRewards(crate, player);
        boolean isSelectiveRewards = crate.getComponent(CrateComponentKeys.SELECTABLE_REWARDS)
            .map(SelectableRewardsComponent::isEnabled).orElse(false);
        if (isSelectiveRewards) {
            chain.proceed(player, context);
            return;
        }
        boolean unique = this.guaranteedBonus.unique(crate);
        if (unique) {
            Set<String> collected = this.guaranteedBonus.collected(crate, player);
            pool.removeIf(reward -> collected.contains(reward.reward().id().rewardId().toString()));
        }
        if (pool.isEmpty()) {
            this.dispatcher.sendBase(player, crate, RewardsLang.EVALUATION_NO_REWARDS);
            chain.abort();
            return;
        }

        CrateRewardsPipelineComponent crateRewards = new DefaultCrateRewardsPipelineComponent();

        // Get the batch size
        int batchSize = context.getComponent(PipelineComponentKeys.BATCH)
            .map(BatchPipelineComponent::getSelectedAmount).orElse(1);

        int perOpening = this.evaluationService.getRequiredRewards(crate);
        if (perOpening <= 0) {
            chain.abort();
            return;
        }
        if (unique) {
            batchSize = Math.min(batchSize, (pool.size() + perOpening - 1) / perOpening);
            int allowed = batchSize;
            context.getComponent(PipelineComponentKeys.BATCH).ifPresent(batch -> batch.setSelectedAmount(allowed));
        }
        int requiredRewards = perOpening * batchSize;
        int threshold = this.guaranteedBonus.threshold(crate);
        int progress = this.guaranteedBonus.progress(crate, player);
        boolean bonus = false;
        var chanceByTimes = CrateDrawSettingsExtension.get(crate).chanceByTimes();
        long openedTimes = chanceByTimes.isEmpty() ? 0 : this.guaranteedBonus.openedTimes(crate);
        List<PipelineReward> rolledRewards = new ArrayList<>(requiredRewards);
        List<List<Reward>> fillerRewards = new ArrayList<>(requiredRewards);

        WeightedRandomSelector selector = new WeightedRandomSelector(Randomizer.getSource());

        for (int index = 0; index < requiredRewards; index++) {
            if (pool.isEmpty()) {
                // Break the loop as there are no more available rewards to roll.
                break;
            }

            if (index % perOpening == 0) {
                bonus = threshold > 0 && progress + 1 >= threshold
                    && pool.stream().anyMatch(reward -> this.guaranteedBonus.weight(crate, reward) > 0);
                if (threshold > 0) progress = bonus ? 0 : Math.min(progress + 1, threshold - 1);
            }
            Map<String, Double> chance = chanceByTimes.getOrDefault(openedTimes + index / perOpening + 1L, Map.of());
            ToDoubleFunction<RollableReward> weight = bonus
                ? reward -> this.guaranteedBonus.weight(crate, reward)
                : reward -> chance.getOrDefault(reward.reward().rawId().toString(), reward.weight());
            Set<RollableReward> currentPool = pool;
            if (bonus || !chance.isEmpty()) {
                currentPool = new HashSet<>(pool);
                currentPool.removeIf(reward -> weight.applyAsDouble(reward) <= 0);
                if (currentPool.isEmpty()) break;
            }

            List<Reward> currentFillerPool = currentPool.stream()
                .filter(RollableReward::isAvailable)
                .map(RollableReward::reward)
                .toList();

            fillerRewards.add(currentFillerPool);

            // Select the target reward from the pool based on their weights
            RollableReward target = selector.selectItem(currentPool, weight);

            // Increment the roll count for the selected reward
            target.incrementRolled();

            rolledRewards.add(threshold > 0 || unique || !chanceByTimes.isEmpty()
                ? new GuaranteedBonusPipelineReward(target.reward(), this.guaranteedBonus, index / perOpening, bonus)
                : new DefaultPipelineReward(target.reward(), target.reward()));

            // If the reward's limit is reached, remove it from the pool for subsequent rolls
            if (unique || !target.isAvailable()) {
                pool.remove(target);
            }
        }

        if (rolledRewards.isEmpty()) {
            this.dispatcher.sendBase(player, crate, RewardsLang.EVALUATION_NO_REWARDS);
            chain.abort();
            return;
        }
        if (unique || !chanceByTimes.isEmpty()) {
            int actual = (rolledRewards.size() + perOpening - 1) / perOpening;
            context.getComponent(PipelineComponentKeys.BATCH).ifPresent(batch -> batch.setSelectedAmount(actual));
        }
        crateRewards.setRequiredRewards(unique || !chanceByTimes.isEmpty() ? rolledRewards.size() : requiredRewards);
        crateRewards.setFillerRewards(fillerRewards);
        crateRewards.setTargetRewards(rolledRewards);

        context.putComponent(PipelineComponentKeys.REWARDS, crateRewards);
        chain.proceed(player, context);
    }
}
