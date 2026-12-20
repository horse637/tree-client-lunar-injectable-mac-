package me.horse.module.impl.player;

import me.horse.event.Listener;
import me.horse.event.Subscribe;
import me.horse.event.impl.Render2DEvent;
import me.horse.event.impl.UpdateEvent;
import me.horse.module.Category;
import me.horse.module.Module;
import me.horse.module.ModuleInfo;
import me.horse.setting.BooleanSetting;
import me.horse.setting.NumberSetting;
import me.horse.util.PlaceUtil;
import me.horse.util.RotationUtil;
import me.horse.util.Rotations;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

// boxes you in: four walls two high, then a roof
@ModuleInfo(name = "AutoBlockin", description = "Places blocks all around you", category = Category.PLAYER)
public final class AutoBlockin extends Module {
    private final NumberSetting speed = register(new NumberSetting("Aim speed", 50, 30, 100, 1).unit("%"));
    private final NumberSetting delay = register(new NumberSetting("Delay", 0.5, 0, 5, 0.5).unit(" ticks"));
    private final BooleanSetting silentAim = register(new BooleanSetting("Silent aim", true));
    private final BooleanSetting silentSwing = register(new BooleanSetting("Silent swing", true));
    private final BooleanSetting stronger = register(new BooleanSetting("Prioritize stronger blocks", true));
    private final BooleanSetting noObsidian = register(new BooleanSetting("Don't use obsidian", true));
    private final BooleanSetting showPercent = register(new BooleanSetting("Show percentage", true));
    private final BooleanSetting hold = register(new BooleanSetting("Hold", false));
    private final BooleanSetting disableDone = register(new BooleanSetting("Disable when complete", true));
    private final BooleanSetting middleClick = register(new BooleanSetting("Only while middle clicking", false));
    private final BooleanSetting onGround = register(new BooleanSetting("On ground", false));
    private final BooleanSetting skipBed = register(new BooleanSetting("Skip near bed", true));
    private final BooleanSetting noCreative = register(new BooleanSetting("Disable in creative", false));

    private float[] aim;
    private float wait;
    private int done, total;

    public AutoBlockin() {
        group("Main", speed, delay, silentAim, silentSwing, stronger, noObsidian, showPercent);
        group("Conditions", hold, disableDone, middleClick, onGround, skipBed, noCreative);
    }

    @Override
    protected void onEnable() {
        aim = null;
        wait = 0;
    }

    private int score(ItemStack s) {
        if (s == null || !(s.getItem() instanceof ItemBlock)) return -1;
        Block b = ((ItemBlock) s.getItem()).getBlock();
        if (b == Blocks.obsidian) return noObsidian.isEnabled() ? -1 : 4;
        if (b == Blocks.cobblestone || b == Blocks.planks || b == Blocks.log || b == Blocks.log2 || b == Blocks.end_stone) return 3;
        if (b == Blocks.stone || b == Blocks.dirt || b == Blocks.grass || b == Blocks.glass || b == Blocks.stained_glass
                || b == Blocks.sandstone || b == Blocks.brick_block || b == Blocks.netherrack || b == Blocks.stained_hardened_clay
                || b == Blocks.hardened_clay) return 2;
        if (b == Blocks.wool) return 1;
        return -1;
    }

    private boolean selectBlocks() {
        int best = -1, bestScore = -1, bestCount = 0;
        for (int i = 0; i < 9; i++) {
            ItemStack s = mc.thePlayer.inventory.getStackInSlot(i);
            int sc = score(s);
            if (sc < 0) continue;
            int key = stronger.isEnabled() ? sc : 0;
            if (key > bestScore || key == bestScore && s.stackSize > bestCount) {
                best = i;
                bestScore = key;
                bestCount = s.stackSize;
            }
        }
        if (best < 0) return false;
        mc.thePlayer.inventory.currentItem = best;
        return true;
    }

