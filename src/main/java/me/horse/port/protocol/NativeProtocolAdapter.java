package me.horse.port.protocol;

public class NativeProtocolAdapter extends ProtocolAdapter {
    public Object field8;

    public NativeProtocolAdapter() {
        this.interactionHandler = new me.horse.port.protocol.interaction.NativeInteractionHandler();
    }
}
