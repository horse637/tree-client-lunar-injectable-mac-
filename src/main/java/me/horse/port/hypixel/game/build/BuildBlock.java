package me.horse.port.hypixel.game.build;

import java.util.Objects;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.AxisAlignedBB;

public record BuildBlock(IBlockState state, AxisAlignedBB bounds) {
    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public boolean equals(Object other) {
        if (other == this) return true;
        if (!(other instanceof BuildBlock)) return false;
        BuildBlock block = (BuildBlock)other;
        if (!Objects.equals(this.bounds, block.bounds)) return false;
        if (!Objects.equals(this.state, block.state)) return false;
        return true;
    }

    @Override
    public int hashCode() {
        return 31 * Objects.hashCode(this.state) + Objects.hashCode(this.bounds);
    }

    @Override
    public String toString() {
        return "c[state=" + String.valueOf(this.state) + ", bounds=" + String.valueOf(this.bounds) + "]";
    }
}