    // a block here would cover a bed you're trying to mine
    private boolean touchesBed(BlockPos p) {
        for (EnumFacing f : EnumFacing.values())
            if (mc.theWorld.getBlockState(p.offset(f)).getBlock() instanceof BlockBed) return true;
        return false;
    }

    private List<BlockPos> targets(BlockPos feet) {
        List<BlockPos> out = new ArrayList<>();
        AxisAlignedBB box = mc.thePlayer.getEntityBoundingBox();
        int[][] walls = {{0, 1}, {-1, 0}, {0, -1}, {1, 0}};
        for (int y = 0; y <= 1; y++) {
            for (int[] w : walls) {
                BlockPos p = feet.add(w[0], y, w[1]);
                if (!box.intersectsWith(new AxisAlignedBB(p, p.add(1, 1, 1)))) out.add(p);
            }
        }
        out.add(feet.up(2));
        return out;
    }

    @Subscribe
    private final Listener<UpdateEvent> onUpdate = e -> {
        if (!e.isPre()) return;
        if (hold.isEnabled() && getKey() > 0 && !Keyboard.isKeyDown(getKey())) {
            setEnabled(false);
            return;
        }
        if (noCreative.isEnabled() && mc.thePlayer.capabilities.isCreativeMode || onGround.isEnabled() && !mc.thePlayer.onGround) return;
        if (middleClick.isEnabled() && !Mouse.isButtonDown(2)) return;
        BlockPos feet = new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY + 0.01, mc.thePlayer.posZ);

        List<BlockPos> list = targets(feet);
        total = list.size();
        done = 0;
        PlaceUtil.Spot spot = null;
        for (BlockPos p : list) {
            if (!PlaceUtil.replaceable(p) || skipBed.isEnabled() && touchesBed(p)) {
                done++;
                continue;
            }
            if (spot == null) spot = PlaceUtil.at(p, false);
        }
        if (done == total) {
            if (disableDone.isEnabled()) setEnabled(false);
            return;
        }
        if (spot == null || !selectBlocks()) return;

        float[] from = aim != null ? aim : new float[]{mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch};
        Vec3 point = PlaceUtil.bestPoint(spot, 5, from, true);
        float[] want = RotationUtil.to(RotationUtil.eyes(), point);
        float k = speed.getFloat() / 100;
        float dy = MathHelper.wrapAngleTo180_float(want[0] - from[0]), dp = want[1] - from[1];
        float drift = 0.8f + ThreadLocalRandom.current().nextFloat() * 0.4f;
        float max = 180 * k * drift;
        float sy = (dy * (k * 0.5f + 0.5f) + MathHelper.clamp_float(dy, -max, max)) / 2;
        float sp = (dp * (k * 0.5f + 0.5f) + MathHelper.clamp_float(dp, -max, max)) / 2;
        aim = new float[]{from[0] + sy, MathHelper.clamp_float(from[1] + sp, -90, 90)};
        if (silentAim.isEnabled()) Rotations.set(aim, true);
        else {
            mc.thePlayer.rotationYaw = aim[0];
            mc.thePlayer.rotationPitch = aim[1];
        }
        if (wait > 0) {
            wait--;
            return;
        }
        // place with last tick's aim, that's the one the server already has
        if (PlaceUtil.lands(spot, from[0], from[1]) && PlaceUtil.place(spot, point, silentSwing.isEnabled())) {
            float d = delay.getFloat();
            wait = (int) d + (ThreadLocalRandom.current().nextFloat() < d - (int) d ? 1 : 0);
        }
    };

    @Subscribe
    private final Listener<Render2DEvent> onRender = e -> {
        if (!isInGame() || !showPercent.isEnabled() || total == 0) return;
        String text = Math.round(done * 100f / total) + "%";
        mc.fontRendererObj.drawStringWithShadow(text, e.getResolution().getScaledWidth() / 2f - mc.fontRendererObj.getStringWidth(text) / 2f,
                e.getResolution().getScaledHeight() / 2f + 8, 0xFFFFFFFF);
    };
}
