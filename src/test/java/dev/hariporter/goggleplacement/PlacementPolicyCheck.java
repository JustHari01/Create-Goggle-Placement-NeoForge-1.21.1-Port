package dev.hariporter.goggleplacement;
public final class PlacementPolicyCheck {
    private static void test(boolean a){if(!a)throw new AssertionError("Placement invariant");}
    private static boolean close(double a,double b){return Math.abs(a-b)<1e-10;}
    public static void main(String[] args){
        int cases=0;
        for(int bits=0;bits<32;bits++){
            boolean worn=(bits&1)!=0, disable=(bits&2)!=0, woHide=(bits&4)!=0, whHide=(bits&8)!=0, flip=(bits&16)!=0;
            for(double wo:new double[]{-.5,0,.5})for(double wh:new double[]{-.5,0,.5}){
                var d=PlacementPolicy.choose(worn,new PlacementPolicy.Settings(wo,woHide,disable,wh,flip,whHide));
                boolean branch=worn&&!disable;
                test(branch==d.helmetBranch() && d.hidden()==(branch?whHide:woHide));
                test(close(d.noHelmetShift(),branch?0:(.5-wo)/2.0));
                test(close(d.helmetY(),(flip?-.368:-.25)+(flip?wh:-wh)));
                test(d.helmetXDegrees()==(flip?360F:180F));
                cases++;
            }
        }
        test(!PlacementPolicy.choose(true,PlacementPolicy.Settings.DEFAULTS).helmetBranch());
        System.out.println("Goggle placement: "+cases+" exhaustive option/attachment combinations");
    }
}
