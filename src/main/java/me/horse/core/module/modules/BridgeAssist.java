package me.horse.core.module.modules;

import me.horse.core.event.EventTarget;
import me.horse.core.event.events.Render2DEvent;
import me.horse.core.event.events.RightClickMouseEvent;
import me.horse.core.event.events.TickEvent;
import me.horse.core.module.Module;
import me.horse.core.property.properties.BooleanProperty;
import me.horse.core.property.properties.FloatProperty;
import me.horse.core.property.properties.IntProperty;
import me.horse.core.property.properties.ModeProperty;
import me.horse.core.util.BlockSelect;
import me.horse.core.util.ItemUtil;
import me.horse.core.util.KeyUtil;
import me.horse.util.Drift;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

import java.util.concurrent.ThreadLocalRandom;

// sneaks for you right at the edge while bridging, unsneaks once you're back over a block
public class BridgeAssist extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public final FloatProperty edgeOffset = new FloatProperty("edge-offset", 0.2999F, 0.0F, 0.2999F);
    public final IntProperty unsneakDelay = new IntProperty("unsneak-delay", 50, 50, 300);
    public final ModeProperty selectBlocks = new ModeProperty("select-blocks", 1, BlockSelect.MODES);
    public final BooleanProperty randomize = new BooleanProperty("randomize", false);
    public final BooleanProperty sneakOnJump = new BooleanProperty("sneak-on-jump", false);
    public final BooleanProperty avoidDoubleSneaking = new BooleanProperty("avoid-double-sneaking", false);
    public final BooleanProperty sneakKeyPressed = new BooleanProperty("sneak-key-pressed", true);
    public final BooleanProperty holdingBlocks = new BooleanProperty("holding-blocks", true);
    public final BooleanProperty lookingDown = new BooleanProperty("looking-down", true);
    public final BooleanProperty notMovingForward = new BooleanProperty("not-moving-forward", false);
    public final BooleanProperty showBlocksLeft = new BooleanProperty("show-blocks-left", true);
    public final ModeProperty blocksCount = new ModeProperty("blocks-count", 0, new String[]{"Inventory", "Hotbar", "Held"}, this.showBlocksLeft::getValue);
    public final ModeProperty blocksText = new ModeProperty("blocks-text", 0, new String[]{"Number and word", "Number"}, this.showBlocksLeft::getValue);
    public final ModeProperty blocksColour = new ModeProperty("blocks-colour", 0, new String[]{"By count", "White"}, this.showBlocksLeft::getValue);
    public final IntProperty blocksLowCount = new IntProperty("blocks-low-count", 16, 1, 64, this.showBlocksLeft::getValue);

    private boolean sneakOverridden;
    private int recentPlaceTicks;
    private boolean avoidDoubleSneakActive;
    private float unsneakTimer;
    private int holdingGraceTicks;
    private final Drift offsetDrift = new Drift();
    private final Drift delayDrift = new Drift();
    private final Drift spikeGate = new Drift();

    public BridgeAssist() {
        super("BridgeAssist", false, 0);
    }

    private KeyBinding sneakKey() {
        return mc.gameSettings.keyBindSneak;
    }

    // predicts where your feet land next tick and checks every block under them is air
    private boolean overAirEdge() {
        AxisAlignedBB box = mc.thePlayer.getEntityBoundingBox();
        double fx = (box.minX + box.maxX) * 0.5;
        double fy = box.minY - 0.01;
        double fz = (box.minZ + box.maxZ) * 0.5;

        double offset = this.edgeOffset.getValue();
        if (this.randomize.getValue()) {
            offset = Math.max(0.0, offset - this.offsetDrift.sample(0.0, 0.15, 5.0));
        }

        GameSettings gs = mc.gameSettings;
        float forward = (gs.keyBindForward.isKeyDown() ? 1.0F : 0.0F) - (gs.keyBindBack.isKeyDown() ? 1.0F : 0.0F);
        float strafe = (gs.keyBindLeft.isKeyDown() ? 1.0F : 0.0F) - (gs.keyBindRight.isKeyDown() ? 1.0F : 0.0F);
        double dx = 0.0;
        double dz = 0.0;
        float len = strafe * strafe + forward * forward;
        if (len >= 1.0E-4F) {
            len = Math.max(1.0F, MathHelper.sqrt_float(len));
            float f = mc.thePlayer.getAIMoveSpeed() / len;
            float s = strafe * f;
            float w = forward * f;
            float sin = MathHelper.sin(mc.thePlayer.rotationYaw * (float) Math.PI / 180.0F);
            float cos = MathHelper.cos(mc.thePlayer.rotationYaw * (float) Math.PI / 180.0F);
            dx = s * cos - w * sin;
            dz = w * cos + s * sin;
        }
        double px = fx + mc.thePlayer.motionX + dx;
        double py = fy + mc.thePlayer.motionY;
        double pz = fz + mc.thePlayer.motionZ + dz;

        int minX = MathHelper.floor_double(px - offset);
        int minZ = MathHelper.floor_double(pz - offset);
        int maxX = MathHelper.floor_double(px + offset);
        int maxZ = MathHelper.floor_double(pz + offset);
        int y = MathHelper.floor_double(py);

        if (!air(minX, y, minZ)) return false;
        if (minZ != maxZ && !air(minX, y, maxZ)) return false;
        if (minX == maxX) return true;
        if (!air(maxX, y, minZ)) return false;
        if (minZ == maxZ) return true;
        return air(maxX, y, maxZ);
    }

    private static boolean air(int x, int y, int z) {
        return Block.getIdFromBlock(mc.theWorld.getBlockState(new BlockPos(x, y, z)).getBlock()) == 0;
    }

    private void release(boolean physical) {
        if (this.sneakOverridden) {
            KeyUtil.setPressed(this.sneakKey(), physical);
        }
        this.sneakOverridden = false;
    }

    private boolean canEngage() {
        return mc.thePlayer.onGround || (this.sneakOnJump.getValue() && mc.thePlayer.motionY >= 0.0);
    }

    @EventTarget
    public void onTick(TickEvent event) {
        this.avoidDoubleSneakActive = false;
        if (!this.isEnabled() || !mc.inGameHasFocus) {
            return;
        }
        if (this.recentPlaceTicks > 0) {
            --this.recentPlaceTicks;
        }

        KeyBinding sneak = this.sneakKey();
        boolean physical = KeyUtil.physicallyDown(sneak);
        if (this.sneakKeyPressed.getValue() != physical) {
            this.release(physical);
            return;
        }
        if (this.lookingDown.getValue() && mc.thePlayer.rotationPitch < 65.0F) {
            this.release(physical);
            return;
        }
        if (this.notMovingForward.getValue() && mc.thePlayer.moveForward > 0.0F) {
            this.release(physical);
            return;
        }
        if (this.holdingBlocks.getValue()) {
            if (ItemUtil.isBlock(mc.thePlayer.getHeldItem())) {
                this.holdingGraceTicks = 2;
            } else if (this.holdingGraceTicks > 0) {
                --this.holdingGraceTicks;
            } else {
                this.release(physical);
                return;
            }
        }

        this.sneakOverridden = true;
        this.step(sneak);
        BlockSelect.select(this.selectBlocks.getValue());
    }

    private void step(KeyBinding sneak) {
        boolean avoid = this.avoidDoubleSneaking.getValue();
        if (sneak.isKeyDown()) {
            if (this.sneakKeyPressed.getValue()) {
                if (mc.thePlayer.moveForward >= 0.0F || this.recentPlaceTicks <= 0 || this.overAirEdge()) {
                    this.avoidDoubleSneakActive = avoid;
                    return;
                }
            } else if (this.canEngage() && this.overAirEdge()) {
                this.avoidDoubleSneakActive = avoid;
                return;
            }

            this.unsneakTimer -= 1.0F;
            if (this.unsneakTimer > 0.0F) {
                this.avoidDoubleSneakActive = avoid;
                return;
            }
            KeyUtil.setPressed(sneak, false);
            float next = this.unsneakDelay.getValue() / 50.0F;
            if (this.randomize.getValue()) {
                next += (float) this.delayDrift.sample(-0.5, 0.5, 30.0);
                if (this.spikeGate.chance(0.04, 0.08, 60.0)) {
                    next += ThreadLocalRandom.current().nextFloat() * 3.0F;
                }
            }
            this.unsneakTimer += next;
            return;
        }

        if (this.canEngage() && this.overAirEdge()) {
            KeyUtil.setPressed(sneak, true);
            this.avoidDoubleSneakActive = avoid;
        }
    }

    // stops the diagonal side-clicks that place a block next to the bridge instead of under you
    @EventTarget
    public void onRightClick(RightClickMouseEvent event) {
        if (!this.isEnabled() || this.recentPlaceTicks == 20) {
            return;
        }
        if (this.avoidDoubleSneakActive && this.misplace()) {
            event.setCancelled(true);
            return;
        }
        if (ItemUtil.isBlock(mc.thePlayer.getHeldItem())) {
            this.recentPlaceTicks = 20;
        }
    }

    private boolean misplace() {
        MovingObjectPosition mop = mc.objectMouseOver;
        if (mop == null || mop.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK
                || mop.sideHit.getIndex() < 2 || !mc.thePlayer.onGround) {
            return false;
        }
        GameSettings gs = mc.gameSettings;
        if (!gs.keyBindBack.isKeyDown() || gs.keyBindLeft.isKeyDown() || gs.keyBindRight.isKeyDown()) {
            return false;
        }
        float yaw = Math.abs(mc.thePlayer.rotationYaw % 90.0F);
        if (yaw < 30.0F || yaw > 60.0F) {
            return false;
        }
        Vec3 hit = mop.hitVec;
        double relY = hit.yCoord - mc.thePlayer.posY;
        if (Math.abs(hit.xCoord - mc.thePlayer.posX) > 1.0 || relY < -1.0 || relY > 0.0
                || Math.abs(hit.zCoord - mc.thePlayer.posZ) > 1.0) {
            return false;
        }
        BlockPos off = mop.getBlockPos().offset(mop.sideHit);
        boolean zInside = off.getZ() < mc.thePlayer.posZ && mc.thePlayer.posZ < off.getZ() + 1.0;
        boolean xInside = off.getX() < mc.thePlayer.posX && mc.thePlayer.posX < off.getX() + 1.0;
        double margin = xInside && zInside ? 0.25 : 0.15;
        double upper = 1.0 - margin;
        double fracX = Math.abs(hit.xCoord % 1.0);
        double fracZ = Math.abs(hit.zCoord % 1.0);
        return (fracX >= margin && fracX <= upper) || (fracZ >= margin && fracZ <= upper);
    }

    @EventTarget
    public void onRender2D(Render2DEvent event) {
        if (!this.isEnabled() || !this.showBlocksLeft.getValue() || mc.currentScreen != null
                || !ItemUtil.isBlock(mc.thePlayer.getHeldItem())) {
            return;
        }
        int count = BlockSelect.count(this.blocksCount.getValue());
        String text = this.blocksText.getValue() == 0 ? count + (count == 1 ? " block" : " blocks") : String.valueOf(count);
        int color = 0xFFFFFF;
        if (this.blocksColour.getValue() == 0) {
            int low = this.blocksLowCount.getValue();
            color = count <= low ? 0xFF5555 : count <= low * 4 ? 0xFFFF55 : 0x55FF55;
        }
        ScaledResolution sr = new ScaledResolution(mc);
        mc.fontRendererObj.drawStringWithShadow(text, sr.getScaledWidth() / 2.0F + 8.0F, sr.getScaledHeight() / 2.0F - 4.0F, color);
    }

    @Override
    public void onDisabled() {
        if (this.sneakOverridden && mc.thePlayer != null) {
            this.release(KeyUtil.physicallyDown(this.sneakKey()));
        }
        this.sneakOverridden = false;
        this.unsneakTimer = 0.0F;
    }
}
