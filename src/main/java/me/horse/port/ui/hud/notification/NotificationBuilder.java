package me.horse.port.ui.hud.notification;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;

public class NotificationBuilder {
    public String title;
    public List<String> parts = new ArrayList<>();
    public Object key;
    public Long duration;
    public Integer lifetimeSteps;
    public List<Object> actions = new ArrayList<>();
    public boolean clearable;

    public NotificationBuilder() {
    }

    public NotificationBuilder(String title) {
        this.title = title;
    }

    public void show() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;
        StringBuilder sb = new StringBuilder("\u00a72[Tree] \u00a7f");
        if (title != null && !title.isEmpty()) sb.append(title).append("\u00a77: ");
        for (String part : parts) sb.append(part);
        mc.thePlayer.addChatMessage(new ChatComponentText(sb.toString()));
    }

    public NotificationBuilder addText(String text, int color) {
        parts.add("\u00a77" + text);
        return this;
    }

    public NotificationBuilder append(String text) {
        parts.add("\u00a7a" + text + "\u00a77");
        return this;
    }

    public NotificationBuilder format(String pattern, Object... args) {
        StringBuilder out = new StringBuilder("\u00a77");
        int arg = 0;
        for (int i = 0; i < pattern.length(); i++) {
            char c = pattern.charAt(i);
            if (c == '{' && i + 1 < pattern.length() && pattern.charAt(i + 1) == '}') {
                out.append("\u00a7a").append(arg < args.length ? String.valueOf(args[arg++]) : "{}").append("\u00a77");
                i++;
            } else {
                out.append(c);
            }
        }
        parts.add(out.toString());
        return this;
    }
}
