package dev.hariporter.goggleplacement;

public final class PlacementPolicy {
    private PlacementPolicy() {}
    public record Settings(double withoutHelmetOffset,boolean hideWithoutHelmet,boolean disableAutoLowering,
            double withHelmetOffset,boolean flipWithHelmet,boolean hideWithHelmet) {
        public static final Settings DEFAULTS=new Settings(.5,false,true,0,false,false);
        public Settings {
            if (!bounded(withoutHelmetOffset)||!bounded(withHelmetOffset))
              throw new IllegalArgumentException("Offsets must be finite and between -0.5 and 0.5");
        }
        private static boolean bounded(double x){return Double.isFinite(x)&&x>=-.5&&x<=.5;}
    }
    public record Pose(boolean helmetBranch,boolean hidden,double noHelmetShift,double helmetY,float helmetXDegrees) {}
    public static Pose choose(boolean wornHeadItem,Settings settings) {
        boolean helmetBranch=wornHeadItem&&!settings.disableAutoLowering();
        boolean flip=settings.flipWithHelmet();
        // Constants and signed slider behavior from the pinned upstream Forge renderer.
        return new Pose(helmetBranch,helmetBranch?settings.hideWithHelmet():settings.hideWithoutHelmet(),
                helmetBranch?0.0:(.5-settings.withoutHelmetOffset())/2.0,
                (flip?-.368:-.25)-(settings.withHelmetOffset()*(flip?-1:1)),flip?360F:180F);
    }
}
