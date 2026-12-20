package me.horse.ui.window;

import me.horse.Tree;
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
import me.horse.ui.widget.SettingList;
import me.horse.ui.widget.TextField;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ChatAllowedCharacters;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.IntSupplier;
import java.util.stream.Collectors;

public final class WindowScreen extends TreeScreen {
    private static final float WIDTH = 640;
    private static final float HEIGHT = 410;
    private static final float SIDEBAR = 168;
    private static final float ITEM = 22;
    private static final float TOP = 50;
    private static final float PANEL = 0.47f;

    private final List<Nav> nav = new ArrayList<>();
    private final Map<Module, ModuleRow> rows = new HashMap<>();
    private final TextField search = new TextField("Search modules", Icons.SEARCH, 32);
    private final Page results;
    private final Animation selector = new Animation(0, 18);
    private final Animation selectorAlpha = new Animation(1, 16);
    private final Animation pageIn = new Animation(1, 12);
    private final Animation scroll = new Animation(0, 16);
    private final Animation panel = new Animation(0, 14);
    private final Animation panelScroll = new Animation(0, 16);
    private final Map<Module, SettingList> settingLists = new HashMap<>();
    private final Map<Module, BindWidget> binds = new HashMap<>();

    private Nav selected;
    private Page shown;
    private float scrollTarget, maxScroll;
    private float panelTarget, panelMax, panelX;
    private Module open, lastOpen;
    private float offsetX, offsetY, dragX, dragY;
    private boolean dragging;
    private float wx, wy, ww, wh;

    public WindowScreen() {
        for (Category category : Category.values()) {
            Page page = new ModulePage(category::getDisplayName, () -> modules(category), this::row, false);
            nav.add(new Nav(Icons.of(category), category.getDisplayName(), page, () -> enabled(category), false));
        }
        nav.add(new Nav(Icons.FOLDER, "Configs", new ConfigPage(), null, true));
        HudModule hud = Tree.get().getModuleManager().get(HudModule.class);
        nav.add(new Nav(Icons.PALETTE, "Appearance", new AppearancePage(gui, hud), null, true));
        selected = nav.get(0);
        results = new ModulePage(() -> "Search", this::searchResults, this::row, true);
    }

    @Override
    protected boolean isStyle(ClickGuiModule gui) {
        return gui.style.is("Window");
    }

    @Override
    protected void onOpen() {
        dragging = false;
    }

    private ModuleRow row(Module module) {
        return rows.computeIfAbsent(module, m -> new ModuleRow(m, this::openSettings, () -> open == m));
    }

    private void openSettings(Module module) {
        open = open == module ? null : module;
        if (open != null) {
            lastOpen = open;
            panelTarget = 0;
            panelScroll.snap(0);
        }
    }

    private int enabled(Category category) {
        return (int) modules(category).stream().filter(Module::isEnabled).count();
    }

    private List<Module> searchResults() {
        String query = search.getText().trim().toLowerCase(Locale.ROOT);
        return Arrays.stream(Category.values())
                .flatMap(c -> modules(c).stream())
                .filter(m -> m.getName().toLowerCase(Locale.ROOT).contains(query)
                        || m.getDescription().toLowerCase(Locale.ROOT).contains(query))
                .collect(Collectors.toList());
    }

    private boolean searching() {
        return !search.getText().trim().isEmpty();
    }

    private Page page() {
        return searching() ? results : selected.page;
    }

    @Override
    protected void render(float mx, float my) {
        ww = Math.min(WIDTH, vw - 40);
        wh = Math.min(HEIGHT, vh - 40);
        if (dragging) {
            offsetX = mx - dragX;
            offsetY = my - dragY;
        }
        offsetX = Ui.clamp(offsetX, -(vw - ww) / 2 - ww * 0.6f, (vw - ww) / 2 + ww * 0.6f);
        offsetY = Ui.clamp(offsetY, -(vh - wh) / 2, (vh - wh) / 2 + wh * 0.7f);
        wx = Ui.snap((vw - ww) / 2 + offsetX);
        wy = Ui.snap((vh - wh) / 2 + offsetY + (1 - fade.get()) * 12);

        Render2D.shadow(wx, wy + 6, ww, wh, 14, 30, 0xA0000000);
        Render2D.rect(wx, wy, ww, wh, 12, Theme.WINDOW);
        sidebar(mx, my);
        main(mx, my);
        Render2D.outline(wx, wy, ww, wh, 12, Ui.px(1), 0x12FFFFFF);
        tooltip();
    }

