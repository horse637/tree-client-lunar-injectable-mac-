package me.horse.port.util;

import me.horse.port.Engine;
import me.horse.port.game.rewound.RewoundGame;
import me.horse.port.game.rewound.RewoundGameState;
import me.horse.port.hypixel.HypixelGame;
import me.horse.port.hypixel.HypixelGameState;
import me.horse.port.hypixel.game.hideandseek.HideAndSeekGameState;
import me.horse.port.module.impl.movement.scaffold.ScaffoldModule;
import me.horse.port.server.ServerType;
import me.horse.port.util.anticheat.ServerTracker;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.WorldSettings;
import me.horse.port.hypixel.game.hideandseek.HideAndSeekRole;
import me.horse.port.game.player.InventoryStateTracker;

public final class GameStateUtil implements MinecraftInstance {
    public static boolean isActiveUnlessPlacing() {
        if (ScaffoldModule.INSTANCE.isEnabled() && ScaffoldModule.INSTANCE.placeReady) return false;
        return isActive();
    }
    public static boolean isActiveUnlessScaffolding() {
        if (ScaffoldModule.INSTANCE.isEnabled() && ScaffoldModule.INSTANCE.placeReady) return false;
        return isActive();
    }
    public static boolean isActive() {
        var serverState = ServerTracker.INSTANCE.serverState;
        if (serverState != null && serverState.antiCheatModel != null) {
            if (serverState.antiCheatModel.serverType == ServerType.HYPIXEL) {
                HypixelGameState state = Engine.gameStateTracker.state;
                if (Boolean.TRUE.equals(state.lobby)) {
                    if (state.game != HypixelGame.DUELS || mc.thePlayer == null) return false;
                    ItemStack slot = mc.thePlayer.inventory.mainInventory[8];
                    if (slot == null || !(slot.getItem() instanceof ItemBlock)
                            || ((ItemBlock) slot.getItem()).getBlock() != Blocks.barrier) return false;
                }
                if (state instanceof HideAndSeekGameState
                        && ((HideAndSeekGameState) state).role == HideAndSeekRole.HIDER) return false;
                if (state.isSpecialState() != 0 || state.isSpectator()) return false;
                if (Boolean.FALSE.equals(state.lobby) && state.startTimer == null && state.game != HypixelGame.UHC_CHAMPIONS) return false;
            } else if (serverState.antiCheatModel.serverType == ServerType.REWOUND) {
                RewoundGameState rewound = Engine.rewoundGameTracker.state;
                if (Boolean.TRUE.equals(rewound.lobby)) {
                    if (rewound.game != RewoundGame.DUELS || mc.thePlayer == null) return false;
                    ItemStack slot = mc.thePlayer.inventory.mainInventory[0];
                    if (slot == null || slot.getItem() != Items.iron_sword) return false;
                }
                if (rewound.isInSpawn() || rewound.allowFlying) return false;
                if (Boolean.FALSE.equals(rewound.lobby) && rewound.startTimer == null) return false;
            }
        }
        return mc.thePlayer != null && mc.thePlayer.getHealth() > 0
                && mc.playerController.getCurrentGameType() != WorldSettings.GameType.SPECTATOR
                && !InventoryStateTracker.isInServersideGui();
    }
}
