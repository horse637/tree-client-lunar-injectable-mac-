package me.horse.port.bridge;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import me.horse.module.Category;
import me.horse.module.Module;
import me.horse.port.bind.Bind;
import me.horse.port.bind.BindKey;
import me.horse.port.bind.KeyboardKey;
import me.horse.port.bind.MouseKey;
import me.horse.port.setting.BooleanSetting;
import me.horse.port.setting.ColorSetting;
import me.horse.port.setting.ExpandSetting;
import me.horse.port.setting.HotbarSetting;
import me.horse.port.setting.KeybindSetting;
import me.horse.port.setting.ModeOption;
import me.horse.port.setting.ModeSetting;
import me.horse.port.setting.NumberSetting;
import me.horse.port.setting.Setting;
import me.horse.port.setting.StringSetting;
import net.minecraft.item.ItemStack;

// shows one engine module in our gui/config, settings write straight through
public class PortModule extends Module {
    private static final String[] HOTBAR = {"Sword", "Pickaxe", "Axe", "Shovel", "Rod", "Bow", "Pearl", "Stone", "Planks",
            "Diamond", "Saddle", "Dye", "Map", "String", "Food", "Water bucket"};
    private static final Set<String> MODE_WORDS = new HashSet<>(Arrays.asList("vanilla", "custom", "swap", "ncp", "rewound", "hypixel"));

    public final me.horse.port.module.Module port;
    private final Set<String> ids = new HashSet<>();

    public PortModule(me.horse.port.module.Module port) {
        this(port, port.getName().replace(" ", ""), port.getDescription() == null ? "" : port.getDescription());
    }

