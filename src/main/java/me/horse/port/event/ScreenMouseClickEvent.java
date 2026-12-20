package me.horse.port.event;

public final class ScreenMouseClickEvent extends CancellableEvent {
    public me.horse.port.bind.BindMode inputAction;
    public float mouseX;
    public float mouseY;
    public int mouseButton;

    public ScreenMouseClickEvent() { }

    public ScreenMouseClickEvent(me.horse.port.bind.BindMode inputAction, float mouseX, float mouseY, int mouseButton) {
        this.inputAction = inputAction;
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        this.mouseButton = mouseButton;
    }
}
