package me.horse.port.module.impl.movement.scaffold;

import java.util.List;
import me.horse.port.Engine;
import me.horse.port.event.EventHandler;
import me.horse.port.event.IngameActionEvent;
import me.horse.port.event.MovementInputEvent;
import me.horse.port.event.PreClientTickEvent;
import me.horse.port.event.SafeWalkEvent;
import me.horse.port.event.SprintEligibilityEvent;
import me.horse.port.event.UserInputVerificationEvent;
import me.horse.port.game.player.InventoryStateTracker;
import me.horse.port.game.player.SlotSpoofer;
import me.horse.port.mc.Mc;
import me.horse.port.module.Category;
import me.horse.port.module.Module;
import me.horse.port.rotation.InstantRotationModel;
import me.horse.port.util.BlockPlacement;
import me.horse.port.rotation.handler.RenderRotationTracker;
import me.horse.port.rotation.handler.RotationHandler;
import me.horse.port.setting.BooleanSetting;
import me.horse.port.setting.ModeOption;
import me.horse.port.setting.ModeSetting;
import me.horse.port.setting.NumberSetting;
import me.horse.port.util.BlockUtil;
import me.horse.port.util.GameStateUtil;
import me.horse.port.util.MovementUtil;
import me.horse.port.util.Vec2f;
import me.horse.port.util.WorldUtil;
import me.horse.port.util.anticheat.ServerTracker;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;

// 2/3 sprint derp: sprint 45 degrees off the bridge with W + a strafe key, flick 90 degrees back
// to place with S + the same strafe key, repeat. the movement direction never changes
public final class SprintScaffoldModule extends Module {
    public static SprintScaffoldModule INSTANCE;

    public final ModeSetting<Side> side;
    public final NumberSetting turnEarly;
    public final NumberSetting lookBack;
    public final BooleanSetting safeWalk;
    public final BooleanSetting changeSlot;
    public final BooleanSetting swing;

    private final PlacementFinder finder = new PlacementFinder(ScaffoldModule.INSTANCE);
    private BlockPlacement placement;
    private boolean moving;
    private boolean back;
    private boolean ready;
    private boolean sprintHeld;
    private int backTicks;
    private int strafe = 1;
    private int row;
    private float moveYaw;
    private float pitch;

    public SprintScaffoldModule() {
        super("Sprint Scaffold", Category.MOVEMENT);
        INSTANCE = this;
        side = new ModeSetting<>(this, "Side", Side.AUTO, Side.values());
        side.setDescription("Which side you face while sprinting. Auto picks the one closest to your camera.");
        turnEarly = new NumberSetting(this, "Turn early", 1, 0, 3, 1).formatter(NumberSetting.TICKS);
        turnEarly.setDescription("How long before the edge to turn back.");
        lookBack = new NumberSetting(this, "Look back", 2, 1, 5, 1).formatter(NumberSetting.TICKS);
        lookBack.setDescription("Shortest time to look back for each block.");
        safeWalk = new BooleanSetting(this, "Safe walk", true);
        changeSlot = new BooleanSetting(this, "Change slot", true);
        swing = new BooleanSetting(this, "Swing", true);
        notifyToggle = false;
    }

    public static boolean active() {
        return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.ready && INSTANCE.moving;
    }

