package su.nightexpress.excellentcrates.api.reward.preview;

import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import su.nightexpress.nightcore.integration.item.AdaptedItem;

/** Builds an icon for display only. Return null to use the normal icon builder. */
@FunctionalInterface
@NullMarked
public interface ItemDisplayProvider {

    @Nullable ItemStack createDisplayItem(AdaptedItem item);
}