    private void tooltip() {
        String tip = ModuleRow.tooltip;
        ModuleRow.tooltip = null;
        if (tip == null || tip.isEmpty()) return;
        TextRenderer font = Fonts.regular(8);
        float w = font.width(tip) + 12, h = 15;
        float tx = Math.min(ModuleRow.tipX + 8, vw - w - 4), ty = ModuleRow.tipY - h - 4;
        Render2D.shadow(tx, ty + 2, w, h, 4, 8, 0x80000000);
        Render2D.rect(tx, ty, w, h, 4, 0xFF1A1B20);
        Render2D.outline(tx, ty, w, h, 4, Ui.px(1), Theme.LINE);
        font.drawMid(tip, tx + 6, ty + h / 2, Theme.SUB);
    }

    private void sidebar(float mx, float my) {
        Render2D.rect(wx, wy, SIDEBAR, wh, 12, 0, 0, 12, Theme.SIDEBAR);
        Render2D.rect(wx + SIDEBAR - Ui.px(1), wy, Ui.px(1), wh, 0, Theme.LINE);

        float by = wy + 25;
        Render2D.shadow(wx + 16.5f, by - 3.5f, 7, 7, 3.5f, 5, Theme.accent(0.5f));
        Render2D.circle(wx + 20, by, 3.5f, Theme.accent());
        float tw = Fonts.semibold(12).drawMid(Tree.NAME, wx + 30, by, Theme.TEXT);
        Fonts.regular(8).drawMid(Tree.VERSION, wx + 35 + tw, by + 0.5f, Theme.FAINT);

        search.render(wx + 12, wy + 40, SIDEBAR - 24, 21, mx, my);

        float y = wy + 76;
        section("MODULES", y);
        y += 12;
        boolean client = false;
        for (Nav n : nav) {
            if (n.client && !client) {
                client = true;
                y += 10;
                section("CLIENT", y);
                y += 12;
            }
            n.y = y;
            y += ITEM + 2;
        }

        float sa = selectorAlpha.set(!searching()).get();
        selector.set(selected.y - wy);
        if (Math.abs(selector.target() - selector.get()) > 200) selector.snap(selected.y - wy);
        float sy = wy + selector.get();
        if (sa > 0.01f) {
            Render2D.rect(wx + 8, sy, SIDEBAR - 16, ITEM, 7, Theme.accent(0.13f * sa));
            Render2D.rect(wx + 8, sy + 7, 2.5f, ITEM - 14, 1.25f, Theme.accent(sa));
        }

        TextRenderer label = Fonts.medium(9);
        for (Nav n : nav) {
            boolean active = n == selected && !searching();
            boolean hot = Ui.inside(mx, my, wx + 8, n.y, SIDEBAR - 16, ITEM);
            float h = n.hover.set(hot && !active).get();
            if (h > 0.01f) Render2D.rect(wx + 8, n.y, SIDEBAR - 16, ITEM, 7, Colors.withAlpha(0xFFFFFF, 0.035f * h));
            float mid = n.y + ITEM / 2;
            int color = active ? Theme.TEXT : Colors.mix(Theme.MUTED, Theme.SUB, h);
            Fonts.icons(10).icon(n.icon, wx + 25, mid, active ? Theme.accent() : color);
            label.drawMid(n.label, wx + 38, mid, color);
            if (n.count != null) {
                int count = n.count.getAsInt();
                if (count > 0) Fonts.regular(8).drawRight(String.valueOf(count), wx + SIDEBAR - 20, mid, Theme.FAINT);
            }
        }

        float fy = wy + wh - 46;
        Render2D.line(wx + 12, fy, SIDEBAR - 24, Theme.LINE);
        String user = mc.getSession().getUsername();
        float ay = fy + 23;
        Render2D.circle(wx + 26, ay, 10, Theme.FIELD);
        Fonts.semibold(9).drawCenter(user.substring(0, 1).toUpperCase(Locale.ROOT), wx + 26, ay, Theme.accent());
        float max = SIDEBAR - 54;
        TextRenderer name = Fonts.medium(9.5f);
        name.drawMid(name.trim(user, max), wx + 42, ay - 5.5f, Theme.TEXT);
        TextRenderer sub = Fonts.regular(8);
        sub.drawMid(sub.trim("Config: " + Tree.get().getConfigManager().getCurrent(), max), wx + 42, ay + 6, Theme.MUTED);
    }

    private void section(String text, float y) {
        Fonts.semibold(7).drawTracked(text, wx + 20, y, 0.9f, Theme.FAINT);
    }

