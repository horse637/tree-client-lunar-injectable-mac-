package me.horse.port.hypixel.game.build;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import me.horse.port.hypixel.HypixelGame;
import me.horse.port.hypixel.HypixelGameState;
import me.horse.port.hypixel.game.build.BuildBlock;
import me.horse.port.util.ChatUtil;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S30PacketWindowItems;
import net.minecraft.network.play.server.S45PacketTitle;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.StringUtils;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public final class SpeedBuildersGameState
extends HypixelGameState {
    public BlockPos platform;
    public final Map<BlockPos, BuildBlock> build = new HashMap<BlockPos, BuildBlock>();
    public boolean building;
    public Object field56;
    public static final List<BlockPos> PLATFORMS = List.of(new BlockPos(45, 71, -18), new BlockPos(-16, 71, 45), new BlockPos(18, 71, 45), new BlockPos(45, 71, 16), new BlockPos(-18, 71, -45), new BlockPos(-45, 71, -16), new BlockPos(-45, 71, 18), new BlockPos(16, 71, -45));

    public SpeedBuildersGameState() {
        super(HypixelGame.SPEED_BUILDERS);
    }

    public void findPlatform() {
        double distance = Double.MAX_VALUE;
        this.platform = null;
        for (BlockPos candidate : PLATFORMS) {
            double next = candidate.distanceSqToCenter(SpeedBuildersGameState.mc.thePlayer.posX, SpeedBuildersGameState.mc.thePlayer.posY, SpeedBuildersGameState.mc.thePlayer.posZ);
            if (!(next < distance)) continue;
            this.platform = candidate;
            distance = next;
        }
    }

    public void onPacket(Packet<?> packet, boolean before) {
        super.onPacket(packet, before);
        if (!before) {
            return;
        }
        if (packet instanceof S30PacketWindowItems) {
            S30PacketWindowItems items = (S30PacketWindowItems)packet;
            if (this.startTimer != null && items.func_148911_c() == 0) {
                this.building = Arrays.stream(items.getItemStacks()).anyMatch(stack -> stack != null && stack.getItem() instanceof ItemBlock);
            }
        } else if (packet instanceof S45PacketTitle) {
            S45PacketTitle title = (S45PacketTitle)packet;
            if (title.getMessage() == null || !"5".equals(StringUtils.stripControlCodes((String)title.getMessage().getUnformattedText())) || this.building) {
                return;
            }
            mc.addScheduledTask(() -> {
                boolean found;
                this.build.clear();
                if (this.platform == null) {
                    return;
                }
                int y = 0;
                do {
                    found = false;
                    for (int x = -5; x <= 5; ++x) {
                        for (int z = -5; z <= 5; ++z) {
                            BlockPos pos = this.platform.add(x, y + 1, z);
                            IBlockState state = SpeedBuildersGameState.mc.theWorld.getBlockState(pos);
                            Block block = state.getBlock();
                            if (block == Blocks.air) continue;
                            block.setBlockBoundsBasedOnState((IBlockAccess)SpeedBuildersGameState.mc.theWorld, pos);
                            AxisAlignedBB bounds = block.getSelectedBoundingBox((World)SpeedBuildersGameState.mc.theWorld, pos);
                            this.build.put(pos, new BuildBlock(state, bounds));
                            found = true;
                        }
                    }
                } while (found || ++y < 4);
                ChatUtil.sendClientMessage((Object)("Updated build: " + this.build.size()));
            });
        }
    }

    public void onUpdate() {
        if (this.startTimer != null && this.platform == null && SpeedBuildersGameState.mc.thePlayer.capabilities.allowFlying) {
            this.findPlatform();
        }
    }
}
