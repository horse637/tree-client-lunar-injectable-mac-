package me.horse.port.module.impl.player.inventory.action;
import me.horse.port.module.impl.player.inventory.click.InventoryClicker;
import me.horse.port.util.MinecraftInstance;
public abstract class InventoryAction implements MinecraftInstance {
    public abstract void execute(InventoryClicker clicker);
}
