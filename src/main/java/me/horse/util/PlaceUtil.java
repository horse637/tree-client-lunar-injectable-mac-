package me.horse.util;

import net.minecraft.block.material.Material;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class PlaceUtil implements MC {
    private static final EnumFacing[] NEIGHBOURS = {EnumFacing.DOWN, EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.EAST, EnumFacing.WEST};

    private PlaceUtil() {
    }

    // the block we click on, which face, and where the new block ends up
    public static final class Spot {
        public final BlockPos against;
        public final EnumFacing face;
        public final BlockPos placed;

        Spot(BlockPos against, EnumFacing face, BlockPos placed) {
            this.against = against;
            this.face = face;
            this.placed = placed;
        }
    }

    public static boolean replaceable(BlockPos pos) {
        return mc.theWorld.getBlockState(pos).getBlock().getMaterial().isReplaceable();
    }

    public static boolean solid(BlockPos pos) {
        Material m = mc.theWorld.getBlockState(pos).getBlock().getMaterial();
        return !m.isReplaceable() && !m.isLiquid() && mc.theWorld.getBlockState(pos).getBlock().isFullCube();
    }

    public static Spot at(BlockPos pos, boolean sidesOnly) {
        if (!replaceable(pos)) return null;
        for (EnumFacing dir : NEIGHBOURS) {
            if (sidesOnly && dir == EnumFacing.DOWN) continue;
            BlockPos n = pos.offset(dir);
            if (solid(n)) return new Spot(n, dir.getOpposite(), pos);
        }
        return null;
    }

    // nearest fillable spot around target on the same layer and one below
    public static Spot find(BlockPos target, int radius, boolean sidesOnly) {
        Spot direct = at(target, sidesOnly);
        if (direct != null) return direct;
        List<BlockPos> around = new ArrayList<>();
        for (int dy = 0; dy >= -1; dy--) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx != 0 || dz != 0 || dy != 0) around.add(target.add(dx, dy, dz));
                }
            }
        }
        around.sort(Comparator.comparingDouble(p -> p.distanceSq(target)));
        for (BlockPos p : around) {
            Spot s = at(p, sidesOnly);
            if (s != null) return s;
        }
        return null;
    }

    public static Vec3 faceCenter(Spot s) {
        Vec3 c = new Vec3(s.against).addVector(0.5, 0.5, 0.5);
        return c.addVector(s.face.getFrontOffsetX() * 0.5, s.face.getFrontOffsetY() * 0.5, s.face.getFrontOffsetZ() * 0.5);
    }

    // picks the point on the face closest to where we already look. grid 1 = center only
    public static Vec3 bestPoint(Spot s, int grid, float[] from, boolean requireVisible) {
        Vec3 center = faceCenter(s);
        if (grid <= 1) return center;
        Vec3 eyes = RotationUtil.eyes();
        Vec3 best = null;
        float bestDiff = Float.MAX_VALUE;
        for (int i = 0; i < grid; i++) {
            for (int j = 0; j < grid; j++) {
                double a = 0.05 + 0.9 * i / (grid - 1) - 0.5;
                double b = 0.05 + 0.9 * j / (grid - 1) - 0.5;
                Vec3 p;
                switch (s.face.getAxis()) {
                    case X:
                        p = center.addVector(0, a, b);
                        break;
                    case Y:
                        p = center.addVector(a, 0, b);
                        break;
                    default:
                        p = center.addVector(a, b, 0);
                }
                if (p.distanceTo(eyes) > 4.5) continue;
                float[] rot = RotationUtil.to(eyes, p);
                float diff = Math.abs(RotationUtil.yawDiff(rot[0], from[0])) + Math.abs(rot[1] - from[1]);
                if (diff >= bestDiff) continue;
                if (requireVisible && !lands(s, rot[0], rot[1])) continue;
                bestDiff = diff;
                best = p;
            }
        }
        return best != null ? best : center;
    }

    public static boolean lands(Spot s, float yaw, float pitch) {
        MovingObjectPosition hit = RotationUtil.rayBlocks(yaw, pitch, 4.5);
        return hit != null && hit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK
                && hit.getBlockPos().equals(s.against) && hit.sideHit == s.face;
    }

    public static MovingObjectPosition ray(float yaw, float pitch) {
        return RotationUtil.rayBlocks(yaw, pitch, 4.5);
    }

    public static boolean place(Spot s, Vec3 hit, boolean silentSwing) {
        ItemStack stack = mc.thePlayer.getHeldItem();
        if (!InvUtil.isGoodBlock(stack)) return false;
        if (!mc.playerController.onPlayerRightClick(mc.thePlayer, mc.theWorld, stack, s.against, s.face, hit)) return false;
        if (silentSwing) PacketUtil.send(new C0APacketAnimation());
        else mc.thePlayer.swingItem();
        if (stack.stackSize <= 0) mc.thePlayer.inventory.setInventorySlotContents(mc.thePlayer.inventory.currentItem, null);
        return true;
    }

    // "Never" / "Always" / "On depletion"
    public static void selectBlocks(String mode) {
        if (mode.equals("Never")) return;
        ItemStack held = mc.thePlayer.getHeldItem();
        boolean holding = InvUtil.isGoodBlock(held);
        if (mode.equals("On depletion") && holding) return;
        if (mode.equals("Always") && holding) return;
        if (mode.equals("On depletion") && held != null && !(held.getItem() instanceof net.minecraft.item.ItemBlock)) return;
        int slot = InvUtil.blockSlot(true, null);
        if (slot >= 0) mc.thePlayer.inventory.currentItem = slot;
    }
}
