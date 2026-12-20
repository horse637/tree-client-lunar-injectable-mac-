package me.horse.core.module.modules;

import me.horse.core.event.EventTarget;
import me.horse.core.event.events.PostTickEvent;
import me.horse.core.module.Module;
import me.horse.core.property.properties.BooleanProperty;
import me.horse.core.property.properties.FloatProperty;
import me.horse.core.property.properties.IntProperty;
import me.horse.mixin.IAccessorPlayerControllerMP;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;

public class SpeedMine extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();
    public final IntProperty breakDelay = new IntProperty("break-delay", 0, 0, 5);
    public final FloatProperty breakSpeed = new FloatProperty("break-speed", 1.4F, 1.0F, 3.0F);
    public final BooleanProperty disableInCreative = new BooleanProperty("disable-in-creative", true);
    public final BooleanProperty ignoreShears = new BooleanProperty("ignore-shears", false);

    public SpeedMine() {
        super("SpeedMine", false, 0);
    }

    @EventTarget
    public void onPostTick(PostTickEvent event) {
        if (!this.isEnabled() || mc.thePlayer == null || mc.theWorld == null) {
            return;
        }
        if (this.disableInCreative.getValue() && mc.thePlayer.capabilities.isCreativeMode) {
            return;
        }
        ItemStack held = mc.thePlayer.getHeldItem();
        if (this.ignoreShears.getValue() && held != null && held.getItem() instanceof ItemShears) {
            return;
        }
        IAccessorPlayerControllerMP controller = (IAccessorPlayerControllerMP) mc.playerController;
        if (controller.tree$getBlockHitDelay() > this.breakDelay.getValue()) {
            controller.tree$setBlockHitDelay(this.breakDelay.getValue());
        }
        if (!controller.tree$getIsHittingBlock()) {
            return;
        }
        BlockPos pos = controller.tree$getCurrentBlock();
        if (pos == null) {
            return;
        }
        Block block = mc.theWorld.getBlockState(pos).getBlock();
        // vanilla adds one hardness step per tick, top it up so the total is break-speed times that
        float step = block.getPlayerRelativeBlockHardness(mc.thePlayer, mc.theWorld, pos);
        float damage = controller.tree$getCurBlockDamageMP();
        if (damage > 0.0F && damage < 1.0F) {
            controller.tree$setCurBlockDamageMP(Math.min(1.0F, damage + step * (this.breakSpeed.getValue() - 1.0F)));
        }
    }

    @Override
    public String[] suffix() {
        return new String[]{String.format("%.1fx", this.breakSpeed.getValue())};
    }
}
