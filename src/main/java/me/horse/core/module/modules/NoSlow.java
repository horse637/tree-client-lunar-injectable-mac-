package me.horse.core.module.modules;

import me.horse.core.Core;
import me.horse.core.enums.FloatModules;
import me.horse.core.event.EventTarget;
import me.horse.core.event.events.LivingUpdateEvent;
import me.horse.core.event.events.MoveInputEvent;
import me.horse.core.event.events.RightClickMouseEvent;
import me.horse.core.module.Module;
import me.horse.core.property.properties.BooleanProperty;
import me.horse.core.property.properties.ModeProperty;
import me.horse.core.property.properties.PercentProperty;
import me.horse.core.util.BlockUtil;
import me.horse.core.util.ItemUtil;
import me.horse.core.util.PlayerUtil;
import me.horse.core.util.TeamUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;

public class NoSlow extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();
    private int lastFloatSlot = -1;
    public final ModeProperty mode = new ModeProperty("mode", 0, new String[]{"Vanilla", "Float"});
    public final PercentProperty slow = new PercentProperty("slow", 0);
    public final BooleanProperty disableSprint = new BooleanProperty("disable-sprint", false);
    public final BooleanProperty bow = new BooleanProperty("bow", true);
    public final BooleanProperty edibles = new BooleanProperty("edibles", true);
    public final BooleanProperty potions = new BooleanProperty("potions", true);
    public final BooleanProperty sword = new BooleanProperty("sword", false);

    public NoSlow() {
        super("NoSlow", false, 0);
    }

    private boolean isDrinking() {
        ItemStack held = mc.thePlayer.getHeldItem();
        return held != null && held.getItem() instanceof ItemPotion;
    }

    public boolean isSwordActive() {
        return this.sword.getValue() && ItemUtil.isHoldingSword();
    }

    public boolean isFoodActive() {
        if (!ItemUtil.isEatingOrDrinking()) {
            return false;
        }
        return this.isDrinking() ? this.potions.getValue() : this.edibles.getValue();
    }

    public boolean isBowActive() {
        return this.bow.getValue() && ItemUtil.isHoldingBow();
    }

    public boolean isFloatMode() {
        return this.mode.getValue() == 1 && (this.isFoodActive() || this.isBowActive());
    }

    public boolean isAnyActive() {
        if (!mc.thePlayer.isUsingItem()) {
            return false;
        }
        return this.isSwordActive() || this.isFoodActive() || this.isBowActive();
    }

    public boolean canSprint() {
        return !this.disableSprint.getValue();
    }

    public int getMotionMultiplier() {
        return 100 - this.slow.getValue();
    }

    @EventTarget
    public void onMoveInput(MoveInputEvent event) {
        if (!this.isEnabled() || !this.isAnyActive()) {
            return;
        }
        KillAura killAura = (KillAura) Core.moduleManager.modules.get(KillAura.class);
        if (killAura.isBlocking() && killAura.autoBlockNoSlow.getValue()) {
            return;
        }
        float multiplier = (float) this.getMotionMultiplier() / 100.0F;
        mc.thePlayer.movementInput.moveForward *= multiplier;
        mc.thePlayer.movementInput.moveStrafe *= multiplier;
        if (!this.canSprint()) {
            mc.thePlayer.setSprinting(false);
        }
    }

    @EventTarget
    public void onLivingUpdate(LivingUpdateEvent event) {
        if (!this.isEnabled() || !this.isFloatMode()) {
            this.lastFloatSlot = -1;
            Core.floatManager.setFloatState(false, FloatModules.NO_SLOW);
            return;
        }
        int currentSlot = mc.thePlayer.inventory.currentItem;
        if (this.lastFloatSlot != currentSlot && PlayerUtil.isUsingItem()) {
            this.lastFloatSlot = currentSlot;
            Core.floatManager.setFloatState(true, FloatModules.NO_SLOW);
        }
    }

    @EventTarget
    public void onRightClick(RightClickMouseEvent event) {
        if (!this.isEnabled()) {
            return;
        }
        if (mc.objectMouseOver != null) {
            switch (mc.objectMouseOver.typeOfHit) {
                case BLOCK: {
                    BlockPos blockPos = mc.objectMouseOver.getBlockPos();
                    if (BlockUtil.isInteractable(blockPos) && !PlayerUtil.isSneaking()) {
                        return;
                    }
                    break;
                }
                case ENTITY: {
                    Entity entity = mc.objectMouseOver.entityHit;
                    if (entity instanceof EntityVillager) {
                        return;
                    }
                    if (entity instanceof EntityLivingBase && TeamUtil.isShopNPC((EntityLivingBase) entity)) {
                        return;
                    }
                    break;
                }
            }
        }
        if (this.isFloatMode() && !Core.floatManager.isFloating() && mc.thePlayer.onGround) {
            event.setCancelled(true);
            mc.thePlayer.motionY = 0.42F;
        }
    }
}
