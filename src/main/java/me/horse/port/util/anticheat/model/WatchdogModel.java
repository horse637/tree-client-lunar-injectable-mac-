package me.horse.port.util.anticheat.model;

import me.horse.port.Engine;
import me.horse.port.server.ServerType;
import me.horse.port.util.anticheat.blocker.BlockerState;
import me.horse.port.util.anticheat.model.check.*;
import me.horse.port.anticheat.impl.WatchdogAntiCheat;
import me.horse.port.anticheat.feature.ModuleFeature;
import me.horse.port.hypixel.HypixelGame;
import me.horse.port.logging.Logger;
import me.horse.port.logging.LogLevel;
import me.horse.port.ui.hud.notification.NotificationBuilder;
import me.horse.port.util.SoundUtil;
import net.minecraft.util.IChatComponent;
import net.minecraft.network.play.server.S40PacketDisconnect;
import net.minecraft.command.NumberInvalidException;
import java.util.*;
import java.util.stream.IntStream;
import me.horse.port.module.impl.combat.killaura.KillAuraModule;
import me.horse.port.event.ScreenEventPhase;

public final class WatchdogModel extends AntiCheatModel {
    public boolean ipBanMode;
    public Object field24;

    public WatchdogModel(boolean ipBanMode) { this(ServerType.HYPIXEL, ipBanMode); }

    public WatchdogModel(ServerType serverType, boolean ipBanMode) {
        super(serverType, new ScoreboardCheck(), new ChatFormatCheck(), new EntityStatusCheck(),
                new JoinGameCheck(), new InternalErrorCheck(), new TransactionDelayCheck(), new PayloadCheck());
        field8 = "/wdr %s";
        this.ipBanMode = ipBanMode;
        byte[] ids = {0, 3, 2, 4, 1, 5, 6};
        for (int n = 0; n < checks.length; n++) checks[n].id = ids[n];
    }

    public void setServerData(BlockerState server) {
        super.setServerData(server);
        if (server.featureBlocker.getAntiCheat(WatchdogAntiCheat.class) != null)
            throw new IllegalStateException("Anti-cheat model already registered");
        server.featureBlocker.antiCheats.put(WatchdogAntiCheat.class,
                new WatchdogAntiCheat(WatchdogModel::isRestrictionBypassed,
                        me.horse.port.anticheat.feature.Features.SCAFFOLD_NO_ASCEND,
                        me.horse.port.anticheat.feature.Features.NO_SLOW_HYPIXEL,
                        me.horse.port.anticheat.feature.Features.GAME_SPEED_HYPIXEL));
    }





    public static long parseBanDuration(List<IChatComponent> components) throws NumberInvalidException {
        long duration = 0L;
        for (String token : components.get(1).getUnformattedText().split(" ")) {
            char unit = token.charAt(token.length() - 1);
            int value = Integer.parseInt(token.substring(0, token.length() - 1));
            if (value < 0) throw new NumberInvalidException();
            switch (unit) {
                case 'd': duration += 86400000L * value; break;
                case 'h': duration += 3600000L * value; break;
                case 'm': duration += 60000L * value; break;
                case 's': duration += 1000L * value; break;
                default: break;
            }
        }
        if (duration < 1) throw new NumberInvalidException();
        return duration;
    }

    public static boolean containsAlmostOneDay(String text, int seconds) {
        return text.contains("23h 59m " + seconds + "s");
    }

    public boolean isInstantBan(String text) {
        return IntStream.iterate(60, seconds -> seconds - 1)
                .takeWhile(seconds -> seconds >= 0)
                .anyMatch(seconds -> containsAlmostOneDay(text, seconds));
    }

    public boolean allowsCapabilityC() {
        if ((KillAuraModule.INSTANCE.flags & 2) != 0
                && KillAuraModule.INSTANCE.targetSelector.rotationTarget != null
                && me.horse.port.module.impl.movement.inventorymove.InventoryMoveModule.INSTANCE.isEnabled()) {
            me.horse.port.module.impl.movement.inventorymove.InventoryMoveMode mode =
                    me.horse.port.module.impl.movement.inventorymove.InventoryMoveModule.INSTANCE.mode.getValue();
        }
        var state = Engine.gameStateTracker.state;
        return state.startTimer != null && !state.ended
                && !state.isSpectator() && (state.game.flags & 0x82) == 0;
    }

    public boolean allowsCapabilityD() { return true; }

    public static boolean isRestrictionBypassed() {
        var state = Engine.gameStateTracker.state;
        return state.lobby == null || state.game == HypixelGame.HOUSING;
    }
}
