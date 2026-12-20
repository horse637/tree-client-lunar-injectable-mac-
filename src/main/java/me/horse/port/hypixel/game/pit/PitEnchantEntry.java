package me.horse.port.hypixel.game.pit;
import me.horse.port.util.StringUtil;
import net.minecraft.util.EnumChatFormatting;
public final class PitEnchantEntry {
    public final PitEnchant enchant;
    public final String level;
    public final EnumChatFormatting color;
    public Object field16;
    public PitEnchantEntry(PitEnchant enchant, int level, EnumChatFormatting color) {
        this.enchant = enchant;
        this.level = StringUtil.toRoman(level);
        this.color = color;
    }
}
