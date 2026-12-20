package me.horse.ui.dropdown;

import me.horse.Tree;
import me.horse.config.ConfigManager;
import me.horse.module.Category;
import me.horse.module.Module;
import me.horse.module.impl.render.ClickGuiModule;
import me.horse.module.impl.render.HudModule;
import me.horse.ui.Theme;
import me.horse.ui.TreeScreen;
import me.horse.ui.render.Animation;
import me.horse.ui.render.Colors;
import me.horse.ui.render.Fonts;
import me.horse.ui.render.Icons;
import me.horse.ui.render.Render2D;
import me.horse.ui.render.TextRenderer;
import me.horse.ui.render.Ui;
import me.horse.ui.widget.BindWidget;
import me.horse.ui.widget.Buttons;
import me.horse.ui.widget.SettingList;
import me.horse.ui.widget.TextField;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class DropdownScreen extends TreeScreen {
    private static final float NAV_W = 150;
    private static final float LIST_W = 200;
    private static final float GAP = 8;
    private static final float HEAD = 36;
    private static final float ITEM = 26;
    private static final float CONFIG_ROW = 26;

    private final List<Nav> nav = new ArrayList<>();
    private final Map<Module, Entry> entries = new HashMap<>();
    private final ConfigManager configs = Tree.get().getConfigManager();
    private final TextField configName = new TextField("New config", Icons.PLUS, 24).onSubmit(s -> createConfig());
    private final SettingList menuSettings;
    private final SettingList hudSettings;
    private final Animation selector = new Animation(0, 18);
    private final Animation listIn = new Animation(0, 14);
    private final Animation scroll = new Animation(0, 16);

    private Nav selected;
    private Nav shown;
    private float px = Float.NaN, py;
    private float dragX, dragY;
    private boolean dragging;
    private float scrollTarget, maxScroll;
    private float navX, navY, navH, listX, listH;

    public DropdownScreen() {
        for (Category category : Category.values()) {
            nav.add(new Nav(Icons.of(category), category.getDisplayName(), category, Kind.MODULES));
        }
        nav.add(new Nav(Icons.FOLDER, "Configs", null, Kind.CONFIGS));
        nav.add(new Nav(Icons.SLIDERS, "Appearance", null, Kind.APPEARANCE));
        selected = nav.get(0);
        menuSettings = SettingList.of(gui).add(new BindWidget(gui, "Menu key"));
        hudSettings = SettingList.of(Tree.get().getModuleManager().get(HudModule.class));
    }

    @Override
    protected boolean isStyle(ClickGuiModule gui) {
        return gui.style.is("Dropdown");
    }

    @Override
    protected void onOpen() {
        dragging = false;
        listIn.snap(0);
        listIn.set(1);
    }

    private Entry entry(Module module) {
        return entries.computeIfAbsent(module, Entry::new);
    }

    @Override
    protected void render(float mx, float my) {
        if (Float.isNaN(px)) {
            px = (vw - NAV_W - GAP - LIST_W) / 2;
            py = Math.max(24, vh * 0.16f);
        }
        if (dragging) {
            px = mx - dragX;
            py = my - dragY;
        }
        px = Ui.clamp(px, -NAV_W / 2, vw - NAV_W / 2);
        py = Ui.clamp(py, 0, vh - HEAD);
        navX = Ui.snap(px);
        navY = Ui.snap(py + (1 - fade.get()) * 12);

        renderNav(mx, my);
        renderList(mx, my);
    }

    private void renderNav(float mx, float my) {
        float x = navX, y = navY;
        long cats = nav.stream().filter(n -> n.kind == Kind.MODULES).count();
        navH = HEAD + 4 + cats * ITEM + 4 + 18 + 4 + (nav.size() - cats) * ITEM + 6;

        panel(x, y, NAV_W, navH);
        Render2D.shadow(x + 10.5f, y + HEAD / 2 - 3.5f, 7, 7, 3.5f, 5, Theme.accent(0.5f));
        Render2D.circle(x + 14, y + HEAD / 2, 3.5f, Theme.accent());
        Fonts.semibold(12).drawMid(Tree.NAME, x + 24, y + HEAD / 2, Theme.TEXT);
        Buttons.icon(Icons.SETTINGS, x + NAV_W - 18, y + HEAD / 2, 10, false, mx, my);

        float iy = y + HEAD + 4;
        boolean client = false;
        for (Nav n : nav) {
            if (n.kind != Kind.MODULES && !client) {
                client = true;
                iy += 4;
                Render2D.rect(x, iy, NAV_W, 18, 0, Theme.PANEL_HEAD);
                Fonts.semibold(7).drawTracked("CLIENT", x + 14, iy + 9 - Fonts.semibold(7).cap() / 2, 0.9f, Theme.FAINT);
                iy += 22;
            }
            n.y = iy;
            iy += ITEM;
        }

        selector.set(selected.y - y);
        if (Math.abs(selector.target() - selector.get()) > 300) selector.snap(selected.y - y);
        float sy = y + selector.get();
        Render2D.rect(x + 6, sy + 1, NAV_W - 12, ITEM - 2, 6, Colors.withAlpha(0xFFFFFF, 0.05f));
        Render2D.rect(x + 6, sy + 8, 2.5f, ITEM - 16, 1.25f, Theme.accent());

        TextRenderer label = Fonts.medium(9.5f);
        for (Nav n : nav) {
            boolean active = n == selected;
            boolean hot = Ui.inside(mx, my, x + 6, n.y, NAV_W - 12, ITEM);
            float h = n.hover.set(hot && !active).get();
            if (h > 0.01f) Render2D.rect(x + 6, n.y + 1, NAV_W - 12, ITEM - 2, 6, Colors.withAlpha(0xFFFFFF, 0.035f * h));
            float mid = n.y + ITEM / 2;
            int color = active ? Theme.TEXT : Colors.mix(Theme.MUTED, Theme.SUB, h);
            Fonts.icons(10).icon(n.icon, x + 21, mid, active ? Theme.accent() : color);
            label.drawMid(n.label, x + 34, mid, color);
            Fonts.icons(8).icon(Icons.CHEVRON_RIGHT, x + NAV_W - 16, mid, active ? Theme.accent() : Theme.FAINT);
            if (n.kind == Kind.CONFIGS) {
                TextRenderer small = Fonts.regular(7.5f);
                String profile = small.trim(configs.getCurrent(), 44);
                float bw = small.width(profile) + 10;
                Render2D.rect(x + NAV_W - 28 - bw, mid - 6.5f, bw, 13, 4, Theme.FIELD);
                small.drawCenter(profile, x + NAV_W - 28 - bw / 2, mid, Theme.MUTED);
            }
        }
        Render2D.outline(x, y, NAV_W, navH, 10, Ui.px(1), 0x12FFFFFF);
    }

    private void renderList(float mx, float my) {
        if (selected != shown) {
            shown = selected;
            listIn.snap(0);
            listIn.set(1);
            scroll.snap(0);
            scrollTarget = 0;
        }
        float a = listIn.get();
        float x = Ui.snap(navX + NAV_W + GAP - (1 - a) * 10), y = navY;
        listX = x;

        float content = contentHeight();
        float full = HEAD + 8 + content + 8;
        listH = Math.max(HEAD + 40, Math.min(full, vh - y - 16));
        float top = y + HEAD + 8, view = listH - HEAD - 16;
        maxScroll = Math.max(0, content - view);
        scrollTarget = Ui.clamp(scrollTarget, 0, maxScroll);
        float s = scroll.set(scrollTarget).get();

        Render2D.pushAlpha(a);
        panel(x, y, LIST_W, listH);
        Fonts.icons(10).icon(selected.icon, x + 18, y + HEAD / 2, Theme.accent());
        Fonts.semibold(11).drawMid(selected.label, x + 31, y + HEAD / 2, Theme.TEXT);
        if (selected.kind == Kind.MODULES) {
            List<Module> list = modules(selected.category);
            long on = list.stream().filter(Module::isEnabled).count();
            Fonts.regular(8).drawRight(on + "/" + list.size(), x + LIST_W - 14, y + HEAD / 2, Theme.FAINT);
        }

        boolean inside = Ui.inside(mx, my, x, y + HEAD, LIST_W, listH - HEAD);
        float hx = inside ? mx : -1e4f, hy = inside ? my : -1e4f;
        Render2D.pushScissor(x, y + HEAD, LIST_W, listH - HEAD);
        float cy = Ui.snap(top - s);
        switch (selected.kind) {
            case MODULES: renderModules(x, cy, hx, hy); break;
            case CONFIGS: renderConfigs(x, cy, hx, hy); break;
            case APPEARANCE: renderAppearance(x, cy, hx, hy); break;
        }
        Render2D.popScissor();

        if (maxScroll > 0) {
            float track = listH - HEAD - 12;
            float bar = Math.max(20, track * view / content);
            float by = y + HEAD + 6 + (track - bar) * Ui.clamp(s / maxScroll, 0, 1);
            Render2D.rect(x + LIST_W - 5, by, 2.5f, bar, 1.25f, inside ? 0x33FFFFFF : 0x1AFFFFFF);
        }
        Render2D.outline(x, y, LIST_W, listH, 10, Ui.px(1), 0x12FFFFFF);
        Render2D.popAlpha();
    }

    private void panel(float x, float y, float w, float h) {
        Render2D.shadow(x, y + 5, w, h, 10, 22, 0x99000000);
        Render2D.rect(x, y, w, h, 10, Theme.PANEL);
        Render2D.rect(x, y, w, HEAD, 10, 10, 0, 0, Theme.PANEL_HEAD);
        Render2D.line(x, y + HEAD - Ui.px(1), w, Theme.LINE);
    }

    private float contentHeight() {
        switch (selected.kind) {
            case MODULES:
                List<Module> list = modules(selected.category);
                if (list.isEmpty()) return 60;
                return (float) list.stream().mapToDouble(m -> entry(m).height()).sum();
            case CONFIGS:
                return 32 + configs.getProfiles().size() * CONFIG_ROW;
            default:
                return 14 + menuSettings.height() + 22 + 14 + hudSettings.height() + 4;
        }
    }

    private void renderModules(float x, float y, float mx, float my) {
        List<Module> list = modules(selected.category);
        if (list.isEmpty()) {
            Fonts.icons(16).icon(Icons.INBOX, x + LIST_W / 2, y + 18, Theme.FAINT);
            Fonts.regular(8.5f).drawCenter("Nothing here yet", x + LIST_W / 2, y + 42, Theme.MUTED);
            return;
        }
        for (Module module : list) {
            Entry entry = entry(module);
            entry.render(x, y, LIST_W, mx, my);
            y += entry.height();
        }
    }

    private void renderConfigs(float x, float y, float mx, float my) {
        configName.render(x + 10, y, LIST_W - 20, 24, mx, my);
        y += 32;
        TextRenderer font = Fonts.medium(9.5f);
        for (String profile : configs.getProfiles()) {
            boolean active = profile.equals(configs.getCurrent());
            boolean hot = Ui.inside(mx, my, x + 6, y, LIST_W - 12, CONFIG_ROW);
            float mid = y + CONFIG_ROW / 2;
            if (hot) Render2D.rect(x + 6, y + 1, LIST_W - 12, CONFIG_ROW - 2, 6, Colors.withAlpha(0xFFFFFF, 0.04f));
            Fonts.icons(9.5f).icon(active ? Icons.CHECK : Icons.FOLDER, x + 19, mid, active ? Theme.accent() : Theme.FAINT);
            font.drawMid(font.trim(profile, LIST_W - 90), x + 30, mid, active ? Theme.TEXT : Theme.SUB);
            if (hot) {
                Buttons.icon(Icons.SAVE, x + LIST_W - (active ? 18 : 40), mid, 9, false, mx, my);
                if (!active) Buttons.icon(Icons.TRASH, x + LIST_W - 18, mid, 9, true, mx, my);
            }
            y += CONFIG_ROW;
        }
    }

    private void renderAppearance(float x, float y, float mx, float my) {
        TextRenderer label = Fonts.semibold(7);
        label.drawTracked("MENU", x + 14, y, 0.9f, Theme.FAINT);
        menuSettings.render(x + 14, y + 14, LIST_W - 28, mx, my);
        y += 14 + menuSettings.height() + 22;
        label.drawTracked("HUD", x + 14, y, 0.9f, Theme.FAINT);
        hudSettings.render(x + 14, y + 14, LIST_W - 28, mx, my);
    }

    private void createConfig() {
        String n = configName.getText().replaceAll("[^A-Za-z0-9 _-]", "").trim();
        if (n.isEmpty()) return;
        configs.save(n);
        configName.setText("");
        configName.unfocus();
    }

    @Override
    protected void mouseDown(float mx, float my, int button) {
        configName.mouseDown(mx, my, button);
        float x = navX, y = navY;

        if (Ui.inside(mx, my, x, y, NAV_W, navH)) {
            if (button == 0 && Buttons.iconHit(x + NAV_W - 18, y + HEAD / 2, 10, mx, my)) {
                selected = nav.get(nav.size() - 1);
            } else if (button == 0 && my < y + HEAD) {
                startDrag(mx, my);
            } else if (button == 0) {
                nav.stream().filter(n -> Ui.inside(mx, my, x + 6, n.y, NAV_W - 12, ITEM)).findFirst().ifPresent(n -> selected = n);
            }
            return;
        }

        if (!Ui.inside(mx, my, listX, y, LIST_W, listH)) return;
        if (my < y + HEAD) {
            if (button == 0) startDrag(mx, my);
            return;
        }
        float cy = Ui.snap(y + HEAD + 8 - scroll.get());
        switch (selected.kind) {
            case MODULES:
                for (Module module : modules(selected.category)) {
                    if (entry(module).mouseDown(mx, my, button)) return;
                }
                break;
            case CONFIGS:
                if (button == 0) clickConfig(mx, my, cy + 32);
                break;
            case APPEARANCE:
                if (!menuSettings.mouseDown(mx, my, button)) hudSettings.mouseDown(mx, my, button);
                break;
        }
    }

    private void clickConfig(float mx, float my, float y) {
        for (String profile : configs.getProfiles()) {
            if (Ui.inside(mx, my, listX + 6, y, LIST_W - 12, CONFIG_ROW)) {
                boolean active = profile.equals(configs.getCurrent());
                float mid = y + CONFIG_ROW / 2;
                if (Buttons.iconHit(listX + LIST_W - (active ? 18 : 40), mid, 9, mx, my)) configs.save(profile);
                else if (!active && Buttons.iconHit(listX + LIST_W - 18, mid, 9, mx, my)) configs.delete(profile);
                else if (!active) configs.load(profile);
                return;
            }
            y += CONFIG_ROW;
        }
    }

    private void startDrag(float mx, float my) {
        dragging = true;
        dragX = mx - px;
        dragY = my - py;
    }

    @Override
    protected void mouseUp(float mx, float my, int button) {
        dragging = false;
        entries.values().forEach(e -> e.mouseUp(mx, my, button));
        menuSettings.mouseUp(mx, my, button);
        hudSettings.mouseUp(mx, my, button);
    }

    @Override
    protected void scroll(float mx, float my, int dir) {
        if (Ui.inside(mx, my, listX, navY, LIST_W, listH)) {
            scrollTarget = Ui.clamp(scrollTarget - dir * 32, 0, maxScroll);
        }
    }

    @Override
    protected boolean key(char c, int key) {
        if (entries.values().stream().anyMatch(e -> e.keyTyped(c, key))) return true;
        return configName.keyTyped(c, key);
    }

    private enum Kind {
        MODULES, CONFIGS, APPEARANCE
    }

    private static final class Nav {
        final char icon;
        final String label;
        final Category category;
        final Kind kind;
        final Animation hover = new Animation(0, 16);
        float y;

        Nav(char icon, String label, Category category, Kind kind) {
            this.icon = icon;
            this.label = label;
            this.category = category;
            this.kind = kind;
        }
    }
}