    private void main(float mx, float my) {
        Page page = page();
        if (page != shown) {
            shown = page;
            pageIn.snap(0);
            pageIn.set(1);
            scroll.snap(0);
            scrollTarget = 0;
        }
        float p = pageIn.get();
        float pw = panel.set(open != null).get();
        float mainW = ww - SIDEBAR;
        panelX = wx + ww - mainW * PANEL * pw;
        float left = wx + SIDEBAR + 16, right = panelX - 16;
        float listRight = wx + ww - mainW * PANEL * pw;

        Render2D.pushAlpha(p);
        Fonts.semibold(13).draw(page.title(), left, wy + 18, Theme.TEXT);
        TextRenderer sub = Fonts.regular(8);
        sub.draw(page.subtitle(), left, wy + 34, Theme.MUTED);
        String hint = page.hint();
        if (hint != null && pw < 0.5f) Fonts.regular(7.5f).drawRight(hint, right, wy + 34 + sub.cap() / 2, Colors.withAlpha(Theme.FAINT, 1 - pw * 2));
        Render2D.popAlpha();
        Render2D.line(left, wy + TOP - 1, right - left, Theme.LINE);

        float lx = left, ly = wy + TOP, lw = right - left, lh = wh - TOP - 8;
        boolean inside = Ui.inside(mx, my, wx + SIDEBAR, ly, listRight - wx - SIDEBAR, lh);
        float s = scroll.set(scrollTarget).get();

        Render2D.pushScissor(wx + SIDEBAR, ly, listRight - wx - SIDEBAR, lh);
        Render2D.pushAlpha(p);
        float content = page.render(lx, Ui.snap(ly + 8 - s + (1 - p) * 10), lw, inside ? mx : -1e4f, inside ? my : -1e4f) + 16;
        Render2D.popAlpha();
        Render2D.popScissor();

        maxScroll = Math.max(0, content - lh);
        scrollTarget = Ui.clamp(scrollTarget, 0, maxScroll);

        float fx = wx + SIDEBAR, fw = listRight - wx - SIDEBAR - Ui.px(1);
        if (s > 1) Render2D.gradientV(fx, ly, fw, 16, 0, Theme.WINDOW, Colors.withAlpha(Theme.WINDOW, 0));
        if (s < maxScroll - 1) Render2D.gradientV(fx, ly + lh - 16, fw, 16, 0, Colors.withAlpha(Theme.WINDOW, 0), Theme.WINDOW);
        if (maxScroll > 0) {
            float track = lh - 16;
            float bar = Math.max(24, track * lh / content);
            float by = ly + 8 + (track - bar) * Ui.clamp(s / maxScroll, 0, 1);
            Render2D.rect(listRight - 7, by, 2.5f, bar, 1.25f, inside ? 0x33FFFFFF : 0x1AFFFFFF);
        }
        if (pw > 0.01f && lastOpen != null) settingsPanel(lastOpen, pw, mx, my);
    }

    private SettingList settingsOf(Module module) {
        return settingLists.computeIfAbsent(module, SettingList::of);
    }

    private void settingsPanel(Module module, float pw, float mx, float my) {
        float px = panelX, pwid = wx + ww - px;
        Render2D.pushScissor(px, wy, pwid, wh);
        Render2D.pushAlpha(pw);
        Render2D.rect(px, wy, pwid, wh, 0, 12, 12, 0, Theme.SIDEBAR);
        Render2D.rect(px, wy, Ui.px(1), wh, 0, Theme.LINE);

        float left = px + 14, inner = (wx + ww) - 14 - left;
        boolean backHot = Ui.inside(mx, my, left - 4, wy + 12, 14, 16);
        GlStateManager.pushMatrix();
        GlStateManager.translate(Ui.snap(left + 2), Ui.snap(wy + 20), 0);
        GlStateManager.rotate(180, 0, 0, 1);
        Fonts.icons(8).icon(Icons.CHEVRON_RIGHT, 0, 0, backHot ? Theme.TEXT : Theme.MUTED);
        GlStateManager.popMatrix();
        TextRenderer title = Fonts.semibold(11);
        title.drawMid(title.trim(module.getName(), inner - 20), left + 12, wy + 20, Theme.TEXT);
        TextRenderer desc = Fonts.regular(7.5f);
        desc.drawMid(desc.trim(module.getDescription(), inner), left, wy + 36, Theme.MUTED);
        Render2D.line(left, wy + TOP - 1, inner, Theme.LINE);

        float ly = wy + TOP, lh = wh - TOP - 8;
        boolean inside = Ui.inside(mx, my, px, ly, pwid, lh);
        float s = panelScroll.set(panelTarget).get();
        BindWidget bind = binds.computeIfAbsent(module, BindWidget::new);
        SettingList list = settingsOf(module);
        Render2D.pushScissor(px, ly, pwid, lh);
        float y0 = Ui.snap(ly + 8 - s);
        float imx = inside ? mx : -1e4f, imy = inside ? my : -1e4f;
        bind.layout(left, y0, inner);
        bind.render(imx, imy);
        list.render(left, y0 + bind.height() + 6, inner, imx, imy);
        Render2D.popScissor();
        float content = bind.height() + 6 + list.height() + 16;
        panelMax = Math.max(0, content - lh);
        panelTarget = Ui.clamp(panelTarget, 0, panelMax);
        if (panelMax > 0) {
            float track = lh - 16;
            float bar = Math.max(20, track * lh / content);
            float by = ly + 8 + (track - bar) * Ui.clamp(s / panelMax, 0, 1);
            Render2D.rect(wx + ww - 6, by, 2.5f, bar, 1.25f, inside ? 0x33FFFFFF : 0x1AFFFFFF);
        }
        Render2D.popAlpha();
        Render2D.popScissor();
    }

