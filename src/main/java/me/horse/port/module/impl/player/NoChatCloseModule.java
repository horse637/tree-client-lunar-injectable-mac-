package me.horse.port.module.impl.player;

import me.horse.port.module.Category;
import me.horse.port.module.UtilityModule;

public final class NoChatCloseModule extends UtilityModule {
    public static NoChatCloseModule INSTANCE;
    public NoChatCloseModule() {
        super("No Chat Close", Category.PLAYER);
        INSTANCE = this;
        setHidden(false);
    }

    @Override public String getDescription() {
        return "Prevents the server from forcefully closing your chat.";
    }
}
