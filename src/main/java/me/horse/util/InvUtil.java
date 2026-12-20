package me.horse.util;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockTNT;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;

public final class InvUtil implements MC {
    private static int spoofed = -1;

    private InvUtil() {
    }

    public static boolean isGoodBlock(ItemStack stack) {
        if (stack == null || stack.stackSize <= 0 || !(stack.getItem() instanceof ItemBlock)) {
            return false;
        }
        Block block = ((ItemBlock) stack.getItem()).getBlock();
        return block.isFullCube() && !(block instanceof BlockContainer) && !(block instanceof BlockFalling)
                && !(block instanceof BlockTNT) && !(block instanceof BlockSlab);
    }

    public static boolean holdingBlock() {
        return isGoodBlock(mc.thePlayer.getHeldItem());
    }

    public static boolean isWeapon(ItemStack stack) {
        return stack != null && (stack.getItem() instanceof ItemSword || stack.getItem() instanceof ItemAxe);
    }

    public static boolean holdingWeapon() {
        return isWeapon(mc.thePlayer.getHeldItem());
    }

    // best hotbar slot with blocks. sameAs keeps the same block type when it can
    public static int blockSlot(boolean biggest, ItemStack sameAs) {
        int best = -1;
        int bestCount = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack s = mc.thePlayer.inventory.getStackInSlot(i);
            if (!isGoodBlock(s)) continue;
            boolean same = sameAs != null && s.getItem() == sameAs.getItem() && s.getMetadata() == sameAs.getMetadata();
            int score = (same ? 1000 : 0) + (biggest ? s.stackSize : 64 - i);
            if (score > bestCount) {
                bestCount = score;
                best = i;
            }
        }
        return best;
    }

    public static int countBlocks(boolean hotbarOnly) {
        int total = 0;
        int end = hotbarOnly ? 9 : 36;
        for (int i = 0; i < end; i++) {
            ItemStack s = mc.thePlayer.inventory.getStackInSlot(i);
            if (isGoodBlock(s)) total += s.stackSize;
        }
        return total;
    }

    public static void spoof(int slot) {
        spoofed = slot;
    }

    public static int spoofedSlot() {
        return mc.thePlayer == null ? -1 : spoofed;
    }
}
