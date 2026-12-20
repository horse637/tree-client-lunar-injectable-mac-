package me.horse.port.module.impl.player;

import me.horse.port.Engine;
import me.horse.port.module.Category;
import me.horse.port.module.Module;
import me.horse.port.module.impl.player.inventory.item.type.BlockItemType;
import me.horse.port.setting.BooleanSetting;
import me.horse.port.util.MinecraftInstance;
import me.horse.port.util.anticheat.ServerTracker;
import java.util.function.Function;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import me.horse.port.game.player.InventoryStateTracker;

public final class BlockSwapModule extends Module implements MinecraftInstance {
    public static BlockSwapModule INSTANCE;
    public final BooleanSetting pitchCheck;
    public final BooleanSetting matchingOnly;
    private Item lastItem;
    private int lastSlot = -1;

    public BlockSwapModule() {
        super("Block Swap", Category.PLAYER);
        INSTANCE = this;
        pitchCheck = new BooleanSetting(this, "Pitch Check", false);
        pitchCheck.setDescription("Only activate when looking down.");
        matchingOnly = new BooleanSetting(this, "Matching Only", true);
        matchingOnly.setDescription("Only swap to the same block type.");
    }

    private boolean passesPitchCheck() {
        return !pitchCheck.isEnabled() || pitchCheck.isHidden() || mc.thePlayer.rotationPitch >= 72.0F;
    }

    private Integer findReplacement(int currentSlot) {
        Function<Integer, Boolean> matching = slot -> {
            if (slot == currentSlot) return false;
            ItemStack stack = mc.thePlayer.inventory.mainInventory[slot];
            return stack != null && stack.getItem() instanceof ItemBlock
                    && BlockItemType.isValidBlock((ItemBlock) stack.getItem()) && stack.getItem() == lastItem;
        };
        Integer sameItem = me.horse.port.util.WorldUtil.findHotbarSlot(currentSlot, matching);
        if (sameItem != null) return sameItem;
        if (matchingOnly.isEnabled() && !matchingOnly.isHidden()) return null;
        Function<Integer, Boolean> anyBlock = slot -> {
            if (slot == currentSlot) return false;
            ItemStack stack = mc.thePlayer.inventory.mainInventory[slot];
            return stack != null && stack.getItem() instanceof ItemBlock
                    && BlockItemType.isValidBlock((ItemBlock) stack.getItem());
        };
        return me.horse.port.util.WorldUtil.findHotbarSlot(currentSlot, anyBlock);
    }

    public void onTick() {
        if (!isEnabled() || mc.thePlayer == null || InventoryStateTracker.isInServersideGui()) return;
        if (!Engine.mouseClickHelper.right.isClicked(false)) {
            lastItem = null;
            lastSlot = -1;
            return;
        }
        if (Engine.slotSpoofer != null && Engine.slotSpoofer.active && Engine.slotSpoofer.field17 && !Engine.slotSpoofer.renderSpoofed) return;
        if (!passesPitchCheck()) return;
        int slot = me.horse.port.mc.Mc.heldSlot(mc.thePlayer.inventory);
        ItemStack stack = mc.thePlayer.inventory.getCurrentItem();
        if (stack != null && stack.getItem() instanceof ItemBlock
                && !ServerTracker.INSTANCE.hotbarBlockTracker.isPredictedEmpty(slot, stack)) {
            lastItem = stack.getItem();
            lastSlot = slot;
            return;
        }
        if (lastItem == null || slot != lastSlot) return;
        Integer replacement = findReplacement(slot);
        if (replacement != null) mc.thePlayer.inventory.currentItem = replacement;
    }

    @Override public void onEnable() { lastItem = null; lastSlot = -1; }
    @Override public void onDisable() { lastItem = null; lastSlot = -1; }
    @Override public String getDescription() { return "Automatically swaps to a different stack of blocks when you run out."; }
}
