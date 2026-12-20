package me.horse.port.bind;

@FunctionalInterface
public interface BindAction {
    void onAction(BindMode mode);
}
