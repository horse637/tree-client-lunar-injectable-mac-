package me.horse.port.module.impl.movement.antivoid;

import me.horse.port.Engine;
import me.horse.port.game.packet.PacketHold;
import me.horse.port.util.Simulation;
import me.horse.port.util.Timer;

final class BlinkAntiVoidState {
    public final PacketHold hold;
    public final Simulation simulation;
    public final FallSimulationResult safeState;
    public final MovementStateSnapshot walkingState;
    public final Timer timer;

    BlinkAntiVoidState(Simulation simulation, FallSimulationResult safeState, MovementStateSnapshot walkingState) {
        long now = System.currentTimeMillis();
        this.hold = Engine.outboundPacketQueue.addHold(null, false);
        this.simulation = simulation;
        this.safeState = safeState;
        this.walkingState = walkingState;
        this.timer = new Timer(now);
    }
}
