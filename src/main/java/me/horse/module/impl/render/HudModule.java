package me.horse.module.impl.render;

import me.horse.event.Listener;
import me.horse.event.Subscribe;
import me.horse.event.impl.Render2DEvent;
import me.horse.module.Category;
import me.horse.module.Module;
import me.horse.module.ModuleInfo;
import me.horse.setting.BooleanSetting;
import me.horse.ui.hud.HudRenderer;

@ModuleInfo(name = "HUD", description = "Watermark and module list", category = Category.RENDER, enabled = true, hidden = true)
public final class HudModule extends Module {
    public final BooleanSetting watermark = register(new BooleanSetting("Watermark", true));
    public final BooleanSetting arrayList = register(new BooleanSetting("Array List", true));

    private final HudRenderer renderer = new HudRenderer(this);

    @Subscribe
    private final Listener<Render2DEvent> onRender = event -> {
        if (!mc.gameSettings.showDebugInfo) {
            renderer.render(event.getResolution());
        }
    };
}
