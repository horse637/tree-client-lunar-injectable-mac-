package me.horse.util;

import me.horse.module.impl.combat.AntiBot;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

public final class TargetUtil implements MC {
    private TargetUtil() {
    }

    // same scoreboard team, or same colour code in front of the name
    public static boolean teammate(EntityPlayer player) {
        if (mc.thePlayer.isOnSameTeam(player)) {
            return true;
        }
        String mine = mc.thePlayer.getDisplayName().getFormattedText();
        String theirs = player.getDisplayName().getFormattedText();
        return colour(mine) != 0 && colour(mine) == colour(theirs);
    }

    private static char colour(String name) {
        int i = name.indexOf('\u00a7');
        return i >= 0 && i + 1 < name.length() ? name.charAt(i + 1) : 0;
    }

    public static boolean bot(EntityPlayer player) {
        if (mc.getNetHandler() == null) return false;
        NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(player.getUniqueID());
        return info == null || player.getName().isEmpty() || AntiBot.flagged(player);
    }

    public static boolean alive(Entity e) {
        return e instanceof EntityLivingBase ? ((EntityLivingBase) e).deathTime <= 0 && !e.isDead
                && ((EntityLivingBase) e).getHealth() > 0 : !e.isDead;
    }

    public static float armor(EntityLivingBase e) {
        float total = 0;
        for (int i = 1; i <= 4; i++) {
            ItemStack s = e.getEquipmentInSlot(i);
            if (s != null && s.getItem() instanceof ItemArmor) total += ((ItemArmor) s.getItem()).damageReduceAmount;
        }
        return total;
    }

    // closest real enemy player in range, null if none
    public static EntityPlayer closestEnemy(double range) {
        EntityPlayer best = null;
        double bestDist = range;
        for (EntityPlayer p : mc.theWorld.playerEntities) {
            if (p == mc.thePlayer || !alive(p) || bot(p) || teammate(p)) continue;
            double d = RotationUtil.distance(p);
            if (d <= bestDist) {
                bestDist = d;
                best = p;
            }
        }
        return best;
    }

    // colour of the name's team code, or -1 if it has none
    public static int nameColor(EntityPlayer p) {
        char c = colour(p.getDisplayName().getFormattedText());
        int i = "0123456789abcdef".indexOf(Character.toLowerCase(c));
        return i < 0 ? -1 : mc.fontRendererObj.getColorCode("0123456789abcdef".charAt(i)) | 0xFF000000;
    }
}
