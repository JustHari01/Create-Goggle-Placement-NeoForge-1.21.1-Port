package dev.hariporter.goggleplacement;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class ClientPlacementConfig {
    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.DoubleValue WO_OFFSET,WH_OFFSET;
    private static final ModConfigSpec.BooleanValue WO_HIDE,WH_HIDE,DISABLE_LOWER,WH_FLIP;
    static {
        var b=new ModConfigSpec.Builder();
        b.comment("Settings used with no helmet or when automatic lowering is disabled.").push("withoutHelmet");
        WO_OFFSET=b.comment("Upstream slider, 0.5 is unshifted.").defineInRange("offset",.5,-.5,.5);
        WO_HIDE=b.comment("Hide the goggles in this pose, without unequipping.").define("hide",false);
        b.pop();
        b.comment("Settings used only when auto lowering is enabled and the head item slot is occupied.").push("withHelmet");
        DISABLE_LOWER=b.comment("If enabled, even a worn helmet uses the without-helmet profile.").define("disableAutoLowering",true);
        WH_OFFSET=b.defineInRange("offset",0.0,-.5,.5);
        WH_FLIP=b.define("flipUpsideDown",false);
        WH_HIDE=b.define("hide",false);
        b.pop();
        SPEC=b.build();
    }
    private ClientPlacementConfig(){}
    public static PlacementPolicy.Settings snapshot(){
        if(!SPEC.isLoaded())return PlacementPolicy.Settings.DEFAULTS;
        return new PlacementPolicy.Settings(WO_OFFSET.get(),WO_HIDE.get(),DISABLE_LOWER.get(),
                WH_OFFSET.get(),WH_FLIP.get(),WH_HIDE.get());
    }
}
