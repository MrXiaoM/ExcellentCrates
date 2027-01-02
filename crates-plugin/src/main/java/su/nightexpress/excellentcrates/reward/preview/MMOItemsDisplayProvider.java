package su.nightexpress.excellentcrates.reward.preview;

import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.Type;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;
import su.nightexpress.excellentcrates.api.reward.preview.ItemDisplayProvider;
import su.nightexpress.nightcore.integration.item.AdaptedItem;
import su.nightexpress.nightcore.integration.item.data.ItemIdData;

final class MMOItemsDisplayProvider implements ItemDisplayProvider {

    @Override
    public @Nullable ItemStack createDisplayItem(AdaptedItem item) {
        if (!(item.getData() instanceof ItemIdData data)) return null;
        String[] parts = data.itemId().split(":", 2);
        if (parts.length != 2 || parts[0].isBlank() || parts[1].isBlank()) return null;
        Type type = Type.get(parts[0]);
        if (type == null) return null;
        var template = MMOItems.plugin.getTemplates().getTemplate(type, parts[1]);
        if (template == null) return null;
        ItemStack display = template.newBuilder().build().newBuilder().build(true);
        if (display != null) display.setAmount(item.getAmount());
        return display;
    }
}
