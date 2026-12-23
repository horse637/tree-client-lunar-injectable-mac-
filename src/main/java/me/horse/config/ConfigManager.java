package me.horse.config;

import me.horse.port.bridge.PortModule;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import me.horse.Tree;
import me.horse.module.Module;
import me.horse.module.ModuleManager;
import me.horse.setting.Setting;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public final class ConfigManager {
    public static final String DEFAULT_PROFILE = "default";
    private static final String PRESET_MARKER = "_preset";

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final File directory;
    private final ModuleManager modules;
    private String current = DEFAULT_PROFILE;

    public ConfigManager(File directory, ModuleManager modules) {
        this.directory = new File(directory, "configs");
        this.modules = modules;
        if (!this.directory.isDirectory() && !this.directory.mkdirs()) {
            Tree.LOGGER.error("Could not create {}", this.directory);
        }
    }

    public synchronized void save(String profile) {
        JsonObject root = new JsonObject();
        for (Module module : modules.getModules()) {
            JsonObject entry = new JsonObject();
            entry.addProperty("enabled", module.isEnabled());
            entry.addProperty("key", module.getKey());
            entry.addProperty("hidden", module.isHidden());

            JsonObject settings = new JsonObject();
            module.getSettings().forEach(s -> settings.add(s.getId(), s.toJson()));
            entry.add("settings", settings);

            if (module instanceof PortModule) entry.addProperty("engine", true);
            root.add(module.getName(), entry);
        }

        current = profile;
        File target = file(profile);
        File temp = new File(target.getPath() + ".tmp");
        try (Writer writer = Files.newBufferedWriter(temp.toPath(), StandardCharsets.UTF_8)) {
            GSON.toJson(root, writer);
        } catch (IOException e) {
            Tree.LOGGER.error("Failed to save config {}", profile, e);
            return;
        }
        // write to a temp file first so a crash mid-save can't wipe the config
        if (target.exists() && !target.delete() || !temp.renameTo(target)) {
            Tree.LOGGER.error("Failed to replace config {}", profile);
        }
    }

    public synchronized boolean load(String profile) {
        File source = file(profile);
        if (!source.isFile()) {
            return false;
        }

        JsonObject root;
        try (Reader reader = Files.newBufferedReader(source.toPath(), StandardCharsets.UTF_8)) {
            root = new JsonParser().parse(reader).getAsJsonObject();
        } catch (Exception e) {
            Tree.LOGGER.error("Failed to read config {}", profile, e);
            return false;
        }

        for (Module module : modules.getModules()) {
            if (!root.has(module.getName())) continue;
            JsonObject entry = root.getAsJsonObject(module.getName());

            if (entry.has("key")) module.setKey(entry.get("key").getAsInt());
            if (entry.has("hidden")) module.setHidden(entry.get("hidden").getAsBoolean());

            // configs from before the engine use the same names for different settings
            if (entry.has("settings") && (!(module instanceof PortModule) || entry.has("engine"))) {
                JsonObject settings = entry.getAsJsonObject("settings");
                for (Setting<?> setting : module.getSettings()) {
                    JsonElement value = settings.get(setting.getId());
                    if (value == null) continue;
                    try {
                        setting.fromJson(value);
                    } catch (Exception e) {
                        Tree.LOGGER.warn("Bad value for {}.{}", module.getName(), setting.getName());
                    }
                }
            }

            if (entry.has("enabled")) module.setEnabled(entry.get("enabled").getAsBoolean());
        }
        current = profile;
        return true;
    }

    // turns a config from Michael's other client into one of ours, matching modules and settings by name
    public synchronized void installPreset(String profile, String resource) {
        File target = file(profile);
        if (target.isFile()) {
            try (Reader reader = Files.newBufferedReader(target.toPath(), StandardCharsets.UTF_8)) {
                JsonObject existing = new JsonParser().parse(reader).getAsJsonObject();
                // a profile saved by hand has no marker, leave it alone
                if (!existing.has(PRESET_MARKER) || existing.get(PRESET_MARKER).getAsString().equals(Tree.VERSION)) {
                    return;
                }
            } catch (Exception ignored) {
                return;
            }
        }
        JsonObject source;
        JsonObject engine;
        try (Reader reader = new java.io.InputStreamReader(ConfigManager.class.getResourceAsStream(resource), StandardCharsets.UTF_8);
             Reader extra = new java.io.InputStreamReader(ConfigManager.class.getResourceAsStream(resource.replace(".json", "-engine.json")), StandardCharsets.UTF_8)) {
            source = new JsonParser().parse(reader).getAsJsonObject();
            engine = new JsonParser().parse(extra).getAsJsonObject();
        } catch (Exception e) {
            Tree.LOGGER.error("Failed to read preset {}", resource, e);
            return;
        }
        java.util.Map<String, JsonObject> byName = new java.util.HashMap<>();
        for (java.util.Map.Entry<String, JsonElement> entry : source.entrySet()) {
            if (entry.getValue().isJsonObject()) {
                byName.put(norm(entry.getKey()), entry.getValue().getAsJsonObject());
            }
        }
        java.util.Map<String, String> alias = new java.util.HashMap<>();
        alias.put("antidebuff", "nodebuff");
        alias.put("esp", "playeresp");
        alias.put("fastmine", "fastmine");

        JsonObject root = new JsonObject();
        root.addProperty(PRESET_MARKER, Tree.VERSION);
        for (Module module : modules.getModules()) {
            String key = norm(module.getName());
            JsonObject theirs = byName.get(key);
            if (theirs == null && alias.containsKey(key)) theirs = byName.get(alias.get(key));
            JsonObject entry = new JsonObject();
            if (key.equals("clickgui")) {
                if (source.has("clickGuiKey")) entry.addProperty("key", source.get("clickGuiKey").getAsInt());
                root.add(module.getName(), entry);
                continue;
            }
            if (module instanceof PortModule) {
                root.add(module.getName(), engine.has(module.getName()) ? engine.get(module.getName()) : entry);
                continue;
            }
            if (theirs == null) {
                // not in their config, so off like it would be there
                if (!key.equals("hud")) entry.addProperty("enabled", false);
                root.add(module.getName(), entry);
                continue;
            }
            if (theirs.has("enabled")) entry.addProperty("enabled", theirs.get("enabled").getAsBoolean());
            // theirs is armed by its own key, ours is looking around whenever it's on
            if (key.equals("freelook")) {
                entry.addProperty("enabled", false);
                entry.addProperty("key", theirs.getAsJsonObject("settings").get("Key").getAsInt());
                root.add(module.getName(), entry);
                continue;
            }
            if (theirs.has("key")) entry.addProperty("key", theirs.get("key").getAsInt());
            if (theirs.has("hud")) entry.addProperty("hidden", !theirs.get("hud").getAsBoolean());
            JsonObject settings = new JsonObject();
            JsonObject values = theirs.has("settings") ? theirs.getAsJsonObject("settings") : new JsonObject();
            java.util.Map<String, JsonElement> valueByName = new java.util.HashMap<>();
            values.entrySet().forEach(e -> valueByName.put(norm(e.getKey()), e.getValue()));
            for (Setting<?> setting : module.getSettings()) {
                JsonElement converted = convert(setting, valueByName);
                if (converted != null) settings.add(setting.getId(), converted);
            }
            entry.add("settings", settings);
            root.add(module.getName(), entry);
        }
        File temp = new File(target.getPath() + ".tmp");
        try (Writer writer = Files.newBufferedWriter(temp.toPath(), StandardCharsets.UTF_8)) {
            GSON.toJson(root, writer);
        } catch (IOException e) {
            Tree.LOGGER.error("Failed to write preset {}", profile, e);
            return;
        }
        if (target.exists() && !target.delete() || !temp.renameTo(target)) {
            Tree.LOGGER.error("Failed to replace preset {}", profile);
        }
    }

    private static JsonElement convert(Setting<?> setting, java.util.Map<String, JsonElement> values) {
        String name = norm(setting.getName());
        try {
            if (setting instanceof me.horse.setting.RangeSetting) {
                JsonElement low = values.get(name + "min");
                JsonElement high = values.get(name + "max");
                if (low == null || high == null) return null;
                com.google.gson.JsonArray array = new com.google.gson.JsonArray();
                array.add(new com.google.gson.JsonPrimitive(low.getAsDouble()));
                array.add(new com.google.gson.JsonPrimitive(high.getAsDouble()));
                return array;
            }
            JsonElement value = values.get(name);
            if (value == null || !value.isJsonPrimitive()) return null;
            com.google.gson.JsonPrimitive primitive = value.getAsJsonPrimitive();
            if (setting instanceof me.horse.setting.BooleanSetting) {
                return new com.google.gson.JsonPrimitive(primitive.isBoolean() ? primitive.getAsBoolean() : primitive.getAsDouble() > 0);
            }
            if (setting instanceof me.horse.setting.NumberSetting) {
                return primitive.isNumber() ? primitive : null;
            }
            if (setting instanceof me.horse.setting.ModeSetting) {
                String wanted = norm(primitive.getAsString());
                for (String mode : ((me.horse.setting.ModeSetting) setting).getModes()) {
                    if (norm(mode).equals(wanted)) return new com.google.gson.JsonPrimitive(mode);
                }
                return null;
            }
            if (setting instanceof me.horse.setting.ColorSetting) {
                String text = primitive.getAsString();
                return text.startsWith("#") ? primitive : null;
            }
            if (setting instanceof me.horse.setting.StringSetting) {
                return primitive.isString() ? primitive : null;
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private static String norm(String name) {
        return name.toLowerCase().replaceAll("[^a-z0-9]", "");
    }

    public void saveCurrent() {
        save(current);
    }

    public boolean delete(String profile) {
        return !profile.equals(current) && file(profile).delete();
    }

    public String getCurrent() {
        return current;
    }

    public List<String> getProfiles() {
        File[] files = directory.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null) {
            return Collections.emptyList();
        }
        return Arrays.stream(files)
                .map(f -> f.getName().substring(0, f.getName().length() - 5))
                .sorted()
                .collect(Collectors.toList());
    }

    private File file(String profile) {
        return new File(directory, profile + ".json");
    }
}
