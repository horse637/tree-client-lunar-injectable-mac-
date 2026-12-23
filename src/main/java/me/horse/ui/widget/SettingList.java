package me.horse.ui.widget;

import me.horse.setting.KeySetting;
import me.horse.module.Module;
import me.horse.setting.BooleanSetting;
import me.horse.setting.ColorSetting;
import me.horse.setting.ModeSetting;
import me.horse.setting.NumberSetting;
import me.horse.setting.RangeSetting;
import me.horse.setting.Setting;
import me.horse.setting.StringSetting;
import me.horse.ui.render.Animation;
import me.horse.ui.render.Render2D;

import java.util.ArrayList;
import java.util.List;

// stacks widgets vertically. hidden settings collapse smoothly instead of popping
public final class SettingList {
    private static final float GAP = 5;

    private final List<Widget> widgets = new ArrayList<>();
    private final List<Animation> shown = new ArrayList<>();

    public static SettingList of(Module module) {
        SettingList list = new SettingList();
        HeaderWidget header = null;
        String group = null;
        for (Setting<?> s : module.getSettings()) {
            Widget w = create(s);
            if (w == null) continue;
            // ungrouped settings after a group land under "Other"
            String g = s.getGroup() != null ? s.getGroup() : group == null ? null : "Other";
            if (g != null && !g.equals(group)) {
                header = new HeaderWidget(g);
                list.add(header);
            }
            group = g;
            if (header != null) header.members.add(w);
            list.add(w);
        }
        return list;
    }

    public static Widget create(Setting<?> setting) {
        if (setting instanceof BooleanSetting) return new ToggleWidget((BooleanSetting) setting);
        if (setting instanceof NumberSetting) return new SliderWidget((NumberSetting) setting);
        if (setting instanceof RangeSetting) return new RangeWidget((RangeSetting) setting);
        if (setting instanceof ModeSetting) return new ModeWidget((ModeSetting) setting);
        if (setting instanceof ColorSetting) return new ColorWidget((ColorSetting) setting);
        if (setting instanceof StringSetting) return new TextWidget((StringSetting) setting);
        if (setting instanceof KeySetting) return new BindWidget((KeySetting) setting);
        return null;
    }

    public SettingList add(Widget widget) {
        widgets.add(widget);
        shown.add(new Animation(widget.isVisible() ? 1 : 0, 16));
        return this;
    }

    public boolean isEmpty() {
        return widgets.isEmpty();
    }

    public float height() {
        float h = 0;
        for (int i = 0; i < widgets.size(); i++) {
            h += (widgets.get(i).height() + GAP) * shown.get(i).get();
        }
        return Math.max(0, h - GAP);
    }

    public void render(float x, float y, float width, float mx, float my) {
        float cy = y;
        for (int i = 0; i < widgets.size(); i++) {
            Widget w = widgets.get(i);
            float s = shown.get(i).set(w.isVisible()).get();
            if (s <= 0.01f) continue;
            w.layout(x, cy, width);
            float h = w.height();
            if (s < 1) {
                Render2D.pushScissor(x - 10, cy, width + 20, h * s);
                Render2D.pushAlpha(s);
            }
            w.render(mx, my);
            if (s < 1) {
                Render2D.popAlpha();
                Render2D.popScissor();
            }
            cy += (h + GAP) * s;
        }
    }

    public boolean mouseDown(float mx, float my, int button) {
        for (int i = 0; i < widgets.size(); i++) {
            if (shown.get(i).get() > 0.5f && widgets.get(i).mouseDown(mx, my, button)) return true;
        }
        return false;
    }

    public void mouseUp(float mx, float my, int button) {
        widgets.forEach(w -> w.mouseUp(mx, my, button));
    }

    public boolean keyTyped(char c, int key) {
        return widgets.stream().anyMatch(w -> w.keyTyped(c, key));
    }
}
