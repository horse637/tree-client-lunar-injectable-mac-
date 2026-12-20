package me.horse.core.module.modules;

import me.horse.core.event.EventTarget;
import me.horse.core.event.events.FrameEvent;
import me.horse.core.event.events.RightClickMouseEvent;
import me.horse.core.event.events.TickEvent;
import me.horse.mixin.IAccessorMinecraft;
import me.horse.core.module.Module;
import me.horse.core.property.properties.BooleanProperty;
import me.horse.core.property.properties.FloatProperty;
import me.horse.core.property.properties.IntProperty;
import me.horse.core.util.RotationUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;

public class FastPlace extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();
    private long lastPlace;
    private long lastFrame;
    public final FloatProperty delay = new FloatProperty("delay", 1.0F, 0.0F, 3.0F);
    public final IntProperty maxCps = new IntProperty("max-cps", 30, 1, 40);
    public final BooleanProperty blocksOnly = new BooleanProperty("blocks-only", true);
    public final BooleanProperty placeFix = new BooleanProperty("place-fix", true);

    public FastPlace() {
        super("FastPlace", false, 0);
    }

    private boolean canFastPlace() {
        ItemStack stack = mc.thePlayer.getHeldItem();
        if (stack != null) {
            Item item = stack.getItem();
            if (item instanceof ItemFishingRod) {
                return false;
            }
            if (item instanceof ItemBlock) {
                if (!this.placeFix.getValue()) {
                    return true;
                }
                MovingObjectPosition mop = RotationUtil.rayTraceBlocks(
                        mc.thePlayer.rotationYaw,
                        mc.thePlayer.rotationPitch,
                        (double) mc.playerController.getBlockReachDistance(),
                        1.0F
                );
                return mop != null
                        && mop.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK
                        && ((ItemBlock) item).canPlaceBlockOnSide(mc.theWorld, mop.getBlockPos(), mop.sideHit, mc.thePlayer, stack);
            }
        }
        return !this.blocksOnly.getValue();
    }

    private boolean active() {
        return this.isEnabled() && mc.currentScreen == null && mc.thePlayer != null
                && mc.gameSettings.keyBindUseItem.isKeyDown() && this.canFastPlace();
    }

    // vanilla only places on ticks (20 cps max), so placing runs per frame and vanilla's timer just stays parked
    @EventTarget
    public void onTick(TickEvent event) {
        if (this.active() && System.currentTimeMillis() - this.lastFrame < 250L) {
            ((IAccessorMinecraft) mc).tree$setRightClickDelayTimer(4);
        }
    }

    @EventTarget
    public void onFrame(FrameEvent event) {
        this.lastFrame = System.currentTimeMillis();
        if (!this.active()) {
            return;
        }
        long interval = Math.max((long) (this.delay.getValue() * 50.0F), 1000L / this.maxCps.getValue());
        long now = System.currentTimeMillis();
        if (now - this.lastPlace >= interval) {
            this.lastPlace = now;
            ((IAccessorMinecraft) mc).tree$callRightClickMouse();
        }
    }

    @EventTarget
    public void onRightClick(RightClickMouseEvent event) {
        if (this.isEnabled() && !event.isCancelled()) {
            this.lastPlace = System.currentTimeMillis();
        }
    }

    @Override
    public void onDisabled() {
        this.lastPlace = 0L;
    }

    @Override
    public String[] suffix() {
        return new String[]{this.maxCps.getValue() + " CPS"};
    }
}
