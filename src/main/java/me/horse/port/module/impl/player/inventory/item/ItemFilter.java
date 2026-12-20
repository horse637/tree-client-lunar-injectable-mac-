package me.horse.port.module.impl.player.inventory.item;
import me.horse.port.module.impl.player.inventory.plan.InventorySnapshot;
import net.minecraft.item.ItemStack;
@FunctionalInterface
public interface ItemFilter {
    boolean isItemGood(ItemType type, ItemStack stack, InventorySnapshot snapshot);
}