    @EventHandler
    public void onTick(PreClientTickEvent event) {
        if (!isEnabled()) return;
        placement = null;
        EntityPlayerSP player = mc.thePlayer;
        if (player == null || mc.theWorld == null) {
            setEnabled(false, true);
            return;
        }
        ready = GameStateUtil.isActive() && !player.capabilities.isFlying && player.ridingEntity == null && selectBlock();
        moving = MovementUtil.isMoving();
        if (player.onGround) row = MathHelper.floor_double(player.posY - 0.01D);
        if (!ready || !moving) {
            back = false;
            backTicks = 0;
            return;
        }

        float camera = RenderRotationTracker.getRotation().x;
        moveYaw = Math.round(MovementUtil.getDirection(camera) / 45.0F) * 45.0F;
        if (!back) pickSide(camera);

        double dx = player.posX - player.prevPosX;
        double dz = player.posZ - player.prevPosZ;
        BlockPos target = null;
        int until = 0;
        for (; until <= turnEarly.getInt(); until++) {
            target = nextGap(player, dx * until, dz * until);
            if (target != null) break;
        }

        if (target != null) back = true;
        else if (backTicks >= lookBack.getInt()) back = false;
        if (!back) {
            backTicks = 0;
            RotationHandler.rotate(InstantRotationModel.INSTANCE, moveYaw - 45.0F * strafe, pitch);
            return;
        }

        Vec2f look = new Vec2f(moveYaw - 135.0F * strafe, pitch);
        if (target != null) {
            BlockPlacement found = aim(player, look.x, target);
            // out of line with the block, take any angle that still reaches it before falling
            if (found == null && until == 0) found = finder.findBestPlacement(player, target, look, null);
            if (found != null) {
                look = found.angles;
                pitch = look.y;
                // wait for the turn to reach the server unless there's no time left
                if (backTicks > 0 || until == 0) placement = found;
            }
        }
        backTicks++;
        RotationHandler.rotate(InstantRotationModel.INSTANCE, look.x, look.y);
    }

    private void pickSide(float camera) {
        if (side.getValue() != Side.AUTO) {
            strafe = side.getValue() == Side.RIGHT ? 1 : -1;
            return;
        }
        // off to one side of the bridge, looking back across the middle is the only way to hit the block
        double yaw = Math.toRadians(moveYaw - 135.0F);
        boolean alongX = Math.abs(Math.sin(Math.toRadians(moveYaw))) > 0.9D;
        boolean diagonal = !alongX && Math.abs(Math.cos(Math.toRadians(moveYaw))) < 0.9D;
        double pos = alongX ? mc.thePlayer.posZ : mc.thePlayer.posX;
        double fromMiddle = pos - Math.floor(pos) - 0.5D;
        if (!diagonal && Math.abs(fromMiddle) > 0.15D) {
            double across = alongX ? Math.cos(yaw) : -Math.sin(yaw);
            strafe = across * fromMiddle < 0.0D ? 1 : -1;
            return;
        }
        float offset = MathHelper.wrapAngleTo180_float(camera - moveYaw);
        if (Math.abs(offset) > 5.0F && Math.abs(offset) < 90.0F) strafe = offset < 0.0F ? 1 : -1;
    }

    // first missing block of the bridge under where we'd be, one that touches something already there
    private BlockPos nextGap(EntityPlayerSP player, double dx, double dz) {
        int x = MathHelper.floor_double(player.posX + dx);
        int z = MathHelper.floor_double(player.posZ + dz);
        BlockPos under = new BlockPos(x, row, z);
        if (!isGap(under)) return null;
        if (hasNeighbour(under)) return under;
        // going diagonal, the corner block has to go in first
        int stepX = (int) Math.round(-Math.sin(Math.toRadians(moveYaw)));
        int stepZ = (int) Math.round(Math.cos(Math.toRadians(moveYaw)));
        for (BlockPos pos : new BlockPos[] {under.add(-stepX, 0, 0), under.add(0, 0, -stepZ)}) {
            if (isGap(pos) && hasNeighbour(pos)) return pos;
        }
        return under;
    }

    private static boolean isGap(BlockPos pos) {
        return BlockUtil.canReplace(mc.theWorld.getBlockState(pos).getBlock(), mc.theWorld, pos);
    }

    private static boolean hasNeighbour(BlockPos pos) {
        for (EnumFacing facing : EnumFacing.VALUES) {
            if (facing != EnumFacing.UP && !isGap(pos.offset(facing))) return true;
        }
        return false;
    }

    // keep the yaw locked and only tilt until the crosshair is on the right face
    private BlockPlacement aim(EntityPlayerSP player, float yaw, BlockPos target) {
        BlockPlacement best = null;
        for (float p = 90.0F; p >= 45.0F; p -= 0.5F) {
            BlockPlacement hit = finder.raycastPlacement(player, new Vec2f(yaw, p), List.of(target), null);
            if (hit != null && (best == null || Math.abs(p - pitch) < Math.abs(best.angles.y - pitch))) best = hit;
        }
        return best;
    }

