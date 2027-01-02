package su.nightexpress.excellentcrates.reward.evaluation;

import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import su.nightexpress.excellentcrates.api.crate.Crate;
import su.nightexpress.excellentcrates.api.crate.component.CrateComponentKeys;
import su.nightexpress.excellentcrates.api.reward.selectable.SelectableRewardsComponent;

@NullMarked
public final class CrateGuaranteedBonusService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CrateGuaranteedBonusService.class);

    private final File progressFile;
    private final YamlConfiguration progress;

    public CrateGuaranteedBonusService(File directory) {
        this.progressFile = new File(directory, "guaranteed-bonus-progress.yml");
        this.progress = YamlConfiguration.loadConfiguration(this.progressFile);
    }

    public int threshold(Crate crate) {
        return CrateDrawSettingsExtension.get(crate).guaranteedBonusThreshold();
    }

    private String path(Crate crate, Player player) {
        return player.getUniqueId() + "." + crate.id();
    }

    public boolean unique(Crate crate) {
        return CrateDrawSettingsExtension.get(crate).unique()
            && !crate.getComponent(CrateComponentKeys.SELECTABLE_REWARDS)
                .map(SelectableRewardsComponent::isEnabled).orElse(false);
    }

    public synchronized Set<String> collected(Crate crate, Player player) {
        return new HashSet<>(this.progress.getStringList("collected." + this.path(crate, player)));
    }

    public synchronized void collect(Crate crate, Player player, Set<String> rewards) {
        if (!this.unique(crate) || rewards.isEmpty()) return;
        Set<String> previous = this.collected(crate, player);
        if (!previous.addAll(rewards)) return;
        this.progress.set("collected." + this.path(crate, player), previous.stream().sorted().toList());
        this.save();
    }

    public synchronized int progress(Crate crate, Player player) {
        return Math.clamp(this.progress.getInt(this.path(crate, player)), 0, Math.max(0, this.threshold(crate) - 1));
    }

    public double weight(Crate crate, RollableReward reward) {
        double weight = CrateDrawSettingsExtension.get(crate).guaranteedBonusWeights().getOrDefault(reward.reward().rawId().toString(), 0D);
        return Double.isFinite(weight) && weight > 0 ? weight : 0;
    }

    public synchronized long openedTimes(Crate crate) {
        return Math.max(0, this.progress.getLong("opened_times." + crate.id()));
    }

    public synchronized void record(Crate crate, Player player, Map<Integer, Boolean> successfulOpenings) {
        if (successfulOpenings.isEmpty()) return;
        if (!CrateDrawSettingsExtension.get(crate).chanceByTimes().isEmpty()) {
            this.progress.set("opened_times." + crate.id(), this.openedTimes(crate) + successfulOpenings.size());
        }
        if (this.threshold(crate) == 0) {
            if (!CrateDrawSettingsExtension.get(crate).chanceByTimes().isEmpty()) this.save();
            return;
        }
        int count = this.progress(crate, player);
        for (boolean guaranteedBonus : successfulOpenings.values()) {
            count = guaranteedBonus ? 0 : Math.min(count + 1, this.threshold(crate) - 1);
        }
        this.progress.set(this.path(crate, player), count);
        this.save();
    }

    private void save() {
        try {
            this.progress.save(this.progressFile);
        } catch (IOException exception) {
            LOGGER.error("Could not save crate guaranteed_bonus progress.", exception);
        }
    }
}
