package su.nightexpress.excellentcrates.reward.evaluation;

import java.math.BigDecimal;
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
    private static final Settings DEFAULT = new Settings(0, false, Map.of(), Map.of(), false, "", Map.of());

    public record Settings(int guaranteedBonusThreshold, boolean unique, Map<String, Double> guaranteedBonusWeights,
                           Map<Long, Map<String, Double>> chanceByTimes, boolean uniquePriceListEnabled,
                           String uniqueCurrency, Map<Integer, BigDecimal> uniquePriceList) implements CrateComponent {
        public Settings {
            guaranteedBonusWeights = Map.copyOf(guaranteedBonusWeights);
            chanceByTimes = Map.copyOf(chanceByTimes);
            uniquePriceList = Map.copyOf(uniquePriceList);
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
        Map<Long, Map<String, Double>> chanceByTimes = new HashMap<>();
        var chances = config.getConfigurationSection(PATH + ".chance_by_times");
        if (chances != null) {
            for (String times : chances.getKeys(false)) {
                var overrides = chances.getConfigurationSection(times);
                if (overrides == null) continue;
                Map<String, Double> chance = new HashMap<>();
                for (String reward : overrides.getKeys(false)) {
                    double weight = overrides.getDouble(reward, -1);
                    if (Double.isFinite(weight) && weight >= 0) chance.put(reward, weight);
                }
                if (chance.isEmpty()) continue;
                for (String value : times.split(",")) {
                    try {
                        long opening = Long.parseLong(value.strip());
                        if (opening > 0) chanceByTimes.put(opening, Map.copyOf(chance));
                    } catch (NumberFormatException ignored) {
                        // Ignore invalid opening numbers.
                    }
                }
            }
        }
        String pricesPath = PATH + ".unique_price_list";
        Map<Integer, BigDecimal> prices = new HashMap<>();
        var tiers = config.getConfigurationSection(pricesPath + ".prices");
        if (tiers != null) for (String tier : tiers.getKeys(false)) {
            try {
                int index = Integer.parseInt(tier);
                var amount = new BigDecimal(tiers.getString(tier, ""));
                if (index > 0 && amount.signum() >= 0) prices.put(index, amount);
            } catch (NumberFormatException ignored) {
                // Ignore invalid tiers.
            }
        }
        builder.component(KEY, new Settings(Math.max(0, config.getInt(PATH + ".guaranteed_bonus.threshold")),
            config.getBoolean(PATH + ".unique"), weights, chanceByTimes,
            config.isConfigurationSection(pricesPath), config.getString(pricesPath + ".currency", ""), prices));
    }

    @Override
    public void onWrite(FileConfig config, Crate crate) {
        crate.getComponent(KEY).ifPresent(settings -> {
            config.set(PATH + ".unique", settings.unique());
            if (settings.uniquePriceListEnabled()) {
                config.set(PATH + ".unique_price_list.currency", settings.uniqueCurrency());
                config.set(PATH + ".unique_price_list.prices", null);
                settings.uniquePriceList().forEach((tier, amount) -> config.set(PATH + ".unique_price_list.prices." + tier,
                    amount.toPlainString()));
            }
            config.set(PATH + ".chance_by_times", null);
            settings.chanceByTimes().forEach((times, weights) -> weights.forEach((reward, weight) ->
                config.set(PATH + ".chance_by_times." + times + "." + reward, weight)));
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
