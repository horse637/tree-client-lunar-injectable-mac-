package me.horse.module.impl.player;

import me.horse.event.Listener;
import me.horse.event.Subscribe;
import me.horse.event.impl.MoveInputEvent;
import me.horse.event.impl.Render3DEvent;
import me.horse.event.impl.UpdateEvent;
import me.horse.module.Category;
import me.horse.module.Module;
import me.horse.module.ModuleInfo;
import me.horse.setting.BooleanSetting;
import me.horse.setting.NumberSetting;
import me.horse.util.MsTimer;
import me.horse.util.Render3D;
import me.horse.util.RotationUtil;
import me.horse.util.Rotations;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// covers your bed in layers. layouts list materials from the bed outwards, first one you can afford wins
@ModuleInfo(name = "BedDefender", description = "Builds a defense around your bed", category = Category.PLAYER)
public final class BedDefender extends Module {
    private final NumberSetting bps = register(new NumberSetting("Blocks per second", 20, 1, 20, 1));
    private final NumberSetting range = register(new NumberSetting("Range", 4.5, 3, 6, 0.1).unit(" blocks"));
    private final NumberSetting waitToPlace = register(new NumberSetting("Wait to place", 0, 0, 2, 0.05).unit("s"));
    private final NumberSetting aimSpeed = register(new NumberSetting("Aim speed", 3600, 360, 3600, 60).unit("\u00b0/s"));
    private final NumberSetting acceleration = register(new NumberSetting("Acceleration", 1, 0, 1, 0.05));
    private final NumberSetting accelStrength = register(new NumberSetting("Acceleration strength", 100, 0, 100, 1).unit("%"));
    private final NumberSetting returnTime = register(new NumberSetting("Return time", 500, 0, 1000, 50).unit("ms"));
    private final BooleanSetting jump = register(new BooleanSetting("Jump to reach", true));
    private final BooleanSetting showTarget = register(new BooleanSetting("Show target", true));
    private final BooleanSetting hold = register(new BooleanSetting("Hold", false));
    private final BooleanSetting disableDone = register(new BooleanSetting("Disable when done", true));

    private static final String END = "end", WOOD = "wood", WOOL = "wool", GLASS = "glass", OBBY = "obsidian", ANY = "any";
    private final Map<String, String[]> layouts = new LinkedHashMap<>();
    private final Map<String, BooleanSetting> enabled = new LinkedHashMap<>();

    private final MsTimer started = new MsTimer();
    private BlockPos head, foot, target, support;
    private EnumFacing face;
    private float[] aim;
    private float turnSpeed;
    private int cooldown, aimTicks;
    private boolean sneak, wantJump;

    public BedDefender() {
        layout("Obsidian End Wood Wool", OBBY, END, WOOD, WOOL);
        layout("Obsidian End Wood", OBBY, END, WOOD);
        layout("End Glass Wood", END, GLASS, WOOD);
        layout("End Wood Wool", END, WOOD, WOOL);
        layout("Wool End Wood", WOOL, END, WOOD);
        layout("Butterfly", END, WOOL);
        layout("Hotdog", WOOL, END);
        layout("Faux hotdog", WOOL, WOOD);
        layout("End Wood", END, WOOD);
        layout("End Glass", END, GLASS);
        layout("End Wool", END, WOOL);
        layout("Wood Wool", WOOD, WOOL);
        layout("Obsidian", OBBY);
        layout("End stone", END);
        layout("Wool", WOOL);
        layout("All blocks", ANY);
        group("Main", bps, range, waitToPlace, jump, showTarget);
        group("Aim", aimSpeed, acceleration, accelStrength, returnTime);
        group("Layouts", enabled.values().toArray(new me.horse.setting.Setting<?>[0]));
        group("Conditions", hold, disableDone);
    }

    private void layout(String name, String... layers) {
        layouts.put(name, layers);
        enabled.put(name, register(new BooleanSetting(name, true)));
    }

    @Override
    protected void onEnable() {
        head = foot = target = null;
        aim = null;
        turnSpeed = 0;
        started.reset();
    }

    private static boolean matches(ItemStack s, String mat) {
        if (s == null || !(s.getItem() instanceof ItemBlock) || s.stackSize <= 0) return false;
        Block b = ((ItemBlock) s.getItem()).getBlock();
        switch (mat) {
            case END: return b == Blocks.end_stone;
            case WOOD: return b == Blocks.planks || b == Blocks.log || b == Blocks.log2;
            case WOOL: return b == Blocks.wool;
            case GLASS: return b == Blocks.glass || b == Blocks.stained_glass;
            case OBBY: return b == Blocks.obsidian;
            default: return b.isFullCube() && b != Blocks.tnt;
        }
    }

    private int slot(String mat) {
        for (int i = 0; i < 9; i++) if (matches(mc.thePlayer.inventory.getStackInSlot(i), mat)) return i;
        return -1;
    }

