package su.nightexpress.excellentcrates.integration.craftengine.block;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.BoundingBox;
import org.jspecify.annotations.NullMarked;

import net.momirealms.craftengine.bukkit.api.CraftEngineBlocks;
import net.momirealms.craftengine.bukkit.api.CraftEngineFurniture;
import net.momirealms.craftengine.bukkit.api.CraftEngineItems;
import net.momirealms.craftengine.bukkit.item.behavior.BlockItemBehavior;
import net.momirealms.craftengine.bukkit.item.behavior.FurnitureItemBehavior;
import su.nightexpress.engine.id.Identifier;
import su.nightexpress.excellentcrates.api.crate.block.provider.BlockProvider;

@NullMarked
public class CraftEngineBlockProvider implements BlockProvider {

    public static final Identifier ID = new Identifier("craftengine");

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public boolean canHandle(Location location) {
        World world = location.getWorld();
        if (world == null) return false;
        if (isCustomBlock(location)) return true;

        // Crate positions are keyed by block coordinates, including furniture anchors.
        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();
        BoundingBox bounds = new BoundingBox(x, y, z, x + 1.0, y + 1.0, z + 1.0);
        // Display entities can have a zero-size hitbox at the edge of a block.
        return !world.getNearbyEntities(bounds.clone().expand(0.01), entity -> {
            if (!(entity instanceof ItemDisplay) || !CraftEngineFurniture.isFurniture(entity)) return false;
            Location anchor = entity.getLocation();
            return bounds.contains(anchor.getX(), anchor.getY(), anchor.getZ());
        }).isEmpty();
    }

    public static boolean isCustomBlock(Location location) {
        return CraftEngineBlocks.isCustomBlock(location.getBlock());
    }

    @Override
    public boolean isBlock(ItemStack itemStack) {
        var definition = CraftEngineItems.byItemStack(itemStack);
        if (definition == null) return false;

        var behavior = definition.behavior();
        return behavior.getFirst(BlockItemBehavior.class) != null || behavior.getFirst(FurnitureItemBehavior.class) != null;
    }

    @Override
    public int getPriority() {
        return 10;
    }
}
