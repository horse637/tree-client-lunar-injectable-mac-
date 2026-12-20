package me.horse.hook;

import me.horse.core.Core;
import me.horse.core.module.modules.AntiDebuff;
import me.horse.mixin.IAccessorEntityLivingBase;
import net.minecraft.client.Minecraft;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import java.util.Map;

// pulls blindness/nausea out of the player's effects for the length of one vanilla call, then puts them back.
// redirects on those calls clash with other mods, this doesn't
public final class Debuffs {
    private static final Minecraft mc = Minecraft.getMinecraft();
    private static PotionEffect blindness;
    private static PotionEffect nausea;

    private Debuffs() {
    }

    public static void hide(boolean blind, boolean confusion) {
        if (mc.thePlayer == null || Core.moduleManager == null) return;
        AntiDebuff anti = (AntiDebuff) Core.moduleManager.modules.get(AntiDebuff.class);
        if (anti == null || !anti.isEnabled()) return;
        Map<Integer, PotionEffect> map = ((IAccessorEntityLivingBase) mc.thePlayer).tree$getActivePotionsMap();
        if (blind && anti.blindness.getValue() && blindness == null) blindness = map.remove(Potion.blindness.id);
        if (confusion && anti.nausea.getValue() && nausea == null) nausea = map.remove(Potion.confusion.id);
    }

    public static void restore() {
        if (mc.thePlayer == null) {
            blindness = nausea = null;
            return;
        }
        Map<Integer, PotionEffect> map = ((IAccessorEntityLivingBase) mc.thePlayer).tree$getActivePotionsMap();
        if (blindness != null) map.put(Potion.blindness.id, blindness);
        if (nausea != null) map.put(Potion.confusion.id, nausea);
        blindness = nausea = null;
    }
}