    private boolean findBed() {
        BlockPos me = new BlockPos(mc.thePlayer);
        double best = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.getAllInBox(me.add(-16, -8, -16), me.add(16, 8, 16))) {
            IBlockState s = mc.theWorld.getBlockState(p);
            if (!(s.getBlock() instanceof BlockBed) || s.getValue(BlockBed.PART) != BlockBed.EnumPartType.HEAD) continue;
            double d = p.distanceSq(me);
            if (d < best) {
                best = d;
                head = p;
                foot = p.offset(s.getValue(BlockBed.FACING).getOpposite());
            }
        }
        return head != null;
    }

    private int layerOf(BlockPos p) {
        if (p.getY() < head.getY()) return -1;
        int a = Math.abs(p.getX() - head.getX()) + Math.abs(p.getY() - head.getY()) + Math.abs(p.getZ() - head.getZ());
        int b = Math.abs(p.getX() - foot.getX()) + Math.abs(p.getY() - foot.getY()) + Math.abs(p.getZ() - foot.getZ());
        return Math.min(a, b);
    }

    private String[] pickLayout() {
        for (Map.Entry<String, String[]> en : layouts.entrySet()) {
            if (!enabled.get(en.getKey()).isEnabled()) continue;
            boolean ok = true;
            for (String m : en.getValue()) if (slot(m) < 0) ok = false;
            if (ok) return en.getValue();
        }
        return null;
    }

    private boolean supports(BlockPos p) {
        Block b = mc.theWorld.getBlockState(p).getBlock();
        return !b.getMaterial().isReplaceable() && !b.getMaterial().isLiquid();
    }

    @Subscribe
    private final Listener<MoveInputEvent> onInput = e -> {
        if (sneak) e.sneak = true;
        if (wantJump && mc.thePlayer.onGround) e.jump = true;
    };

    @Subscribe
    private final Listener<UpdateEvent> onUpdate = e -> {
        if (!e.isPre()) return;
        sneak = wantJump = false;
        if (hold.isEnabled() && getKey() > 0 && !Keyboard.isKeyDown(getKey())) {
            setEnabled(false);
            return;
        }
        if (head == null && !findBed()) {
            setEnabled(false);
            return;
        }
        if (!(mc.theWorld.getBlockState(head).getBlock() instanceof BlockBed)) {
            setEnabled(false);
            return;
        }
        String[] layers = pickLayout();
        if (layers == null) {
            target = null;
            return;
        }

        Vec3 eyes = RotationUtil.eyes();
        List<BlockPos> todo = new ArrayList<>();
        boolean outOfReach = false;
        int r = layers.length;
        for (BlockPos p : BlockPos.getAllInBox(head.add(-r - 1, 0, -r - 1), head.add(r + 1, r, r + 1))) {
            int layer = layerOf(p);
            if (layer < 1 || layer > r || !mc.theWorld.getBlockState(p).getBlock().getMaterial().isReplaceable()) continue;
            if (eyes.distanceTo(new Vec3(p).addVector(0.5, 0.5, 0.5)) > range.getDouble()) {
                outOfReach |= p.getY() > eyes.yCoord;
                continue;
            }
            todo.add(p);
        }
        if (todo.isEmpty()) {
            target = null;
            if (outOfReach && jump.isEnabled()) wantJump = true;
            else if (disableDone.isEnabled()) setEnabled(false);
            return;
        }
        todo.sort(Comparator.comparingInt(this::layerOf).thenComparingDouble(p -> p.distanceSq(eyes.xCoord, eyes.yCoord, eyes.zCoord)));

        target = null;
        for (BlockPos p : todo) {
            for (EnumFacing f : EnumFacing.values()) {
                BlockPos s = p.offset(f);
                if (!supports(s)) continue;
                target = p;
                support = s;
                face = f.getOpposite();
                break;
            }
            if (target != null) break;
        }
        if (target == null) return;
        int s = slot(layers[layerOf(target) - 1]);
        if (s < 0) return;
        mc.thePlayer.inventory.currentItem = s;
        boolean onBed = mc.theWorld.getBlockState(support).getBlock() instanceof BlockBed;
        sneak = onBed;

        Vec3 hit = new Vec3(support).addVector(0.5 + face.getFrontOffsetX() * 0.5, onBed && face == EnumFacing.UP ? 0.5625 : 0.5 + face.getFrontOffsetY() * 0.5,
                0.5 + face.getFrontOffsetZ() * 0.5);
        float[] from = aim != null ? aim : new float[]{Rotations.yaw(), Rotations.pitch()};
        float[] want = RotationUtil.to(eyes, hit);
        float dy = MathHelper.wrapAngleTo180_float(want[0] - from[0]), dp = want[1] - from[1];
        // ease into the turn instead of snapping full speed from a standstill
        float max = aimSpeed.getFloat() / 20;
        float accel = acceleration.getFloat() * accelStrength.getFloat() / 100;
        turnSpeed = accel <= 0 ? max : Math.min(max, turnSpeed + max * accel * 0.5f);
        float dist = (float) Math.hypot(dy, dp);
        float k = dist <= turnSpeed ? 1 : turnSpeed / dist;
        aim = new float[]{from[0] + dy * k, MathHelper.clamp_float(from[1] + dp * k, -90, 90)};
        Rotations.set(aim, true, 180f / Math.max(1, returnTime.getFloat() / 50));

        if (cooldown > 0) cooldown--;
        if (!started.passed(waitToPlace.getDouble() * 1000) || cooldown > 0 || onBed && !mc.thePlayer.isSneaking()) return;
        MovingObjectPosition ray = RotationUtil.rayBlocks(from[0], from[1], range.getDouble());
        boolean lands = ray != null && ray.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK && ray.getBlockPos().equals(support) && ray.sideHit == face;
        if (!lands && ++aimTicks < 4) return;
        aimTicks = 0;
        ItemStack stack = mc.thePlayer.getHeldItem();
        if (mc.playerController.onPlayerRightClick(mc.thePlayer, mc.theWorld, stack, support, face, lands ? ray.hitVec : hit)) {
            mc.thePlayer.sendQueue.addToSendQueue(new C0APacketAnimation());
            cooldown = Math.max(0, Math.round(20 / bps.getFloat()) - 1);
        }
    };

    @Subscribe
    private final Listener<Render3DEvent> onRender = e -> {
        if (showTarget.isEnabled() && target != null)
            Render3D.box(new AxisAlignedBB(target, target.add(1, 1, 1)), 0xFF00FF00, 1, true, e.getPartialTicks());
    };
}
