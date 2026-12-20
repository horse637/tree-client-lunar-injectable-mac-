package me.horse.module.impl.combat;

import me.horse.event.Listener;
import me.horse.event.Subscribe;
import me.horse.event.impl.ReachEvent;
import me.horse.module.Category;
import me.horse.module.Module;
import me.horse.module.ModuleInfo;
import me.horse.setting.NumberSetting;

@ModuleInfo(name = "Hitboxes", description = "Makes other players easier to hit", category = Category.COMBAT)
public final class Hitboxes extends Module {
    private final NumberSetting expand = register(new NumberSetting("Expand", 0.1, 0, 1, 0.01).unit(" blocks"));

    @Override
    public String getSuffix() {
        return expand.format();
    }

    @Subscribe
    private final Listener<ReachEvent> onReach = e -> e.expand += expand.getDouble();
}
