package su.nightexpress.excellentcrates.reward.evaluation;

import java.util.HashMap;
import java.util.Map;

import org.jspecify.annotations.NullMarked;

import su.nightexpress.engine.entity.EntityComponentKey;
import su.nightexpress.engine.id.Identifier;
import su.nightexpress.excellentcrates.api.crate.Crate;
import su.nightexpress.excellentcrates.api.crate.component.CrateComponent;
import su.nightexpress.excellentcrates.api.crate.data.extension.CrateDataExtension;
import su.nightexpress.excellentcrates.api.crate.data.model.CrateBuilder;
import su.nightexpress.nightcore.config.FileConfig;

@NullMarked
public final class CrateDrawSettingsExtension implements CrateDataExtension {

    private static final String PATH = "draw_rules";
    private static final EntityComponentKey<Settings> KEY = EntityComponentKey.of(PATH, Settings.class);
    private static final Settings DEFAULT = new Settings(0, false, Map.of());

    public record Settings(int guaranteedBonusThreshold, boolean unique, Map<String, Double> guaranteedBonusWeights) implements CrateComponent {
        public Settings {
            guaranteedBonusWeights = Map.copyOf(guaranteedBonusWeights);
        }
    }

    public static Settings get(Crate crate) {
        return crate.getComponent(KEY).orElse(DEFAULT);
    }

    @Override
    public void onRead(FileConfig config, CrateBuilder builder, Identifier crateId) {
        if (!config.isConfigurationSection(PATH)) return;
        Map<String, Double> weights = new HashMap<>();
        String weightsPath = PATH + ".guaranteed_bonus.weights";
        var section = config.getConfigurationSection(weightsPath);
        if (section != null) {
            for (String reward : section.getKeys(false)) {
                double weight = section.getDouble(reward);
                if (Double.isFinite(weight) && weight > 0) weights.put(reward, weight);
            }
        }
        builder.component(KEY, new Settings(Math.max(0, config.getInt(PATH + ".guaranteed_bonus.threshold")),
            config.getBoolean(PATH + ".unique"), weights));
    }

    @Override
    public void onWrite(FileConfig config, Crate crate) {
        crate.getComponent(KEY).ifPresent(settings -> {
            config.set(PATH + ".unique", settings.unique());
            config.set(PATH + ".guaranteed_bonus.threshold", settings.guaranteedBonusThreshold());
            config.set(PATH + ".guaranteed_bonus.weights", null);
            settings.guaranteedBonusWeights().forEach((reward, weight) -> config.set(PATH + ".guaranteed_bonus.weights." + reward, weight));
        });
    }

    @Override public void onBuild(CrateBuilder builder, Identifier crateId) {}
    @Override public void onLoad(Crate crate) {}
    @Override public void onUnload(Crate crate) {}
    @Override public void onCreate(Crate crate) {}
    @Override public void onDelete(Crate crate) {}
}
