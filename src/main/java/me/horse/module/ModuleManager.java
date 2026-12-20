package me.horse.module;

import me.horse.core.Core;
import me.horse.hook.CoreBridge;
import me.horse.core.module.modules.HUD;
import me.horse.module.impl.combat.*;
import me.horse.module.impl.movement.*;
import me.horse.module.impl.player.*;
import me.horse.module.impl.render.*;

import me.horse.event.EventBus;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class ModuleManager {
    private final EventBus bus;
    private final Map<Class<?>, Module> modules = new LinkedHashMap<>();

    // the set Michael actually uses (his config), plus the lag modules and reach
    private static final java.util.Set<String> KEEP = new java.util.HashSet<>(java.util.Arrays.asList(
            "killaura", "aimassist", "autoclicker", "velocity", "reach", "hitboxes", "hitselect", "nohitdelay",
            "backtrack", "antibot", "autoblock", "wtap", "displace", "antifireball",
            "fakelag", "lagrange", "blink",
            "sprint", "scaffold", "bridgeassist", "clutch", "safewalk", "noslow", "invwalk", "longjump", "timer", "stasis",
            "fastplace", "fastmine", "speedmine", "autotool", "cheststealer", "invmanager", "antidebuff",
            "autoblockin", "beddefender",
            "esp", "nametags", "bedesp", "itemesp", "trajectories", "indicators", "targethud", "nohurtcam",
            "freelook", "fullbright", "breakprogress",
            "hud", "clickgui"));

    public ModuleManager(EventBus bus) {
        this.bus = bus;
    }

    public void init() {
        Core.init();
        Core.eventManager.register(new CoreBridge());
        Core.moduleManager.modules.values().stream()
                .filter(m -> !(m instanceof HUD))
                .forEach(this::add);
        Stream.of(
                new Backtrack(),
                new Criticals(),
                new FakeLag(),
                new Hitboxes(),
                new AutoWeapon(),
                new AntiBot(),
                new AutoBlock(),
                new Displace(),
                new InstantStop(),
                new Stasis(),
                new AutoBlockin(),
                new BedDefender(),
                new Pointers(),
                new FreeLook(),
                new BreakProgress(),
                new HudModule(),
                new ClickGuiModule()
        ).forEach(this::add);

        addEngineModules();
        modules.values().removeIf(m -> !KEEP.contains(norm(m.getName())));

        modules.values().stream()
                .filter(Module::isEnabledByDefault)
                .forEach(m -> m.setEnabled(true));
    }

    // engine modules replace ours with the same name; ours stay where it has nothing
    private void addEngineModules() {
        if (me.horse.port.Engine.INSTANCE == null) return;
        java.util.Map<String, String> alias = new java.util.HashMap<>();
        alias.put("noslow", "noslowdown");
        alias.put("invwalk", "inventorymove");
        alias.put("displace", "displacement");
        alias.put("nohitdelay", "noclickdelay");
        alias.put("fastmine", "fastuse");
        alias.put("timer", "gamespeed");
        for (me.horse.port.module.Module m : me.horse.port.Engine.INSTANCE.moduleManager.objects) {
            me.horse.port.bridge.PortModule bridged = new me.horse.port.bridge.PortModule(m);
            String key = norm(bridged.getName());
            modules.entrySet().removeIf(e -> {
                String n = norm(e.getValue().getName());
                return n.equals(key) || key.equals(alias.get(n));
            });
            modules.put(m.getClass(), bridged);
        }
    }

    private static String norm(String name) {
        return name.toLowerCase().replaceAll("[^a-z]", "");
    }

    private void add(Module module) {
        modules.put(module.getClass(), module);
    }

    public void syncEngine() {
        for (Module m : modules.values()) {
            if (m instanceof me.horse.port.bridge.PortModule) ((me.horse.port.bridge.PortModule) m).sync();
        }
    }

    public void onKey(int key) {
        modules.values().stream()
                .filter(m -> m.getKey() == key)
                .forEach(Module::toggle);
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T get(Class<T> type) {
        return (T) modules.get(type);
    }

    public Optional<Module> get(String name) {
        return modules.values().stream()
                .filter(m -> m.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    public List<Module> getByCategory(Category category) {
        return modules.values().stream()
                .filter(m -> m.getCategory() == category)
                .collect(Collectors.toList());
    }

    public Stream<Module> enabled() {
        return modules.values().stream().filter(Module::isEnabled);
    }

    public Collection<Module> getModules() {
        return Collections.unmodifiableCollection(modules.values());
    }

    public EventBus getBus() {
        return bus;
    }
}
