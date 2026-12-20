package me.horse.module.impl.render;

import me.horse.event.Listener;
import me.horse.event.Subscribe;
import me.horse.event.impl.Render2DEvent;
import me.horse.event.impl.Render3DEvent;
import me.horse.module.Category;
import me.horse.module.Module;
import me.horse.module.ModuleInfo;
import me.horse.setting.BooleanSetting;
import me.horse.setting.ColorSetting;
import me.horse.setting.ModeSetting;
import me.horse.setting.NumberSetting;
import me.horse.setting.RangeSetting;
import me.horse.util.Render3D;
import me.horse.util.RenderUtil;
import me.horse.util.RotationUtil;
import me.horse.util.TargetUtil;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

// arrows round your crosshair (2D) or lines to each player (3D)
@ModuleInfo(name = "Pointers", description = "Points to other players", category = Category.RENDER)
public final class Pointers extends Module {
    private final NumberSetting range = register(new NumberSetting("Range", 100, 10, 1000, 10).unit(" blocks"));
    private final NumberSetting ignoreFov = register(new NumberSetting("Ignore within FOV", 0, 0, 180, 1).unit("\u00b0"));
    private final BooleanSetting hideFriendlies = register(new BooleanSetting("Hide friendlies", false));
    private final ModeSetting style = register(new ModeSetting("Style", "2D", "2D", "3D"));
    private final ModeSetting colors = register(new ModeSetting("Colors", "Distance", "Distance", "Name tag", "Manual"));
    private final RangeSetting nearFar = register(new RangeSetting("Transition between", 5, 30, 0, 100, 1).unit(" blocks")).visibleWhen(() -> colors.is("Distance"));
    private final ColorSetting near = register(new ColorSetting("Near color", 0xFFFF0000)).visibleWhen(() -> colors.is("Distance"));
    private final ColorSetting far = register(new ColorSetting("Far color", 0xFF00FF00)).visibleWhen(() -> colors.is("Distance"));
    private final ColorSetting enemy = register(new ColorSetting("Enemy color", 0xFFFF0000)).visibleWhen(() -> !colors.is("Distance"));
    private final ColorSetting friendly = register(new ColorSetting("Friendly color", 0xFF00FF00)).visibleWhen(() -> !colors.is("Distance"));
    private final NumberSetting scale = register(new NumberSetting("Scale", 100, 75, 200, 5).unit("%")).visibleWhen(() -> style.is("2D"));
    private final NumberSetting radius = register(new NumberSetting("Radius", 10, 5, 20, 1)).visibleWhen(() -> style.is("2D"));
    private final BooleanSetting scaleRadius = register(new BooleanSetting("Distance-based radius", false)).visibleWhen(() -> style.is("2D"));

    public Pointers() {
        group("Main", range, ignoreFov, hideFriendlies);
        group("Customization", style, colors, nearFar, near, far, enemy, friendly, scale, radius, scaleRadius);
    }

    private boolean shown(EntityPlayer p) {
        if (p == mc.thePlayer || !TargetUtil.alive(p) || TargetUtil.bot(p)) return false;
        double d = mc.thePlayer.getDistanceToEntity(p);
        if (d > range.getDouble()) return false;
        if (hideFriendlies.isEnabled() && TargetUtil.teammate(p)) return false;
        return ignoreFov.getDouble() <= 0 || RotationUtil.yawTo(p) > ignoreFov.getDouble() / 2;
    }

    private int color(EntityPlayer p) {
        switch (colors.get()) {
            case "Distance": {
                double d = mc.thePlayer.getDistanceToEntity(p);
                float t = (float) Math.max(0, Math.min(1, (d - nearFar.getLow()) / Math.max(1, nearFar.getHigh() - nearFar.getLow())));
                return lerp(near.get(), far.get(), t);
            }
            case "Name tag": {
                int c = TargetUtil.nameColor(p);
                if (c != -1) return c;
            }
            default:
                return TargetUtil.teammate(p) ? friendly.get() : enemy.get();
        }
    }

    private static int lerp(int a, int b, float t) {
        int r = 0;
        for (int sh = 0; sh <= 24; sh += 8) {
            int x = a >>> sh & 255, y = b >>> sh & 255;
            r |= (int) (x + (y - x) * t) << sh;
        }
        return r;
    }

    @Subscribe
    private final Listener<Render3DEvent> on3D = e -> {
        if (!isInGame() || !style.is("3D")) return;
        Vec3 cam = Render3D.camera(e.getPartialTicks());
        Vec3 from = cam.add(RotationUtil.look(mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch)).addVector(0, mc.thePlayer.getEyeHeight(), 0);
        for (EntityPlayer p : mc.theWorld.playerEntities) {
            if (!shown(p)) continue;
            Vec3 to = Render3D.interpolated(p, e.getPartialTicks()).addVector(0, p.height / 2, 0);
            Render3D.line(from, to, color(p), 1.5f, e.getPartialTicks());
        }
    };

    @Subscribe
    private final Listener<Render2DEvent> on2D = e -> {
        if (!isInGame() || !style.is("2D") || mc.gameSettings.thirdPersonView != 0) return;
        float cx = e.getResolution().getScaledWidth() / 2f, cy = e.getResolution().getScaledHeight() / 2f;
        float k = scale.getFloat() / 100;
        for (EntityPlayer p : mc.theWorld.playerEntities) {
            if (!shown(p)) continue;
            Vec3 pos = Render3D.interpolated(p, e.getPartialTicks());
            Vec3 me = Render3D.interpolated(mc.thePlayer, e.getPartialTicks());
            double yaw = Math.toDegrees(Math.atan2(pos.zCoord - me.zCoord, pos.xCoord - me.xCoord)) - 90;
            float angle = MathHelper.wrapAngleTo180_float((float) yaw - mc.thePlayer.rotationYaw);
            float r = radius.getFloat() * 3;
            if (scaleRadius.isEnabled()) r *= Math.max(0.6f, Math.min(1.6f, (float) (20 / Math.max(1, me.distanceTo(pos)))));
            GlStateManager.pushMatrix();
            GlStateManager.translate(cx, cy, 0);
            GlStateManager.rotate(angle, 0, 0, 1);
            GlStateManager.translate(0, -r, 0);
            GlStateManager.scale(k, k, 1);
            RenderUtil.polygon(color(p), 0, -5, 4, 3, 0, 1.5f, -4, 3);
            GlStateManager.popMatrix();
        }
    };
}
