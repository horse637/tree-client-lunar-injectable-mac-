package me.horse.ui;

import net.minecraft.client.Minecraft;
import me.horse.Tree;
import me.horse.module.Category;
import me.horse.module.Module;
import me.horse.module.impl.render.ClickGuiModule;
import me.horse.ui.render.Animation;
import me.horse.ui.render.Render2D;
import me.horse.ui.render.Ui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.util.List;
import java.util.stream.Collectors;

// renders in its own virtual space (~600 units tall) so the menu looks the same at every MC gui scale
public abstract class TreeScreen extends GuiScreen {
    protected final ClickGuiModule gui = Tree.get().getModuleManager().get(ClickGuiModule.class);
    protected final Animation fade = new Animation(0, 14);
    protected float vw;
    protected float vh;

    private float scale = 1;
    private boolean open;
    private boolean closing;

    protected abstract boolean isStyle(ClickGuiModule gui);

    protected abstract void render(float mx, float my);

    private static long typedAt;

    protected abstract void mouseDown(float mx, float my, int button);

    protected void mouseUp(float mx, float my, int button) {
    }

    protected void scroll(float mx, float my, int dir) {
    }

    protected boolean key(char c, int key) {
        return false;
    }

    protected void onOpen() {
    }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        if (!open) {
            open = true;
            closing = false;
            fade.snap(0);
            fade.set(1);
            onOpen();
        }
    }

    @Override
    public void onGuiClosed() {
        open = false;
        KeyBinder.cancel();
        Keyboard.enableRepeatEvents(false);
        Tree.get().getConfigManager().saveCurrent();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (!isStyle(gui)) {
            gui.openMenu();
            return;
        }

        ScaledResolution sr = new ScaledResolution(mc);
        scale = Math.max(1, mc.displayHeight / 600f) * gui.scale.getFloat();
        Ui.set(scale, sr.getScaleFactor());
        vw = mc.displayWidth / scale;
        vh = mc.displayHeight / scale;

        float a = fade.get();
        if (closing && a < 0.03f) {
            mc.displayGuiScreen(null);
            return;
        }

        float mx = Mouse.getX() / scale;
        float my = (mc.displayHeight - Mouse.getY() - 1) / scale;

        GlStateManager.pushMatrix();
        float f = scale / sr.getScaleFactor();
        GlStateManager.scale(f, f, 1);
        if (gui.dim.isEnabled()) {
            Render2D.rect(0, 0, vw, vh, 0, (int) (0x70 * a) << 24);
        }
        Render2D.pushAlpha(a);
        render(closing ? -1 : mx, closing ? -1 : my);
        Render2D.popAlpha();
        GlStateManager.popMatrix();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableTexture2D();
    }

    @Override
    public void handleMouseInput() {
        if (closing) return;
        float x = Mouse.getEventX() / scale;
        float y = (mc.displayHeight - Mouse.getEventY() - 1) / scale;
        int button = Mouse.getEventButton();
        if (button >= 0) {
            if (Mouse.getEventButtonState()) {
                if (!KeyBinder.handleMouse(button)) mouseDown(x, y, button);
            }
            else mouseUp(x, y, button);
        }
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) scroll(x, y, Integer.signum(wheel));
    }

    @Override
    public void keyTyped(char c, int key) {
        if (closing) return;
        if (KeyBinder.handle(key) || key(c, key)) {
            typedAt = System.currentTimeMillis();
            return;
        }
        if (key == Keyboard.KEY_ESCAPE || key == gui.getKey()) close();
    }

    // typing or binding a key doesn't count, so inventory move can't walk or toggle things with it
    public static boolean isMenuOpen() {
        return Minecraft.getMinecraft().currentScreen instanceof TreeScreen && System.currentTimeMillis() - typedAt > 600;
    }

    protected void close() {
        closing = true;
        fade.set(0);
        KeyBinder.cancel();
    }

    protected static List<Module> modules(Category category) {
        return Tree.get().getModuleManager().getByCategory(category).stream()
                .filter(m -> !(m instanceof ClickGuiModule) && Tree.get().getModuleManager().isShown(m))
                .collect(Collectors.toList());
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
