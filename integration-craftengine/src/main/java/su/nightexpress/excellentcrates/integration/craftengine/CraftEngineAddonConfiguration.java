package su.nightexpress.excellentcrates.integration.craftengine;

import org.jspecify.annotations.NullMarked;

import su.nightexpress.engine.component.NamedComponentBundle;
import su.nightexpress.engine.component.PluginComponent;
import su.nightexpress.engine.id.Identifier;
import su.nightexpress.excellentcrates.api.CratesPlugin;
import su.nightexpress.excellentcrates.api.crate.block.BlockAPI;
import su.nightexpress.excellentcrates.integration.craftengine.block.CraftEngineBlockController;
import su.nightexpress.excellentcrates.integration.craftengine.block.CraftEngineBlockProvider;

@NullMarked
public final class CraftEngineAddonConfiguration {

    private static final Identifier MODULE_ID = new Identifier("crates.blocks.addon.craftengine");

    private CraftEngineAddonConfiguration() {
    }

    public static PluginComponent configure(CratesPlugin plugin, BlockAPI blocksAPI) {
        NamedComponentBundle module = new NamedComponentBundle(MODULE_ID, "CraftEngine");
        blocksAPI.getRegistry().registerProvider(new CraftEngineBlockProvider());
        module.addComponent(new CraftEngineBlockController(plugin, blocksAPI));
        return module;
    }
}
