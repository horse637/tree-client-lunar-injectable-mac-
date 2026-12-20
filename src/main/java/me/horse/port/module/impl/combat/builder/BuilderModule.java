package me.horse.port.module.impl.combat.builder;

import me.horse.port.module.Category;
import me.horse.port.module.Module;
import me.horse.port.ui.hud.toggled.ToggledList;
import me.horse.port.module.impl.combat.builder.feature.BuilderFeature;
import me.horse.port.module.impl.combat.builder.feature.beddefense.BedDefenseFeature;
import me.horse.port.module.impl.combat.builder.feature.blockin.BlockInFeature;
import me.horse.port.module.impl.combat.builder.feature.headhitter.HeadHitterFeature;
import java.util.ArrayList;
import java.util.List;

public final class BuilderModule extends Module {
    public static BuilderModule INSTANCE;
    public final ArrayList<BuilderFeature> features;
    public final BuilderPlacer placer;
    private String suffix;
    public final BlockInFeature blockIn;
    public final BedDefenseFeature bedDefense;
    public final HeadHitterFeature headHitter;

    public BuilderModule() {
        super("Builder", Category.COMBAT);
        INSTANCE = this;
        features = new ArrayList<>();
        placer = new BuilderPlacer(this);
        bedDefense = new BedDefenseFeature(this, "module.builder.beddefense", "Builder Bed Defense");
        blockIn = new BlockInFeature(this, "module.builder.blockin", "Builder Block In");
        headHitter = new HeadHitterFeature(this, "module.builder.headhitter", "Builder Head Hitter");
        features.add(bedDefense);
        features.add(blockIn);
        features.add(headHitter);
    }

    @Override public void onEnable() { updateSuffix(); }

    @Override public void onDisable() {
        for (BuilderFeature feature : features) feature.deactivate();
    }

    @Override public String getSuffix() { return suffix; }

    public void updateSuffix() {
        StringBuilder result = new StringBuilder();
        for (BuilderFeature feature : features) {
            if (!feature.active) continue;
            if (result.length() != 0) result.append(", ");
            result.append(feature.name);
        }
        suffix = result.length() == 0 ? null : result.toString();
        if (ToggledList.INSTANCE != null) ToggledList.INSTANCE.dirty = true;
    }
}
