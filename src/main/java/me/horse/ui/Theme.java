package me.horse.ui;

import me.horse.Tree;
import me.horse.module.impl.render.ClickGuiModule;
import me.horse.ui.render.Colors;

public final class Theme {
    public static final int[] PRESETS = {
            0xFF5B8CFF, 0xFF38BDF8, 0xFF2DD4A4, 0xFFA78BFA, 0xFFF472B6, 0xFFFB923C, 0xFFFACC15
    };

    public static final int WINDOW = 0xFF111215;
    public static final int SIDEBAR = 0xFF0C0D0F;
    public static final int PANEL = 0xFF131417;
    public static final int PANEL_HEAD = 0xFF0E0F11;
    public static final int CARD = 0xFF17181C;
    public static final int CARD_HOVER = 0xFF1C1D22;
    public static final int FIELD = 0xFF1F2026;
    public static final int FIELD_HOVER = 0xFF26272E;
    public static final int TRACK = 0xFF2A2C33;
    public static final int LINE = 0x14FFFFFF;
    public static final int HOVER = 0x0AFFFFFF;

    public static final int TEXT = 0xFFEDEEF1;
    public static final int SUB = 0xFFBCBFC7;
    public static final int MUTED = 0xFF868993;
    public static final int FAINT = 0xFF5C5F68;
    public static final int DANGER = 0xFFF26D6D;

    private static int accent = PRESETS[0];
    private static long last = System.nanoTime();

    private Theme() {
    }

    // eases towards the configured accent so swapping colors fades instead of snapping
    public static int accent() {
        ClickGuiModule gui = Tree.get().getModuleManager().get(ClickGuiModule.class);
        int target = gui == null ? PRESETS[0] : gui.accent.getRgb();
        long now = System.nanoTime();
        float dt = (now - last) / 1e9f;
        if (accent == target || dt < 0.005f) {
            if (accent == target) last = now;
            return accent;
        }
        last = now;
        int next = Colors.mix(accent, target, 1 - (float) Math.exp(-12 * Math.min(dt, 0.1f)));
        accent = next == accent || dt >= 0.1f ? target : next;
        return accent;
    }

    public static int accent(float alpha) {
        return Colors.withAlpha(accent(), alpha);
    }

    public static int onAccent() {
        return Colors.luminance(accent()) > 0.62f ? 0xFF111215 : 0xFFFFFFFF;
    }
}
