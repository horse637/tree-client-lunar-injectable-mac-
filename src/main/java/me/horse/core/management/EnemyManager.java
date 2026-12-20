package me.horse.core.management;

import java.awt.Color;
import java.io.File;
import me.horse.core.enums.ChatColors;

public class EnemyManager extends PlayerFileManager {
    public EnemyManager() {
        super(new File("./tree/", "enemies.txt"), new Color(ChatColors.DARK_RED.toRgb()));
    }
}
