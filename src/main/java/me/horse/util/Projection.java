package me.horse.util;

import me.horse.event.Listener;
import me.horse.event.Subscribe;
import me.horse.event.impl.Render3DEvent;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.Vec3;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;

// grabs the world matrices each frame so 2D overlays can find where things are on screen
public final class Projection implements MC {
    public static final Projection INSTANCE = new Projection();

    private static final FloatBuffer modelView = BufferUtils.createFloatBuffer(16);
    private static final FloatBuffer projection = BufferUtils.createFloatBuffer(16);
    private static final IntBuffer viewport = BufferUtils.createIntBuffer(16);
    private static final FloatBuffer out = BufferUtils.createFloatBuffer(3);
    private static Vec3 camera = new Vec3(0, 0, 0);

    private Projection() {
    }

    @Subscribe(priority = Subscribe.HIGHEST)
    private final Listener<Render3DEvent> onRender = e -> {
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, modelView);
        GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, projection);
        GL11.glGetInteger(GL11.GL_VIEWPORT, viewport);
        camera = Render3D.camera(e.getPartialTicks());
    };

    // scaled gui coords, null when it's behind the camera
    public static float[] toScreen(double x, double y, double z, ScaledResolution sr) {
        if (!GLU.gluProject((float) (x - camera.xCoord), (float) (y - camera.yCoord), (float) (z - camera.zCoord),
                modelView, projection, viewport, out)) return null;
        float depth = out.get(2);
        if (depth < 0 || depth > 1) return null;
        int f = sr.getScaleFactor();
        return new float[]{out.get(0) / f, (mc.displayHeight - out.get(1)) / f};
    }

    // same but keeps points behind you, flipped, for off-screen arrows
    public static float[] toScreenRaw(double x, double y, double z, ScaledResolution sr) {
        GLU.gluProject((float) (x - camera.xCoord), (float) (y - camera.yCoord), (float) (z - camera.zCoord), modelView, projection, viewport, out);
        int f = sr.getScaleFactor();
        float sx = out.get(0) / f, sy = (mc.displayHeight - out.get(1)) / f;
        if (out.get(2) > 1) {
            sx = sr.getScaledWidth() - sx;
            sy = sr.getScaledHeight() - sy;
        }
        return new float[]{sx, sy};
    }
}
