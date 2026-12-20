package me.horse.ui.window;

import me.horse.module.Module;
import me.horse.ui.Theme;
import me.horse.ui.render.Fonts;
import me.horse.ui.render.Icons;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

final class ModulePage implements Page {
    private static final float GAP = 4;

    private final Supplier<String> title;
    private final Supplier<List<Module>> source;
    private final Function<Module, ModuleRow> rows;
    private final boolean search;
    private List<Module> shown = Collections.emptyList();

    ModulePage(Supplier<String> title, Supplier<List<Module>> source, Function<Module, ModuleRow> rows, boolean search) {
        this.title = title;
        this.source = source;
        this.rows = rows;
        this.search = search;
    }

    @Override
    public String title() {
        return title.get();
    }

    @Override
    public String subtitle() {
        List<Module> list = source.get();
        if (search) return list.size() + (list.size() == 1 ? " module found" : " modules found");
        if (list.isEmpty()) return "No modules yet";
        long on = list.stream().filter(Module::isEnabled).count();
        return on + " of " + list.size() + " enabled";
    }

    @Override
    public String hint() {
        return source.get().isEmpty() ? null : "Click to toggle  \u2022  Right-click for settings";
    }

    @Override
    public float render(float x, float y, float width, float mx, float my) {
        shown = source.get();
        if (shown.isEmpty()) {
            float cx = x + width / 2;
            Fonts.icons(20).icon(Icons.INBOX, cx, y + 70, Theme.FAINT);
            Fonts.medium(10.5f).drawCenter(search ? "No matches" : "Nothing here yet", cx, y + 100, Theme.SUB);
            Fonts.regular(8.5f).drawCenter(search ? "Try a shorter or different name"
                    : "Modules you add to this category show up here", cx, y + 115, Theme.MUTED);
            return 140;
        }
        float cy = y;
        for (Module module : shown) {
            ModuleRow row = rows.apply(module);
            row.layout(x, cy, width);
            row.render(mx, my);
            cy += ModuleRow.HEIGHT + GAP;
        }
        return cy - y - GAP;
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        return shown.stream().anyMatch(m -> rows.apply(m).mouseDown(mx, my, button));
    }

}
