package me.horse.module.impl.render;

import me.horse.event.Listener;
import me.horse.event.Subscribe;
import me.horse.event.impl.Render2DEvent;
import me.horse.module.Category;
import me.horse.module.Module;
import me.horse.module.ModuleInfo;
import me.horse.setting.BooleanSetting;
import me.horse.setting.ModeSetting;
import me.horse.setting.NumberSetting;
import me.horse.ui.hud.HudRenderer;

@ModuleInfo(name = "HUD", description = "Watermark and module list", category = Category.RENDER, enabled = true, hidden = true)
public final class HudModule extends Module {
    public final BooleanSetting watermark = register(new BooleanSetting("Watermark", true));
    public final BooleanSetting arrayList = register(new BooleanSetting("Array List", true));
    public final ModeSetting style = register(new ModeSetting("Style", "Modern", "Modern", "Panel", "Minimal"));
    public final ModeSetting color = register(new ModeSetting("Color", "Gradient", "Accent", "Gradient", "Rainbow", "White"));
    public final ModeSetting bar = register(new ModeSetting("Bar", "Right", "Right", "Left", "None"));
    public final BooleanSetting lowercase = register(new BooleanSetting("Lowercase", true));
    public final BooleanSetting suffixes = register(new BooleanSetting("Suffixes", true));
    public final BooleanSetting background = register(new BooleanSetting("Background", true));
    public final NumberSetting opacity = register(new NumberSetting("Opacity", 0.55, 0, 1, 0.05));
    public final NumberSetting scale = register(new NumberSetting("Scale", 1, 0.6, 1.6, 0.05));

    private final HudRenderer renderer = new HudRenderer(this);

    @Subscribe
    private final Listener<Render2DEvent> onRender = event -> {
        if (!mc.gameSettings.showDebugInfo) {
            renderer.render(event.getResolution());
        }
    };
}
