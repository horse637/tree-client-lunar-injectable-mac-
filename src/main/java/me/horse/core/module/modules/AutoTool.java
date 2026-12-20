package me.horse.core.module.modules;

import me.horse.core.event.EventTarget;
import me.horse.core.event.events.TickEvent;
import me.horse.core.module.Module;
import me.horse.core.property.properties.BooleanProperty;
import me.horse.core.property.properties.FloatProperty;
import me.horse.core.property.properties.TextProperty;
import me.horse.core.util.ItemUtil;
import me.horse.core.util.KeyBindUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MovingObjectPosition;

public class AutoTool extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();
    private int currentToolSlot = -1;
    private int prevSlot = -1;
    private int miningTicks = 0;
    public final FloatProperty activationTime = new FloatProperty("activation-time", 150.0F, 0.0F, 1000.0F);
    public final BooleanProperty switchBack = new BooleanProperty("switch-back", true);
    public final BooleanProperty sword = new BooleanProperty("sword", true);
    public final BooleanProperty tool = new BooleanProperty("tool", true);
    public final BooleanProperty fists = new BooleanProperty("fists", true);
    public final BooleanProperty other = new BooleanProperty("other", true);
    public final BooleanProperty sneakOnly = new BooleanProperty("sneaking", false);
    public final BooleanProperty restrictAllowedBlocks = new BooleanProperty("restrict-allowed-blocks", false);
    public final TextProperty allowedBlocks = new TextProperty("allowed-blocks", "", this.restrictAllowedBlocks::getValue);

    // only swap away from the kinds of item that are ticked
    private boolean heldAllowed() {
        net.minecraft.item.ItemStack held = mc.thePlayer.getHeldItem();
        if (held == null) {
            return this.fists.getValue();
        }
        if (held.getItem() instanceof net.minecraft.item.ItemSword) {
            return this.sword.getValue();
        }
        if (held.getItem() instanceof net.minecraft.item.ItemTool || held.getItem() instanceof net.minecraft.item.ItemShears) {
            return this.tool.getValue();
        }
        return this.other.getValue();
    }

    private boolean blockAllowed(net.minecraft.block.Block block) {
        if (!this.restrictAllowedBlocks.getValue()) {
            return true;
        }
        String name = String.valueOf(net.minecraft.block.Block.blockRegistry.getNameForObject(block)).toLowerCase();
        for (String entry : this.allowedBlocks.getValue().toLowerCase().split("[, ]+")) {
            if (!entry.isEmpty() && name.contains(entry)) {
                return true;
            }
        }
        return false;
    }

    public AutoTool() {
        super("AutoTool", false, 0);
    }

    @EventTarget
    public void onTick(TickEvent event) {
        if (!this.isEnabled()) {
            return;
        }
        if (this.currentToolSlot != -1 && this.currentToolSlot != mc.thePlayer.inventory.currentItem) {
            this.currentToolSlot = -1;
            this.prevSlot = -1;
        }
        if (mc.objectMouseOver != null
                && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK
                && mc.gameSettings.keyBindAttack.isKeyDown()
                && !mc.thePlayer.isUsingItem()) {
            net.minecraft.block.Block block = mc.theWorld.getBlockState(mc.objectMouseOver.getBlockPos()).getBlock();
            if (this.miningTicks * 50.0F >= this.activationTime.getValue()
                    && (this.currentToolSlot != -1 || this.heldAllowed())
                    && this.blockAllowed(block)
                    && (!this.sneakOnly.getValue() || KeyBindUtil.isKeyDown(mc.gameSettings.keyBindSneak.getKeyCode()))) {
                int bestSlot = ItemUtil.findBestToolSlot(
                        mc.thePlayer.inventory.currentItem,
                        mc.theWorld.getBlockState(mc.objectMouseOver.getBlockPos()).getBlock()
                );
                if (mc.thePlayer.inventory.currentItem != bestSlot) {
                    if (this.prevSlot == -1) {
                        this.prevSlot = mc.thePlayer.inventory.currentItem;
                    }
                    mc.thePlayer.inventory.currentItem = this.currentToolSlot = bestSlot;
                }
            }
            this.miningTicks++;
            return;
        }
        if (this.switchBack.getValue() && this.prevSlot != -1) {
            mc.thePlayer.inventory.currentItem = this.prevSlot;
        }
        this.currentToolSlot = -1;
        this.prevSlot = -1;
        this.miningTicks = 0;
    }

    @Override
    public void onDisabled() {
        this.currentToolSlot = -1;
        this.prevSlot = -1;
        this.miningTicks = 0;
    }
}
