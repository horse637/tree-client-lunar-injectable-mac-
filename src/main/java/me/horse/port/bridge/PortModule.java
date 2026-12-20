package me.horse.port.bridge;

import java.util.ArrayList;
import java.util.List;
import me.horse.module.Category;
import me.horse.module.Module;
import me.horse.port.setting.BooleanSetting;
import me.horse.port.setting.ExpandSetting;
import me.horse.port.setting.ModeOption;
import me.horse.port.setting.ModeSetting;
import me.horse.port.setting.NumberSetting;
import me.horse.port.setting.Setting;

// shows one engine module in our gui/config, settings write straight through
public final class PortModule extends Module {
    public final me.horse.port.module.Module port;

    public PortModule(me.horse.port.module.Module port) {
        super(name(port), port.getDescription() == null ? "" : port.getDescription(), category(port), 0, false, false);
        this.port = port;
        for (Setting<?> s : port.getSettings()) add(s, null);
    }

    static String name(me.horse.port.module.Module port) {
        return port.getName().replace(" ", "");
    }

    private static Category category(me.horse.port.module.Module port) {
        String c = port.getCategory() == null ? "" : port.getCategory().getName();
        switch (c) {
            case "Combat": return Category.COMBAT;
            case "Movement": return Category.MOVEMENT;
            case "Player": return Category.PLAYER;
            case "Render": return Category.RENDER;
            default: return Category.MISC;
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void add(Setting<?> s, String group) {
        me.horse.setting.Setting<?> out = null;
        if (s instanceof ExpandSetting) {
            String g = group == null ? s.getDisplayName() : group + " " + s.getDisplayName();
            for (Setting<?> child : new ArrayList<>(((ExpandSetting) s).getSettings())) add(child, g);
            return;
        }
        if (s instanceof BooleanSetting) {
            BooleanSetting b = (BooleanSetting) s;
            out = new me.horse.setting.BooleanSetting(b.getDisplayName(), b.isEnabled()) {
                @Override public Boolean get() { return b.isEnabled(); }
                @Override public void set(Boolean v) { super.set(v); b.setValue(v); }
            };
        } else if (s instanceof NumberSetting) {
            NumberSetting n = (NumberSetting) s;
            out = new me.horse.setting.NumberSetting(n.getDisplayName(), n.getDouble(), n.getMin().doubleValue(), n.getMax().doubleValue(), n.getStep().doubleValue()) {
                @Override public Double get() { return n.getDouble(); }
                @Override public void set(Double v) {
                    super.set(v);
                    n.setValue(convert(n.getDefaultValue(), value));
                }
            };
        } else if (s instanceof ModeSetting) {
            ModeSetting m = (ModeSetting) s;
            List<ModeOption> options = m.getOptions();
            String[] names = options.stream().map(ModeOption::getName).toArray(String[]::new);
            out = new me.horse.setting.ModeSetting(m.getDisplayName(), m.getValue().getName(), names) {
                @Override public String get() { return m.getValue().getName(); }
                @Override public void set(String v) {
                    super.set(v);
                    for (ModeOption o : options) if (o.getName().equals(value)) m.setValue(o);
                }
            };
        }
        if (out == null) return;
        out.visibleWhen(() -> !s.isHidden());
        register(out);
        if (group != null) out.setGroup(group);
    }

    private static Number convert(Number like, double v) {
        if (like instanceof Integer) return (int) Math.round(v);
        if (like instanceof Long) return Math.round(v);
        if (like instanceof Float) return (float) v;
        return v;
    }

    @Override
    protected void onEnable() {
        port.toggle(true);
    }

    @Override
    protected void onDisable() {
        port.toggle(false);
    }

    // the engine can switch its own modules off (conflicts, errors)
    public void sync() {
        if (port.isEnabled() != isEnabled()) setEnabled(port.isEnabled());
    }

    @Override
    public String getSuffix() {
        return port.getSuffix();
    }
}