    // after movement fix so the keys stay locked to the bridge
    @EventHandler(priority = -50)
    public void onMovementInput(MovementInputEvent event) {
        if (!active()) return;
        event.forward = !back;
        event.back = back;
        event.right = strafe > 0;
        event.left = strafe < 0;
    }

    @EventHandler(priority = 11)
    public void onSprint(SprintEligibilityEvent event) {
        if (!active()) return;
        mc.gameSettings.keyBindSprint.pressed = true;
        sprintHeld = true;
    }

    @EventHandler
    public void onSafeWalk(SafeWalkEvent event) {
        if (active() && safeWalk.isEnabled() && mc.thePlayer != null && mc.thePlayer.onGround) event.safeWalk = true;
    }

    @EventHandler
    public void onInput(UserInputVerificationEvent event) {
        if (isEnabled() && mc.thePlayer != null && !InventoryStateTracker.isInServersideGui()) event.inputRequested = true;
    }

    @EventHandler(priority = 62)
    public void onAction(IngameActionEvent event) {
        if (!active()) return;
        Engine.mouseClickHelper.left.disabled = true;
        if (event.suppressActions || placement == null) {
            Engine.mouseClickHelper.right.disabled = true;
            return;
        }
        EntityPlayerSP player = mc.thePlayer;
        MovingObjectPosition hit = WorldUtil.rayTraceBlock(placement.pos, player,
                mc.playerController.getBlockReachDistance(), player.rotationYaw, player.rotationPitch);
        if (hit == null || hit.sideHit != placement.facing) return;
        mc.rightClickDelayTimer = 0;
        mc.objectMouseOver = new MovingObjectPosition(hit.hitVec, hit.sideHit, placement.pos);
        ServerTracker.INSTANCE.mouseOverOverridden = true;
        var click = Engine.mouseClickHelper.right;
        click.clicks = 1;
        click.down = Boolean.TRUE;
        click.holdTicks = 0;
        if (!swing.isEnabled()) click.swing = false;
        Engine.cpsCounter.recordClick();
        placement = null;
    }

    private boolean selectBlock() {
        ScaffoldModule scaffold = ScaffoldModule.INSTANCE;
        int held = Mc.heldSlot(mc.thePlayer.inventory);
        if (isBlock(scaffold, held) && !Engine.slotSpoofer.active) return true;
        if (!changeSlot.isEnabled()) return isBlock(scaffold, held);
        Integer slot = WorldUtil.findHotbarSlot(held, i -> isBlock(scaffold, i));
        if (slot == null) return false;
        SlotSpoofer spoofer = Engine.slotSpoofer;
        spoofer.slot = slot;
        spoofer.active = true;
        spoofer.field8 = spoofer.field12;
        spoofer.field17 = false;
        spoofer.renderSpoofed = false;
        return true;
    }

    private static boolean isBlock(ScaffoldModule scaffold, int slot) {
        if (slot < 0 || slot > 8) return false;
        ItemStack stack = mc.thePlayer.inventory.mainInventory[slot];
        return stack != null && stack.getItem() instanceof ItemBlock && scaffold.isUsableBlock(slot, stack);
    }

    @Override
    public boolean canToggle(boolean enabling) {
        return !enabling || mc.thePlayer != null;
    }

    @Override
    public void onEnable() {
        if (ScaffoldModule.INSTANCE.isEnabled()) ScaffoldModule.INSTANCE.toggle(false);
        placement = null;
        back = moving = ready = false;
        backTicks = 0;
        pitch = 80.0F;
        row = MathHelper.floor_double(mc.thePlayer.posY - 0.01D);
    }

    @Override
    public void onDisable() {
        placement = null;
        ready = false;
        if (!sprintHeld) return;
        sprintHeld = false;
        KeyBinding sprint = mc.gameSettings.keyBindSprint;
        sprint.pressed = GameSettings.isKeyDown(sprint);
    }

    @Override
    public String getDescription() {
        return "Flat scaffold that sprints between blocks and turns 90 degrees back to place (2/3 derp).";
    }

    public enum Side implements ModeOption {
        AUTO("Auto"), LEFT("Left"), RIGHT("Right");

        private final String name;

        Side(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }
    }
}
