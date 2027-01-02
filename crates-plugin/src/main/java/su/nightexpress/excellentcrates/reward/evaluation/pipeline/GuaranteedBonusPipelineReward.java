package su.nightexpress.excellentcrates.reward.evaluation.pipeline;

import org.jspecify.annotations.NullMarked;

import su.nightexpress.excellentcrates.api.reward.Reward;
import su.nightexpress.excellentcrates.crates.pipeline.DefaultPipelineReward;
import su.nightexpress.excellentcrates.reward.evaluation.CrateGuaranteedBonusService;

@NullMarked
public final class GuaranteedBonusPipelineReward extends DefaultPipelineReward {

    private final CrateGuaranteedBonusService service;
    private final int opening;
    private final boolean bonus;

    public GuaranteedBonusPipelineReward(Reward reward, CrateGuaranteedBonusService service, int opening, boolean bonus) {
        super(reward, reward);
        this.service = service;
        this.opening = opening;
        this.bonus = bonus;
    }

    public CrateGuaranteedBonusService service() { return this.service; }

    public int opening() { return this.opening; }

    public boolean bonus() { return this.bonus; }
}
