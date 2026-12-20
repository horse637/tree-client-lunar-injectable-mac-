package me.horse.port.module.impl.player.breaker;

import me.horse.port.Engine;
import me.horse.port.util.*;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.*;
import org.apache.commons.lang3.tuple.Pair;
import me.horse.port.game.player.InventoryStateTracker;
import me.horse.port.rotation.handler.RotationHandler;
import me.horse.port.rotation.InstantRotationModel;
import me.horse.port.server.ServerType;
import me.horse.port.util.anticheat.ServerTracker;

public class BreakHandler implements MinecraftInstance {
    public final BreakerModule module;
    public BlockReachCheck target;
    public Vec2f rotation;
    public float samplingFactor;
    public BreakHandler(BreakerModule module) { this.module = module; }

    public boolean tick() {
        if (target == null) return false;
        BlockPos pos = target.pos;
        Block block = mc.theWorld.getBlockState(pos).getBlock();
        AxisAlignedBB box = block.getSelectedBoundingBox(mc.theWorld, pos);
        if (box == null || InventoryStateTracker.isInServersideGui() || !target.isValid()) {
            target = null; samplingFactor = RandomUtil.nextFloat(0.05F, 0.06F); return false;
        }
        float eyeHeight = mc.thePlayer.isPlayerSleeping() ? 0.2F : 1.62F;
        if (!mc.thePlayer.isPlayerSleeping() && mc.thePlayer.movementInput.sneak) eyeHeight -= 0.08F;
        Vec3 eye = new Vec3(mc.thePlayer.posX, mc.thePlayer.posY + eyeHeight, mc.thePlayer.posZ);
        AxisAlignedBB bounds = target.box;
        double x = Math.max(bounds.minX, Math.min(bounds.maxX, eye.xCoord));
        double y = Math.max(bounds.minY, Math.min(bounds.maxY, eye.yCoord));
        double z = Math.max(bounds.minZ, Math.min(bounds.maxZ, eye.zCoord));
        double reach = getReach();
        if (eye.squareDistanceTo(new Vec3(x, y, z)) >= reach * reach) {
            target = null; samplingFactor = RandomUtil.nextFloat(0.05F, 0.06F); return false;
        }
        Pair<HitVec, MovingObjectPosition> hit = RotationUtil.findHitRotation(
                RotationUtil.getSortedHitVecs(mc.thePlayer, box, EnumFacing.UP,
                        samplingFactor, samplingFactor, 3.0F), target.block, pos);
        if (hit == null) return false;
        mc.rightClickDelayTimer = 0;
        var server = ServerTracker.INSTANCE.serverState;
        boolean rewound = server != null && server.antiCheatModel != null
                && server.antiCheatModel.serverType == ServerType.REWOUND;
        if (rewound && !mc.playerController.isHittingBlock) {
            setMouseOver(hit.getRight());
        }
        if (module.hideSwings.isEnabled()) Engine.mouseClickHelper.left.swing = false;
        if (rewound) {
            applyRewound(hit.getLeft().angles, hit.getRight());
        } else {
            apply(hit.getLeft().angles, hit.getRight(), module.preventInputEnabled.isEnabled(),
                    module.rotations.isEnabled(), module.heldItem.isEnabled());
        }
        return true;
    }


    public void selectTool(boolean force) {
        if (target == null) return;
        ToolChoice tool = target.tool;
        if (tool == null || tool.slot == me.horse.port.mc.Mc.heldSlot(mc.thePlayer.inventory) && !force) return;
        Engine.slotSpoofer.slot = tool.slot;
        Engine.slotSpoofer.active = true;
        Engine.slotSpoofer.field8 = Engine.slotSpoofer.field12;
        Engine.slotSpoofer.field17 = false;
        Engine.slotSpoofer.renderSpoofed = false;
    }