    private boolean panelOpen() {
        return open != null && panel.get() > 0.9f;
    }

    @Override
    protected void mouseDown(float mx, float my, int button) {
        if (search.mouseDown(mx, my, button)) return;

        if (button == 0) {
            for (Nav n : nav) {
                if (Ui.inside(mx, my, wx + 8, n.y, SIDEBAR - 16, ITEM)) {
                    selected = n;
                    open = null;
                    search.setText("");
                    return;
                }
            }
        }

        if (panelOpen() && Ui.inside(mx, my, panelX, wy, wx + ww - panelX, wh)) {
            if (Ui.inside(mx, my, panelX, wy, wx + ww - panelX, TOP)) {
                if (button == 0 && mx < panelX + 30) open = null;
                return;
            }
            if (!binds.get(open).mouseDown(mx, my, button)) settingsOf(open).mouseDown(mx, my, button);
            return;
        }

        if (Ui.inside(mx, my, wx + SIDEBAR, wy + TOP, panelX - wx - SIDEBAR, wh - TOP - 8)) {
            page().mouseDown(mx, my, button);
            return;
        }

        boolean header = Ui.inside(mx, my, wx, wy, SIDEBAR, 40) || Ui.inside(mx, my, wx + SIDEBAR, wy, panelX - wx - SIDEBAR, TOP);
        if (button == 0 && header) {
            dragging = true;
            dragX = mx - offsetX;
            dragY = my - offsetY;
        }
    }

    @Override
    protected void mouseUp(float mx, float my, int button) {
        dragging = false;
        page().mouseUp(mx, my, button);
        if (lastOpen != null) settingsOf(lastOpen).mouseUp(mx, my, button);
    }

    @Override
    protected void scroll(float mx, float my, int dir) {
        if (panelOpen() && mx >= panelX) {
            panelTarget = Ui.clamp(panelTarget - dir * 36, 0, panelMax);
        } else if (Ui.inside(mx, my, wx + SIDEBAR, wy, ww - SIDEBAR, wh)) {
            scrollTarget = Ui.clamp(scrollTarget - dir * 36, 0, maxScroll);
        }
    }

    @Override
    protected boolean key(char c, int key) {
        if (open != null && settingsOf(open).keyTyped(c, key)) return true;
        if (key == Keyboard.KEY_ESCAPE && open != null) {
            open = null;
            return true;
        }
        if (key == Keyboard.KEY_ESCAPE && searching()) {
            search.setText("");
            search.unfocus();
            return true;
        }
        if (search.keyTyped(c, key)) return true;
        if (page().keyTyped(c, key)) return true;
        if (isCtrlKeyDown() && key == Keyboard.KEY_F) {
            search.focus();
            return true;
        }
        if (ChatAllowedCharacters.isAllowedCharacter(c) && c != ' ' && !isCtrlKeyDown()) {
            search.focus();
            return search.keyTyped(c, key);
        }
        return false;
    }

    private static final class Nav {
        final char icon;
        final String label;
        final Page page;
        final IntSupplier count;
        final boolean client;
        final Animation hover = new Animation(0, 16);
        float y;

        Nav(char icon, String label, Page page, IntSupplier count, boolean client) {
            this.icon = icon;
            this.label = label;
            this.page = page;
            this.count = count;
            this.client = client;
        }
    }
}
