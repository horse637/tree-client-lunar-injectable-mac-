package me.horse.ui.window;

import me.horse.module.Module;
import me.horse.ui.Theme;
import me.horse.ui.render.Fonts;
import me.horse.ui.render.Render2D;
import me.horse.ui.widget.BindWidget;
import me.horse.ui.widget.SettingList;

import java.util.ArrayList;
import java.util.List;

final class AppearancePage implements Page {
    private final List<Card> cards = new ArrayList<>();

    AppearancePage(Module gui, Module hud) {
        cards.add(new Card("Menu", "Layout, accent color and size of this menu", SettingList.of(gui).add(new BindWidget(gui, "Menu key"))));
        cards.add(new Card("HUD", "What shows on screen while you play", SettingList.of(hud)));
    }

    @Override
    public String title() {
        return "Appearance";
    }

    @Override
    public String subtitle() {
        return "Make it yours";
    }

    @Override
    public float render(float x, float y, float width, float mx, float my) {
        float cy = y;
        for (Card card : cards) {
            float h = 46 + card.settings.height() + 14;
            Render2D.rect(x, cy, width, h, 9, Theme.CARD);
            Fonts.semibold(10.5f).draw(card.title, x + 14, cy + 13, Theme.TEXT);
            Fonts.regular(8.5f).draw(card.description, x + 14, cy + 27.5f, Theme.MUTED);
            card.settings.render(x + 14, cy + 46, width - 28, mx, my);
            cy += h + 8;
        }
        return cy - y - 8;
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        return cards.stream().anyMatch(c -> c.settings.mouseDown(mx, my, button));
    }

    @Override
    public void mouseUp(float mx, float my, int button) {
        cards.forEach(c -> c.settings.mouseUp(mx, my, button));
    }

    private static final class Card {
        final String title;
        final String description;
        final SettingList settings;

        Card(String title, String description, SettingList settings) {
            this.title = title;
            this.description = description;
            this.settings = settings;
        }
    }
}
