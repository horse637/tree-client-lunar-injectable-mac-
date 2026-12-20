package me.horse.core.module;

// ported modules run on the core event bus, this just plugs them into our gui/config/keybinds
public abstract class Module extends me.horse.module.Module {
    public Module(String name, boolean defaultEnabled, int defaultKey) {
        this(name, defaultEnabled, defaultKey, false);
    }

    public Module(String name, boolean defaultEnabled, int defaultKey, boolean defaultHidden) {
        super(Catalog.name(name), Catalog.description(name), Catalog.category(name),
                Catalog.key(name, defaultKey), Catalog.enabled(name, defaultEnabled), defaultHidden);
    }

    public void adopt(me.horse.setting.Setting<?> setting) {
        register(setting);
    }

    public String[] suffix() {
        return new String[0];
    }

    @Override
    public String getSuffix() {
        String[] s = suffix();
        return s.length == 0 ? null : String.join(" ", s);
    }

    @Override
    protected final void onEnable() {
        onEnabled();
    }

    @Override
    protected final void onDisable() {
        onDisabled();
    }

    public void onEnabled() {
    }

    public void onDisabled() {
    }

    public void verifyValue(String propertyName) {
    }
}
