package me.horse.core.util;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;

// hotbar block picking shared by bridge assist and clutch ("Select blocks" setting)
public final class BlockSelect {
    public static final String[] MODES = {"No", "On depletion", "Always"};
    private static final Minecraft mc = Minecraft.getMinecraft();

    private BlockSelect() {
    }

    public static int bestHotbarSlot() {
        int best = -1;
        int most = 0;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
            if (ItemUtil.isBlock(stack) && stack.stackSize > most) {
                best = slot;
                most = stack.stackSize;
            }
        }
        return best;
    }

    public static void select(int mode) {
        if (mode == 0) return;
        if (mode == 1 && ItemUtil.isBlock(mc.thePlayer.getHeldItem())) return;
        int slot = bestHotbarSlot();
        if (slot >= 0 && slot != mc.thePlayer.inventory.currentItem) {
            mc.thePlayer.inventory.currentItem = slot;
        }
    }

    public static int count(int mode) {
        if (mode == 2) {
            ItemStack held = mc.thePlayer.getHeldItem();
            return ItemUtil.isBlock(held) ? held.stackSize : 0;
        }
        int total = 0;
        int end = mode == 1 ? 9 : 36;
        for (int slot = 0; slot < end; slot++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
            if (ItemUtil.isBlock(stack)) total += stack.stackSize;
        }
        return total;
    }
}
