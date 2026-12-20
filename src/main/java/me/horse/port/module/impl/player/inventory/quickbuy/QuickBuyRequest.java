package me.horse.port.module.impl.player.inventory.quickbuy;

import me.horse.port.util.Timer;

public final class QuickBuyRequest {
    public final ShopCategory category;
    public final Timer timer = new Timer();
    public QuickBuyRequest(ShopCategory category) { this.category = category; }
}
