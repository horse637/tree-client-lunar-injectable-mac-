package me.horse.ui.window;

import me.horse.Tree;
import me.horse.config.ConfigManager;
import me.horse.ui.Theme;
import me.horse.ui.render.Colors;
import me.horse.ui.render.Fonts;
import me.horse.ui.render.Icons;
import me.horse.ui.render.Render2D;
import me.horse.ui.render.TextRenderer;
import me.horse.ui.render.Ui;
import me.horse.ui.widget.Buttons;
import me.horse.ui.widget.TextField;

import java.util.ArrayList;
import java.util.List;

final class ConfigPage implements Page {
    private static final float ROW = 42;

    private final ConfigManager configs = Tree.get().getConfigManager();
    private final TextField name = new TextField("Name a new config", Icons.PLUS, 24).onSubmit(s -> create());
    private final List<Hit> hits = new ArrayList<>();

    @Override
    public String title() {
        return "Configs";
    }

    @Override
    public String subtitle() {
        return "Active: " + configs.getCurrent();
    }

    @Override
    public String hint() {
        return "Saved in .minecraft/tree/configs";
    }

    @Override
    public float render(float x, float y, float width, float mx, float my) {
        hits.clear();
        name.render(x, y, width - 92, 28, mx, my);
        Buttons.text("Create", x + width - 84, y, 84, 28, true, mx, my);
        hits.add(new Hit(x + width - 84, y, 84, 28, this::create));

        float cy = y + 40;
        TextRenderer font = Fonts.medium(10);
        for (String profile : configs.getProfiles()) {
            boolean active = profile.equals(configs.getCurrent());
            boolean hover = Ui.inside(mx, my, x, cy, width, ROW);
            float mid = cy + ROW / 2;
            Render2D.rect(x, cy, width, ROW, 9, hover ? Theme.CARD_HOVER : Theme.CARD);
            if (active) Render2D.gradient(x, cy, width, ROW, 9, Theme.accent(0.12f), Theme.accent(0));

            Fonts.icons(11).icon(Icons.FOLDER, x + 20, mid, active ? Theme.accent() : Theme.MUTED);
            float tw = font.drawMid(profile, x + 36, mid, Theme.TEXT);
            if (active) {
                TextRenderer badge = Fonts.semibold(7.5f);
                float bw = badge.width("ACTIVE") + 10;
                Render2D.rect(x + 44 + tw, mid - 6.5f, bw, 13, 4, Theme.accent(0.16f));
                badge.drawCenter("ACTIVE", x + 44 + tw + bw / 2, mid, Theme.accent());
            }

            float right = x + width - 14;
            if (!active) {
                float bx = right - 12;
                Buttons.icon(Icons.TRASH, bx, mid, 10, true, mx, my);
                hits.add(new Hit(bx - 10, mid - 10, 20, 20, () -> configs.delete(profile)));
                right = bx - 18;
            }
            float sx = right - 12;
            Buttons.icon(Icons.SAVE, sx, mid, 10, false, mx, my);
            hits.add(new Hit(sx - 10, mid - 10, 20, 20, () -> configs.save(profile)));
            right = sx - 20;

            if (!active) {
                Buttons.text("Load", right - 52, mid - 11, 52, 22, false, mx, my);
                hits.add(new Hit(right - 52, mid - 11, 52, 22, () -> configs.load(profile)));
            }
            cy += ROW + 6;
        }
        return cy - y - 6;
    }

    private void create() {
        String n = name.getText().replaceAll("[^A-Za-z0-9 _-]", "").trim();
        if (n.isEmpty()) return;
        configs.save(n);
        name.setText("");
        name.unfocus();
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (name.mouseDown(mx, my, button)) return true;
        if (button != 0) return false;
        for (Hit hit : new ArrayList<>(hits)) {
            if (Ui.inside(mx, my, hit.x, hit.y, hit.w, hit.h)) {
                hit.action.run();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean keyTyped(char c, int key) {
        return name.keyTyped(c, key);
    }

    private static final class Hit {
        final float x, y, w, h;
        final Runnable action;

        Hit(float x, float y, float w, float h, Runnable action) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.action = action;
        }
    }
}
