package me.horse.module.impl.combat;

import me.horse.event.Listener;
import me.horse.event.Subscribe;
import me.horse.event.impl.TickEvent;
import me.horse.module.Category;
import me.horse.module.Module;
import me.horse.module.ModuleInfo;
import me.horse.setting.BooleanSetting;
import me.horse.setting.NumberSetting;
import me.horse.util.InvUtil;
import me.horse.util.TargetUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.MovingObjectPosition;
import org.lwjgl.input.Mouse;

// swaps to your best sword after you've been aiming at a player for a moment
@ModuleInfo(name = "AutoWeapon", description = "Swaps to your weapon when you aim at a player", category = Category.COMBAT)
public final class AutoWeapon extends Module {
    private final NumberSetting activation = register(new NumberSetting("Activation time", 100, 0, 250, 50).unit("ms"));
    private final BooleanSetting mousePressed = register(new BooleanSetting("Mouse pressed", false));

    private int aimTicks;

    @Subscribe
    private final Listener<TickEvent> onTick = e -> {
        if (!isInGame() || mc.currentScreen != null || mc.thePlayer.isUsingItem()) {
            aimTicks = 0;
            return;
        }
        MovingObjectPosition mop = mc.objectMouseOver;
        if (mop == null || !(mop.entityHit instanceof EntityPlayer) || TargetUtil.teammate((EntityPlayer) mop.entityHit)
                || InvUtil.holdingWeapon() || mousePressed.isEnabled() && !Mouse.isButtonDown(0)) {
            aimTicks = 0;
            return;
        }
        int slot = bestWeapon();
        if (slot < 0 || slot == mc.thePlayer.inventory.currentItem) {
            aimTicks = 0;
            return;
        }
        if (aimTicks++ >= activation.getInt() / 50) mc.thePlayer.inventory.currentItem = slot;
    };

    private int bestWeapon() {
        int best = -1;
        double bestDamage = 0;
        for (int i = 0; i < 9; i++) {
            ItemStack s = mc.thePlayer.inventory.getStackInSlot(i);
            if (s == null || !InvUtil.isWeapon(s)) continue;
            double dmg = s.getItem() instanceof ItemSword ? ((ItemSword) s.getItem()).getDamageVsEntity() + 4 : 1;
            dmg += net.minecraft.enchantment.EnchantmentHelper.getEnchantmentLevel(net.minecraft.enchantment.Enchantment.sharpness.effectId, s) * 1.25;
            if (dmg > bestDamage) {
                bestDamage = dmg;
                best = i;
            }
        }
        return best;
    }
}
