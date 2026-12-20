package me.horse.event;

// use as a field: @Subscribe private final Listener<UpdateEvent> onUpdate = e -> { ... };
@FunctionalInterface
public interface Listener<T extends Event> {
    void call(T event);
}
