package me.horse.ui.widget;

import me.horse.ui.render.Ui;

public abstract class Widget {
    protected float x;
    protected float y;
    protected float width;

    public void layout(float x, float y, float width) {
        this.x = x;
        this.y = y;
        this.width = width;
    }

    public abstract float height();

    public abstract void render(float mx, float my);

    public boolean mouseDown(float mx, float my, int button) {
        return false;
    }

    public void mouseUp(float mx, float my, int button) {
    }

    public boolean keyTyped(char c, int key) {
        return false;
    }

    public boolean isVisible() {
        return true;
    }

    protected boolean hovered(float mx, float my) {
        return Ui.inside(mx, my, x, y, width, height());
    }
}
