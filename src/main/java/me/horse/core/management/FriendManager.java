package me.horse.core.management;

import java.awt.Color;
import java.io.File;
import me.horse.core.enums.ChatColors;

public class FriendManager extends PlayerFileManager {
    public FriendManager() {
        super(new File("./tree/", "friends.txt"), new Color(ChatColors.DARK_GREEN.toRgb()));
    }
}
