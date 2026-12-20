package me.horse.ui.hud;

import me.horse.Tree;
import me.horse.module.Module;
import me.horse.module.impl.render.HudModule;
import me.horse.ui.Theme;
import me.horse.util.MC;
import me.horse.util.RenderUtil;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public final class HudRenderer implements MC {
    private final HudModule hud;

    public HudRenderer(HudModule hud) {
        this.hud = hud;
    }

    public void render(ScaledResolution sr) {
        FontRenderer font = mc.fontRendererObj;

        if (hud.watermark.isEnabled()) {
            font.drawStringWithShadow(Tree.NAME + " \u00a77" + Tree.VERSION, 4, 4, Theme.accent());
        }

        if (hud.arrayList.isEnabled()) {
            List<String> names = Tree.get().getModuleManager().enabled()
                    .filter(m -> !m.isHidden())
                    .map(Module::getDisplayName)
                    .sorted(Comparator.comparingInt(font::getStringWidth).reversed())
                    .collect(Collectors.toList());

            int width = sr.getScaledWidth();
            int y = 2;
            for (int i = 0; i < names.size(); i++) {
                String name = names.get(i);
                int textWidth = font.getStringWidth(name);
                int x = width - textWidth - 3;
                RenderUtil.rect(x - 2, y - 1, textWidth + 5, font.FONT_HEIGHT + 2, 0x90000000);
                RenderUtil.rect(width - 1, y - 1, 1, font.FONT_HEIGHT + 2, Theme.accent());
                font.drawStringWithShadow(name, x, y, RenderUtil.rainbow(i * 150L, 0.45f, 1f));
                y += font.FONT_HEIGHT + 2;
            }
        }
    }
}