    public PortModule(me.horse.port.module.Module port, String name, String description) {
        super(name, description, category(port), 0, port.isEnabled(), port.isEnabled());
        this.port = port;
        for (Setting<?> s : port.getSettings()) add(s, null, () -> true);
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

    // some settings only have an internal name like "ncpJumpTicks"
    private static String pretty(String name) {
        if (!name.matches("[a-z]+[A-Z0-9]\\w*")) return name;
        List<String> words = new ArrayList<>(Arrays.asList(name.replaceAll("\\d+$", "").split("(?=[A-Z])")));
        if (words.size() > 1 && MODE_WORDS.contains(words.get(0))) words.remove(0);
        String joined = String.join(" ", words).toLowerCase();
        return Character.toUpperCase(joined.charAt(0)) + joined.substring(1);
    }

    private void add(Setting<?> s, String group, BooleanSupplier parent) {
        BooleanSupplier visible = () -> parent.getAsBoolean() && !s.isHidden();
        String name = pretty(s.getDisplayName());
        if (s instanceof ExpandSetting expand) {
            String g = group == null ? name : group + " " + name;
            for (Setting<?> child : new ArrayList<>(expand.getSettings())) add(child, g, visible);
        } else if (s instanceof HotbarSetting hotbar) {
            for (int i = 0; i < 9; i++) show(slot(hotbar, i), group, visible);
        } else {
            me.horse.setting.Setting<?> out = wrap(s, name);
            if (out != null) show(out, group, visible);
        }
    }

    private void show(me.horse.setting.Setting<?> out, String group, BooleanSupplier visible) {
        out.visibleWhen(visible);
        if (group != null) out.setGroup(group);
        String id = group == null ? out.getName() : group + " " + out.getName();
        for (int n = 2; !ids.add(id); n++) id = out.getName() + " " + n;
        out.setId(id);
        register(out);
    }

    @SuppressWarnings("unchecked")
    private static me.horse.setting.Setting<?> wrap(Setting<?> s, String name) {
        if (s instanceof BooleanSetting b) {
            return new me.horse.setting.BooleanSetting(name, b.getValue()) {
                @Override public Boolean get() { return b.getValue(); }
                @Override public void set(Boolean v) { super.set(v); b.setValue(v); }
            };
        }
        if (s instanceof NumberSetting n) {
            return new me.horse.setting.NumberSetting(name, n.getDouble(), n.getMin().doubleValue(), n.getMax().doubleValue(), n.getStep().doubleValue()) {
                @Override public Double get() { return n.getDouble(); }
                @Override public String format() { return n.getFormatter() != null ? n.getFormatter().transform(n) : super.format(); }
                @Override public void set(Double v) {
                    // some defaults sit outside their own slider, don't clamp them on load
                    if (Math.abs(v - n.getDouble()) < 1.0E-9D) return;
                    super.set(v);
                    n.setValue(convert(n.getDefaultValue(), value));
                }
            };
        }
        if (s instanceof ModeSetting) {
            ModeSetting<ModeOption> m = (ModeSetting<ModeOption>) s;
            String[] names = m.getOptions().stream().map(ModeOption::getName).toArray(String[]::new);
            return new me.horse.setting.ModeSetting(name, m.getValue().getName(), names) {
                @Override public String get() { return m.getValue().getName(); }
                @Override public void set(String v) {
                    super.set(v);
                    for (ModeOption o : m.getOptions()) if (o.getName().equals(v)) m.setValue(o);
                }
            };
        }
        if (s instanceof ColorSetting c) {
            return new me.horse.setting.ColorSetting(name, c.getValue().getRGB() | 0xFF000000,
                    0xFF435AD1, 0xFF2ACDF6, 0xFF4CD964, 0xFFFFCC33, 0xFFFF4040, 0xFFB06CFF, 0xFFFFFFFF) {
                @Override public Integer get() { return c.getValue().getRGB() | 0xFF000000; }
                @Override public void set(Integer v) {
                    super.set(v);
                    c.setValue(new Color(v & 0xFFFFFF | c.getValue().getAlpha() << 24, true));
                }
            };
        }
        if (s instanceof KeybindSetting k) {
            Bind bind = k.getValue();
            return new me.horse.setting.KeySetting(name, key(bind)) {
                @Override public Integer get() { return key(bind); }
                @Override public void set(Integer v) {
                    super.set(v);
                    bind(bind, v);
                }
            };
        }
        if (s instanceof StringSetting t) {
            // several lines share one box, split by |
            return new me.horse.setting.StringSetting(name, String.join(" | ", t.getValue())) {
                @Override public String get() { return String.join(" | ", t.getValue()); }
                @Override public void set(String v) {
                    super.set(v);
                    List<String> lines = Arrays.asList(v.split("\\s*\\|\\s*"));
                    t.getValue().clear();
                    t.getValue().addAll(lines.subList(0, Math.min(lines.size(), t.maxEntries)));
                    t.fireChanged();
                }
            };
        }
        return null;
    }

    private static int key(Bind bind) {
        for (BindKey key : bind.getKeys()) {
            if (key instanceof KeyboardKey k) return k.keyCode;
            if (key instanceof MouseKey m) return m.button - 100;
        }
        return 0;
    }

    private static void bind(Bind bind, int key) {
        if (key(bind) == key) return;
        bind.clearKeys();
        if (key != 0) bind.setKey(key < 0 ? new MouseKey(key + 100) : new KeyboardKey(key));
    }

    // the engine toggles its modules from its own binds
    @Override
    public int getKey() {
        return key(port.getBind());
    }

    @Override
    public void setKey(int key) {
        bind(port.getBind(), key);
    }

    private static me.horse.setting.Setting<?> slot(HotbarSetting hotbar, int slot) {
        Map<String, ItemStack> items = new LinkedHashMap<>();
        items.put("None", null);
        for (int i = 0; i < HOTBAR.length; i++) items.put(HOTBAR[i], HotbarSetting.getStack(i));
        return new me.horse.setting.ModeSetting("Slot " + (slot + 1), current(hotbar, slot), items.keySet().toArray(new String[0])) {
            @Override public String get() { return current(hotbar, slot); }
            @Override public void set(String v) {
                super.set(v);
                if (!items.containsKey(v)) return;
                hotbar.getValue()[slot] = items.get(v);
                hotbar.fireChanged();
            }
        };
    }

    private static String current(HotbarSetting hotbar, int slot) {
        ItemStack stack = hotbar.getValue()[slot];
        Integer id = stack == null ? null : HotbarSetting.getId(stack);
        return id == null ? "None" : HOTBAR[id];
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
