package su.nightexpress.excellentcrates.integration.craftengine.block;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;

import net.momirealms.craftengine.bukkit.api.event.CustomBlockBreakEvent;
import net.momirealms.craftengine.bukkit.api.event.CustomBlockInteractEvent;
import net.momirealms.craftengine.bukkit.api.event.CustomBlockPlaceEvent;
import net.momirealms.craftengine.bukkit.api.event.FurnitureBreakEvent;
import net.momirealms.craftengine.bukkit.api.event.FurnitureHitEvent;
import net.momirealms.craftengine.bukkit.api.event.FurnitureInteractEvent;
import net.momirealms.craftengine.bukkit.api.event.FurniturePlaceEvent;
import net.momirealms.craftengine.core.entity.player.InteractionHand;
import su.nightexpress.engine.component.BaseEventController;
import su.nightexpress.engine1.action.ActionResult;
import su.nightexpress.excellentcrates.api.CratesPlugin;
import su.nightexpress.excellentcrates.api.crate.block.BlockAPI;
import su.nightexpress.excellentcrates.api.crate.block.handler.HandlerResult;
import su.nightexpress.excellentcrates.api.crate.block.interact.BlockInteractionType;

@NullMarked
public class CraftEngineBlockController extends BaseEventController {

    private final BlockAPI blocksAPI;

    public CraftEngineBlockController(CratesPlugin plugin, BlockAPI blocksAPI) {
        super(plugin);
        this.blocksAPI = blocksAPI;
    }

    @Override
    protected void onControllerReload() {
    }

    @Override
    protected void onControllerShutdown() {
    }

    @Override
    protected void onControllerStart() {
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockPlace(CustomBlockPlaceEvent event) {
        this.handlePlacement(event.player(), event.hand(), event.location(), event);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onFurniturePlace(FurniturePlaceEvent event) {
        this.handlePlacement(event.player(), event.hand(), event.location(), event);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(CustomBlockBreakEvent event) {
        Player player = event.player().platformPlayer();
        Location location = event.location();
        // 创造模式左击会直接进入破坏流程，不会派发 CraftEngine 的方块交互事件。
        if (player.getGameMode() == GameMode.CREATIVE && this.handleClick(player, location, true, event)) return;

        this.handleRemoval(player, location, event);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onFurnitureBreak(FurnitureBreakEvent event) {
        this.handleRemoval(event.player(), event.location(), event);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockInteract(CustomBlockInteractEvent event) {
        if (event.hand() != InteractionHand.MAIN_HAND) return;
        this.handleClick(event.player(), event.location(), event.action() == CustomBlockInteractEvent.Action.LEFT_CLICK, event);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFurnitureInteract(FurnitureInteractEvent event) {
        if (event.hand() != InteractionHand.MAIN_HAND) return;
        this.handleClick(event.player(), event.location(), false, event);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFurnitureHit(FurnitureHitEvent event) {
        this.handleClick(event.player(), event.location(), true, event);
    }

    private void handlePlacement(Player player, InteractionHand hand, Location location, Cancellable event) {
        ItemStack item = hand == InteractionHand.MAIN_HAND
            ? player.getInventory().getItemInMainHand()
            : player.getInventory().getItemInOffHand();
        ActionResult result = this.blocksAPI.handlePlacement(CraftEngineBlockProvider.ID, player, item, location);
        if (result.reason() == HandlerResult.DENY) event.setCancelled(true);
    }

    private void handleRemoval(Player player, Location location, Cancellable event) {
        ActionResult result = this.blocksAPI.handleRemoval(CraftEngineBlockProvider.ID, player, location);
        if (result.reason() == HandlerResult.DENY) event.setCancelled(true);
    }

    private boolean handleClick(Player player, Location location, boolean left, Cancellable event) {
        BlockInteractionType type = left
            ? (player.isSneaking() ? BlockInteractionType.SNEAK_LEFT : BlockInteractionType.LEFT)
            : (player.isSneaking() ? BlockInteractionType.SNEAK_RIGHT : BlockInteractionType.RIGHT);
        ActionResult result = this.blocksAPI.handleInteraction(CraftEngineBlockProvider.ID, type, player, location);
        if (result.reason() == HandlerResult.IGNORE) return false;

        event.setCancelled(true);
        return true;
    }
}
