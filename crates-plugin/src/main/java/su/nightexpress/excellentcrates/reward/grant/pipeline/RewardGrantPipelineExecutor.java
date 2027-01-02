package su.nightexpress.excellentcrates.reward.grant.pipeline;

import java.util.HashSet;
import java.util.List;
import java.util.TreeMap;

import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;

import su.nightexpress.excellentcrates.api.crate.Crate;
import su.nightexpress.excellentcrates.api.crate.pipeline.PipelineExecutor;
import su.nightexpress.excellentcrates.api.crate.pipeline.component.CrateRewardsPipelineComponent;
import su.nightexpress.excellentcrates.api.crate.pipeline.component.PipelineComponentKeys;
import su.nightexpress.excellentcrates.api.crate.pipeline.context.PipelineContext;
import su.nightexpress.excellentcrates.api.crate.pipeline.reward.PipelineReward;
import su.nightexpress.excellentcrates.crates.batch.pipeline.component.DefaultCrateBatchPipelineComponent;
import su.nightexpress.excellentcrates.reward.evaluation.CrateGuaranteedBonusService;
import su.nightexpress.excellentcrates.reward.evaluation.pipeline.GuaranteedBonusPipelineReward;
import su.nightexpress.excellentcrates.reward.grant.RewardGrantService;

@NullMarked
public class RewardGrantPipelineExecutor implements PipelineExecutor {

    private final RewardGrantService grantService;

    public RewardGrantPipelineExecutor(RewardGrantService grantService) {
        this.grantService = grantService;
    }

    @Override
    public void execute(Player player, Crate crate, PipelineContext context) {
        CrateRewardsPipelineComponent rewardsComponent = context.getComponentOrNull(
            PipelineComponentKeys.REWARDS
        );
        if (rewardsComponent == null) return;

        List<PipelineReward> rewards = rewardsComponent.getTargetRewards();
        var successfulOpenings = new TreeMap<Integer, Boolean>();
        CrateGuaranteedBonusService guaranteedBonus = null;
        var collected = new HashSet<String>();
        for (PipelineReward pipelineReward : rewards) {
            if (!this.grantService.giveReward(player, crate, pipelineReward.getGranted())) continue;
            if (context.getComponentOrNull(PipelineComponentKeys.BATCH) instanceof DefaultCrateBatchPipelineComponent batch) {
                batch.recordGrant();
            }
            if (pipelineReward instanceof GuaranteedBonusPipelineReward entry) {
                guaranteedBonus = entry.service();
                successfulOpenings.put(entry.opening(), entry.bonus());
                collected.add(pipelineReward.getGranted().id().rewardId().toString());
            }
        }
        if (guaranteedBonus != null) {
            guaranteedBonus.collect(crate, player, collected);
            guaranteedBonus.record(crate, player, successfulOpenings);
        }
    }
}
