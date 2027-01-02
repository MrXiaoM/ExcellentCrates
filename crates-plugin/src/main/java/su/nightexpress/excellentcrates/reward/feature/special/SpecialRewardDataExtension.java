package su.nightexpress.excellentcrates.reward.feature.special;

import java.util.List;

import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import su.nightexpress.engine.entity.EntityComponentKey;
import su.nightexpress.excellentcrates.api.reward.Reward;
import su.nightexpress.excellentcrates.api.reward.component.RewardComponent;
import su.nightexpress.excellentcrates.api.reward.data.RewardBuilder;
import su.nightexpress.excellentcrates.api.reward.data.extension.RewardDataExtension;
import su.nightexpress.excellentcrates.reward.items.component.DefaultRewardItemsComponent;
import su.nightexpress.excellentcrates.reward.items.component.codec.RewardItemsComponentCodec;
import su.nightexpress.nightcore.config.FileConfig;

@NullMarked
public final class SpecialRewardDataExtension implements RewardDataExtension {

    private static final String PATH = "special";
    private static final EntityComponentKey<Special> KEY = EntityComponentKey.of(PATH, Special.class);

    public record Special(String permission, @Nullable List<String> commands, @Nullable List<String> messages,
                          @Nullable DefaultRewardItemsComponent items) implements RewardComponent {}

    public static @Nullable Special resolve(Reward reward, Player player) {
        var special = reward.getComponentOrNull(KEY);
        return special != null && player.hasPermission(special.permission()) ? special : null;
    }

    @Override
    public void onRead(FileConfig config, RewardBuilder builder) {
        String permission = config.getString(PATH + ".permission", "");
        if (permission == null || permission.isBlank()) return;
        var items = config.getConfigurationSection(PATH + ".items") == null ? null
            : config.get(PATH + ".items", RewardItemsComponentCodec.INSTANCE);
        builder.component(KEY, new Special(permission.strip(), this.readList(config, "commands"),
            this.readList(config, "messages"), items));
    }

    private @Nullable List<String> readList(FileConfig config, String key) {
        String path = PATH + "." + key;
        return config.isList(path) ? List.copyOf(config.getStringList(path)) : null;
    }

    @Override
    public void onWrite(FileConfig config, Reward reward) {
        reward.getComponent(KEY).ifPresent(special -> {
            config.set(PATH + ".permission", special.permission());
            config.set(PATH + ".commands", special.commands());
            config.set(PATH + ".messages", special.messages());
            if (special.items() == null) config.set(PATH + ".items", null);
            else {
                if (!config.isConfigurationSection(PATH + ".items")) {
                    config.createSection(PATH + ".items");
                }
                config.set(PATH + ".items", RewardItemsComponentCodec.INSTANCE, special.items());
            }
        });
    }

    @Override public void onBuild(RewardBuilder builder) {}
    @Override public void onCreate(Reward reward) {}
    @Override public void onDelete(Reward reward) {}
    @Override public void onLoad(Reward reward) {}
    @Override public void onUnload(Reward reward) {}
}
