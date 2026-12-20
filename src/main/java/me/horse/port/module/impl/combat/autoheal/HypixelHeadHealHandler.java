package me.horse.port.module.impl.combat.autoheal;

import me.horse.port.Engine;
import me.horse.port.hypixel.HypixelGame;
import me.horse.port.hypixel.game.pit.PitGameState;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

final class HypixelHeadHealHandler extends RegenHealHandler {
    @Override public boolean accepts(Item item) {
        return item == Items.skull && Engine.gameStateTracker.state.game == HypixelGame.THE_HYPIXEL_PIT;
    }
    @Override public boolean shouldHeal(HealItemSettings settings, ItemStack stack, boolean urgent) {
        if (!(Engine.gameStateTracker.state instanceof PitGameState)) return super.shouldHeal(settings, stack, urgent);
        PitGameState state = (PitGameState) Engine.gameStateTracker.state;
        if (state.nearSpawn || !state.locationTimer.hasElapsed(1500L) || !settings.useTimer.hasElapsed(500L)) return false;
        if (stack.getDisplayName().startsWith(EnumChatFormatting.RED.toString())) return false;
        if (stack.stackSize == 2 && !hasStrongRegeneration() && urgent && settings.useTimer.hasElapsed(1500L)) return true;
        return super.shouldHeal(settings, stack, urgent);
    }
}
