package me.horse.port.module.impl.movement.scaffold;

final class NoAscendSwitchMap {

    /** ordinal -> case number: FLAT (0) -> 1, BUFFER (1) -> 2. */
    static final int[] $SwitchMap$NoAscendMode = new int[2];

    static {
        $SwitchMap$NoAscendMode[0] = 1;   // case FLAT
        $SwitchMap$NoAscendMode[1] = 2;   // case BUFFER
    }

    private NoAscendSwitchMap() {
    }
}
