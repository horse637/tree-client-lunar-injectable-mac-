package me.horse.module.impl.render;

import me.horse.module.Category;
import me.horse.module.Module;
import me.horse.module.ModuleInfo;
import me.horse.setting.BooleanSetting;
import me.horse.setting.ColorSetting;
import me.horse.setting.ModeSetting;
import me.horse.setting.NumberSetting;
import me.horse.ui.Theme;
import me.horse.ui.TreeScreen;
import me.horse.ui.dropdown.DropdownScreen;
import me.horse.ui.window.WindowScreen;
import org.lwjgl.input.Keyboard;

@ModuleInfo(name = "ClickGUI", description = "Opens the module menu", category = Category.RENDER, key = Keyboard.KEY_RSHIFT, hidden = true)
public final class ClickGuiModule extends Module {
    public final ModeSetting style = register(new ModeSetting("Style", "Window", "Window", "Dropdown"));
    public final ColorSetting accent = register(new ColorSetting("Accent", Theme.PRESETS[0], Theme.PRESETS));
    public final NumberSetting scale = register(new NumberSetting("Scale", 1, 0.75, 1.5, 0.05).unit("x"));
    public final BooleanSetting showAll = register(new BooleanSetting("Show all modules", false));
    public final BooleanSetting dim = register(new BooleanSetting("Dim background", true));

    private WindowScreen window;
    private DropdownScreen dropdown;

    @Override
    protected void onEnable() {
        openMenu();
        setEnabled(false);
    }

    public void openMenu() {
        TreeScreen screen;
        if (style.is("Dropdown")) {
            screen = dropdown == null ? dropdown = new DropdownScreen() : dropdown;
        } else {
            screen = window == null ? window = new WindowScreen() : window;
        }
        mc.displayGuiScreen(screen);
    }
}
