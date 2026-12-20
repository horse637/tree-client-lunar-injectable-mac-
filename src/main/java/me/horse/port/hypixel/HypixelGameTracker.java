package me.horse.port.hypixel;

import me.horse.port.Engine;
import me.horse.port.event.*;
import me.horse.port.game.server.AbstractGameTracker;
import me.horse.port.hypixel.game.TabTrackingGameState;
import me.horse.port.module.impl.exploit.playerdetect.hypixel.nick.NickedPlayer;
import me.horse.port.server.ServerType;
import me.horse.port.ui.hud.notification.NotificationBuilder;
import me.horse.port.util.MinecraftInstance;
import me.horse.port.util.SoundUtil;
import me.horse.port.util.anticheat.ServerTracker;
import java.util.ArrayList;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.*;
import me.horse.port.module.impl.combat.killaura.KillAuraModule;

public final class HypixelGameTracker extends AbstractGameTracker<HypixelGameState, HypixelGame> implements MinecraftInstance {
    public final ServerType server;
    public HypixelGameState state;
    public HypixelGameState previousTrackedState;
    public Object field16;

    public HypixelGameTracker(ServerType server, HypixelGameState initialState) {
        super(server, initialState);
        this.server = server;
        this.state = initialState;
    }

    public void reset() {
        state = HypixelGame.UNKNOWN_GAME.stateFactory.create();
        previousTrackedState = null;
    }

    private boolean isActiveServer() {
        var serverState = ServerTracker.INSTANCE.serverState;
        return serverState != null && serverState.antiCheatModel != null
                && serverState.antiCheatModel.serverType == this.server;
    }


    @EventHandler
    public void onPlayerKill(PlayerKillEvent event) {
        if (!isActiveServer()) return;
        if (!(state instanceof TabTrackingGameState) || !event.finalKill) return;
        if (event.victim.equals(mc.getSession().getUsername())) return;
        var team = mc.theWorld.getScoreboard().getPlayersTeam(event.victim);
        if (team == null) return;
        var result = ((TabTrackingGameState) state).recordKill(event.victim, event.killer, team);
    }

    @EventHandler
    public void onPacket(LowLevelPacketReceiveEvent event) {
        if (!isActiveServer()) return;
        Packet<?> packet = event.packet;
        if (packet instanceof S3BPacketScoreboardObjective) {
            if (state.game != HypixelGame.UNKNOWN_GAME && state.game != HypixelGame.DUELS) return;
            String title = ((S3BPacketScoreboardObjective) packet).func_149337_d();
            if (title == null) return;
            HypixelGame game = HypixelGame.fromName(title);
            if ((state.game != HypixelGame.UNKNOWN_GAME && game == HypixelGame.UNKNOWN_GAME) || state.game == game) return;
            setGame(game.stateFactory.create().copyFrom(state).locate());
            if (state.lobby != null && !state.lobby) {
                if (state instanceof TabTrackingGameState) {
                    if (previousTrackedState == null || previousTrackedState.getClass() != state.getClass()) {
                        previousTrackedState = state;
                    }
                } else if (state.game != HypixelGame.UNKNOWN_GAME) {
                    previousTrackedState = null;
                }
                state.onGameServer();
            }
        } else if (packet instanceof S30PacketWindowItems) {
            return;
        } else if (packet instanceof S01PacketJoinGame) {
            setGame(HypixelGame.UNKNOWN_GAME.stateFactory.create());
        }
        state.onPacket(packet, true);
    }

    @EventHandler(priority = 20)
    public void onPacketApplied(PacketAppliedEvent event) {
        if (isActiveServer() && state != null) {
            state.onPacket(event.packet, false);
        }
    }

    @EventHandler
    public void onLocrawPacket(DirectionalPacketEvent event) {
        if (isActiveServer() && state != null) {
            state.parseLocraw(event);
        }
    }

    @EventHandler
    public void onUpdate(CancellablePlayerUpdateEvent event) {
        if (!event.isCancelled() && isActiveServer() && state != null) {
            state.onUpdate();
        }
    }

    @EventHandler
    public void onDisconnect(DisconnectTeardownEvent event) {
        if (isActiveServer()) {
            reset();
        }
    }

    public void setGame(HypixelGameState state) {
        if (ServerTracker.INSTANCE != null) {
            if (KillAuraModule.INSTANCE != null && KillAuraModule.INSTANCE.isEnabled()
                    && state.game == HypixelGame.MURDER_MYSTERY) {
                KillAuraModule.INSTANCE.setEnabled(false, true);
            }
        }
        this.state = state;
    }

}
