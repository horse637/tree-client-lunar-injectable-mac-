package me.horse.ui.window;

interface Page {
    String title();

    String subtitle();

    default String hint() {
        return null;
    }

    // returns content height
    float render(float x, float y, float width, float mx, float my);

    default boolean mouseDown(float mx, float my, int button) {
        return false;
    }

    default void mouseUp(float mx, float my, int button) {
    }

    default boolean keyTyped(char c, int key) {
        return false;
    }
}
