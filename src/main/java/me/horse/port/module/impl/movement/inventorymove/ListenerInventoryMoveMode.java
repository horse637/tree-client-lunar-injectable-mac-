package me.horse.port.module.impl.movement.inventorymove;

import me.horse.port.event.Listener;
import me.horse.port.util.MinecraftInstance;

public abstract class ListenerInventoryMoveMode implements Listener, MinecraftInstance, InventoryMoveMode {
    protected final InventoryMoveModule module;
    private final String name;

    protected ListenerInventoryMoveMode(InventoryMoveModule module, String name) {
        this.module = module;
        this.name = name;
    }

    @Override public String getName() { return name; }

    public boolean isActive() { return module.isEnabled() && module.mode.getValue() == this; }
}
