package me.horse.port.module.impl.render.hud;

import java.awt.Color;
import me.horse.port.ui.hud.notification.NotificationBuilder;

public final class HUDModule {
    public static final HUDModule INSTANCE_ALT = new HUDModule();
    public static final Accent colorSetting = new Accent();
    public static final Accent secondary = new Accent();
    public static final Radiance radiance = new Radiance();
    public static Color animatedColor;
    public static java.util.function.IntSupplier accent = () -> 0xFF6FCF97;
    public final PlayerList playerList = new PlayerList();
    public final Notifications notifications = new Notifications();

    public static boolean isSecondaryActive() {
        return false;
    }

    public static Color getHudColor() {
        return colorSetting.getColor();
    }

    public static final class Accent {
        public Color getColor() {
            return new Color(accent.getAsInt(), true);
        }
    }

    public static final class Radiance {
        public Integer getValue() {
            return 0;
        }
    }

    public static final class PlayerList {
        public boolean needsSort, needsRebuild;

        public void relayout() {
        }

        public void updateColumns() {
        }

        public void onPlayerAdded(Object player) {
        }
    }

    public static final class Notifications {
        public void add(NotificationBuilder notification) {
            notification.show();
        }
    }
}