    public void setMouseOver(MovingObjectPosition hit) {
        var server = ServerTracker.INSTANCE.serverState;
        if (server != null && server.antiCheatModel != null
                && server.antiCheatModel.serverType == ServerType.REWOUND
                && mc.thePlayer.isUsingItem()) {
            module.hold.acquire(module.hold.field16);
        }
        Engine.mouseClickHelper.right.disabled = true;
        Engine.mouseClickHelper.left.disabled = true;
        WorldUtil.setMouseOver(hit);
        ServerTracker.INSTANCE.mouseOverOverridden = true;
    }

    public void applyRewound(Vec2f angles, MovingObjectPosition hit) {
        if (mc.playerController.isHittingBlock) {
            if (willFinish(hit.getBlockPos(), false)) {
                selectTool(false);
                setMouseOver(hit);
            }
            me.horse.port.mc.MinecraftPatch.sendClickBlockToControllerAt(mc, mc.leftClickCounter == 0, hit);
            if (target != null && willFinish(hit.getBlockPos(), true)) rotation = angles;
        } else {
            me.horse.port.mc.Mc.protocol.interactionHandler.swingAndRun(
                    mc.thePlayer, me.horse.port.protocol.type.SwingReason.DIGGING,
                    () -> {
                        if (mc.theWorld.getBlockState(hit.getBlockPos()).getBlock().getMaterial() != Material.air) {
                            mc.playerController.clickBlock(hit.getBlockPos(), hit.sideHit);
                            rotation = angles;
                        }
                    });
        }
    }

    public boolean willFinish(BlockPos pos, boolean simulate) {
        Block block = mc.theWorld.getBlockState(pos).getBlock();
        EntityPlayer player = mc.thePlayer;
        if (simulate) {
            Simulation simulation = new Simulation(mc.thePlayer);
            simulation.includeSpeedModule();
            SimulationPlayer simulated = simulation.player;
            player = simulated;
            simulated.tick();
        }
        ItemStack stack = getTool();
        float relative = BlockBreakUtil.getRelativeHardness(player, block, pos, stack, player.onGround);
        return mc.playerController.tree$blockBreakingTicks * relative >= 1.0F;
    }

    public void apply(Vec2f angles, MovingObjectPosition hit, boolean preventInput, boolean spoofRotations, boolean spoofItem) {
        if (mc.playerController.isHittingBlock) {
            if (willFinish(hit.getBlockPos(), false)) {
                selectTool(false);
                if (!preventInput) setMouseOver(hit);
            }
            if (!preventInput) me.horse.port.mc.MinecraftPatch.sendClickBlockToControllerAt(mc, mc.leftClickCounter == 0, hit);
            if (target != null && willFinish(hit.getBlockPos(), true)) rotation = angles;
        } else if (preventInput) {
            rotation = angles;
        } else {
            me.horse.port.mc.Mc.protocol.interactionHandler.swingAndRun(
                    mc.thePlayer, me.horse.port.protocol.type.SwingReason.DIGGING,
                    () -> {
                        if (mc.theWorld.getBlockState(hit.getBlockPos()).getBlock().getMaterial() != Material.air)
                            mc.playerController.clickBlock(hit.getBlockPos(), hit.sideHit);
                    });
            setMouseOver(hit);
            rotation = angles;
        }
        if (!spoofRotations) rotation = angles;
        if (!spoofItem) selectTool(true);
        if (!preventInput) return;
        var attack = Engine.mouseClickHelper.left;
        if (!attack.previousDown) attack.clicks = 1;
        attack.down = Boolean.TRUE;
        attack.holdTicks = 2;
        Engine.mouseClickHelper.right.disabled = true;
        WorldUtil.setMouseOver(hit);
    }

    public void updateRotation() {
        if (rotation != null) {
            RotationHandler.rotate(InstantRotationModel.INSTANCE, rotation.x, rotation.y);
            rotation = null;
        }
    }

    public ItemStack getTool() {
        if (target != null && target.tool != null) return target.tool.stack;
        return mc.thePlayer.inventory.getCurrentItem();
    }

    public static double getReach() {
        float base = mc.playerController.getBlockReachDistance();
        if (mc.playerController.curBlockDamageMP == 0.0F) return base;
        return (double) (base * 1.4F);
    }
}
