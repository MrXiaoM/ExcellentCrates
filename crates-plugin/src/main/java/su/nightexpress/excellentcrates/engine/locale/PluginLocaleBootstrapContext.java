package su.nightexpress.excellentcrates.engine.locale;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Supplier;

import org.jspecify.annotations.NullMarked;

import su.nightexpress.engine.bootstrap.context.NamedBootstrapContext;
import su.nightexpress.engine.id.Identifier;
import su.nightexpress.engine.locale.LocaleBootstrapSession;
import su.nightexpress.engine.locale.LocaleLoader;
import su.nightexpress.engine.locale.LocaleRegistry;
import su.nightexpress.engine.locale.LocaleReloadComponent;
import su.nightexpress.engine.locale.LocaleReloadService;
import su.nightexpress.engine.locale.dispatcher.LocaleMessageDispatcher;
import su.nightexpress.excellentcrates.api.CratesPlugin;

@NullMarked
public class PluginLocaleBootstrapContext extends NamedBootstrapContext {

    private static final Identifier ID   = new Identifier("plugin.locale");
    private static final String     NAME = "Plugin Locale";

    private static final String DIR_LOCALE = "locale";
    private static final String DEFAULT_LOCALE = "en_us";

    public final LocaleRegistry          registry;
    public final LocaleBootstrapSession  session;
    public final LocaleReloadService     reloader;
    public final LocaleMessageDispatcher dispatcher;

    public PluginLocaleBootstrapContext(CratesPlugin plugin, Supplier<String> prefix) {
        super(ID, NAME);

        Path localeDir = plugin.dataPath().resolve(DIR_LOCALE);
        String language = plugin.getLanguage();
        String locale = language.matches("[a-z]{2,3}(?:_[a-z]{2})?") && Files.isDirectory(localeDir.resolve(language))
            ? language : DEFAULT_LOCALE;
        LocaleLoader loader = new LocaleLoader();

        this.registry = new LocaleRegistry();
        this.session = new LocaleBootstrapSession(this.registry, loader, localeDir, locale);
        this.reloader = new LocaleReloadService(localeDir.resolve(locale), this.registry, loader, this.session::isFinished);
        this.dispatcher = new LocaleMessageDispatcher(prefix::get);

        this.addComponent(new LocaleReloadComponent(reloader));
    }
}
