package me.horse.ui.widget;

import me.horse.setting.BooleanSetting;
import me.horse.ui.Theme;
import me.horse.ui.render.Animation;
import me.horse.ui.render.Fonts;
import me.horse.ui.render.TextRenderer;

import java.util.function.BooleanSupplier;

public final class ToggleWidget extends Widget {
    private final String label;
    private final BooleanSupplier state;
    private final Runnable toggle;
    private final BooleanSupplier visible;
    private final Animation on;
    private final Animation hover = new Animation(0, 16);

    public ToggleWidget(BooleanSetting setting) {
        this(setting.getName(), setting::isEnabled, setting::toggle, setting::isVisible);
    }

    public ToggleWidget(String label, BooleanSupplier state, Runnable toggle) {
        this(label, state, toggle, () -> true);
    }

    private ToggleWidget(String label, BooleanSupplier state, Runnable toggle, BooleanSupplier visible) {
        this.label = label;
        this.state = state;
        this.toggle = toggle;
        this.visible = visible;
        this.on = new Animation(state.getAsBoolean() ? 1 : 0, 16);
    }

    @Override
    public float height() {
        return 15;
    }

    @Override
    public void render(float mx, float my) {
        on.set(state.getAsBoolean());
        hover.set(hovered(mx, my));
        TextRenderer font = Fonts.regular(8.5f);
        font.drawMid(font.trim(label, width - Switch.WIDTH - 10), x, y + 7.5f, Theme.SUB);
        Switch.draw(x + width - Switch.WIDTH, y + 7.5f - Switch.HEIGHT / 2, on.get(), hover.get());
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button == 0 && hovered(mx, my)) {
            toggle.run();
            return true;
        }
        return false;
    }

    @Override
    public boolean isVisible() {
        return visible.getAsBoolean();
    }
}
