package me.horse.port.module.impl.player.inventory.chest;
import me.horse.port.module.impl.player.inventory.action.InventoryAction;
import me.horse.port.module.impl.player.inventory.plan.InventorySlot;

public abstract class ChestLootStrategy {
    public abstract InventoryAction chooseAction(InventorySlot slot);
    public abstract boolean canClose();
}
