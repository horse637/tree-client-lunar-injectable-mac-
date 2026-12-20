package me.horse.port.module.impl.combat.killaura.target;

import me.horse.port.util.Timer;

public class SwitchTarget {
    public final Timer timer = new Timer();
    public final int entityId;
    public boolean attacked;
    public SwitchTarget(int entityId) { this.entityId = entityId; }
}
