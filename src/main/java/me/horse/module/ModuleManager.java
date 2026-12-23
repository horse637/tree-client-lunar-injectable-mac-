package me.horse.module;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import me.horse.port.Engine;
import me.horse.port.bridge.PortModule;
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

    // what the menu lists by default, "Show all modules" in ClickGUI adds the rest of the engine
    private static final Set<String> SHOWN = new HashSet<>(Arrays.asList(
            "killaura", "aimassist", "autoclicker", "velocity", "reach", "hitboxes", "hitselect", "noclickdelay",
            "backtrack", "antibot", "autoblock", "moreknockback", "displacement", "antifireball", "builder", "knockbackdelay",
            "lagbreak", "fakelag", "lagrange", "blink", "inboundblink",
            "sprint", "scaffold", "sprintscaffold", "safewalk", "clutch", "noslowdown", "inventorymove", "longjump", "gamespeed",
            "stasis", "movementfix", "nojumpdelay",
            "fastplace", "fastuse", "blockswap", "inventory", "antidebuff", "anticheat",
            "esp", "nametags", "bedesp", "itemesp", "trajectories", "indicators", "targethud", "nohurtcam",
            "freelook", "fullbright", "breakprogress",
            "hud", "clickgui"));

    // ours that the engine covers under another name
    private static final Set<String> REPLACED = new HashSet<>(Arrays.asList(
            "noslow", "invwalk", "displace", "nohitdelay", "fastmine", "speedmine", "autotool", "timer", "wtap",
            "cheststealer", "invmanager", "bridgeassist", "autoblockin", "beddefender"));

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
        modules.values().removeIf(m -> !(m instanceof PortModule) && !SHOWN.contains(norm(m.getName())) && !covers(m));

        modules.values().stream()
                .filter(Module::isEnabledByDefault)
                .forEach(m -> m.setEnabled(true));
    }

    // engine modules replace ours, the ones it has nothing for stay
    private void addEngineModules() {
        if (Engine.INSTANCE == null) return;
        List<PortModule> bridged = Engine.INSTANCE.moduleManager.objects.stream().map(PortModule::new).collect(Collectors.toList());
        Set<String> names = bridged.stream().map(m -> norm(m.getName())).collect(Collectors.toSet());
        modules.values().removeIf(m -> names.contains(norm(m.getName())) || REPLACED.contains(norm(m.getName())));
        bridged.forEach(m -> modules.put(m.port.getClass(), m));
    }

    // without the engine our own versions stay
    private static boolean covers(Module m) {
        return Engine.INSTANCE == null && REPLACED.contains(norm(m.getName()));
    }

    public boolean isShown(Module m) {
        return get(ClickGuiModule.class).showAll.isEnabled() || SHOWN.contains(norm(m.getName())) || covers(m);
    }

    private static String norm(String name) {
        return name.toLowerCase().replaceAll("[^a-z]", "");
    }

    private void add(Module module) {
        modules.put(module.getClass(), module);
    }

    public void syncEngine() {
        for (Module m : modules.values()) {
            if (m instanceof PortModule) ((PortModule) m).sync();
        }
    }

    public void onKey(int key) {
        modules.values().stream()
                .filter(m -> m.getKey() == key && !(m instanceof PortModule))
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
