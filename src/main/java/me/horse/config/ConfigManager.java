package me.horse.config;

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
            module.getSettings().forEach(s -> settings.add(s.getName(), s.toJson()));
            entry.add("settings", settings);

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

            if (entry.has("settings")) {
                JsonObject settings = entry.getAsJsonObject("settings");
                for (Setting<?> setting : module.getSettings()) {
                    JsonElement value = settings.get(setting.getName());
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
