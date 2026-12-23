package me.horse.module;

import me.horse.setting.Bindable;
import me.horse.Tree;
import me.horse.setting.Setting;
import me.horse.util.MC;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public abstract class Module implements MC, Bindable {
    private final String name;
    private final String description;
    private final Category category;
    private final boolean enabledByDefault;
    private final List<Setting<?>> settings = new ArrayList<>();

    private int key;
    private boolean hidden;
    private boolean enabled;

    protected Module() {
        ModuleInfo info = getClass().getAnnotation(ModuleInfo.class);
        if (info == null) {
            throw new IllegalStateException(getClass().getName() + " is missing @ModuleInfo");
        }
        this.name = info.name();
        this.description = info.description();
        this.category = info.category();
        this.key = info.key();
        this.hidden = info.hidden();
        this.enabledByDefault = info.enabled();
    }

    protected Module(String name, String description, Category category, int key, boolean enabled, boolean hidden) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.key = key;
        this.hidden = hidden;
        this.enabledByDefault = enabled;
    }

    protected <S extends Setting<?>> S register(S setting) {
        settings.add(setting);
        return setting;
    }

    // gathers settings under a header in the gui, keeps them together in the list
    protected void group(String name, Setting<?>... members) {
        int at = settings.size();
        for (Setting<?> s : members) at = Math.min(at, settings.indexOf(s));
        for (Setting<?> s : members) {
            settings.remove(s);
            s.setGroup(name);
        }
        settings.addAll(Math.max(0, at), Arrays.asList(members));
    }

    protected void onEnable() {
    }

    protected void onDisable() {
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) {
            return;
        }
        this.enabled = enabled;
        if (enabled) {
            Tree.get().getEventBus().subscribe(this);
            onEnable();
        } else {
            Tree.get().getEventBus().unsubscribe(this);
            onDisable();
        }
    }

    // extra text shown next to the name in the array list, e.g. the current mode
    public String getSuffix() {
        return null;
    }

    public String getDisplayName() {
        String suffix = getSuffix();
        return suffix == null ? name : name + " \u00a77" + suffix;
    }

    public boolean isInGame() {
        return mc.thePlayer != null && mc.theWorld != null;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public boolean isEnabledByDefault() {
        return enabledByDefault;
    }

    public int getKey() {
        return key;
    }

    public void setKey(int key) {
        this.key = key;
    }

    public boolean isHidden() {
        return hidden;
    }

    public void setHidden(boolean hidden) {
        this.hidden = hidden;
    }

    public List<Setting<?>> getSettings() {
        return Collections.unmodifiableList(settings);
    }
}
