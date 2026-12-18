package dev.hariporter.goggleplacement.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.compat.curios.GogglesCurioRenderer;
import dev.hariporter.goggleplacement.ClientPlacementConfig;
import dev.hariporter.goggleplacement.PlacementPolicy;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.theillusivec4.curios.api.SlotContext;

@Mixin(value=GogglesCurioRenderer.class,remap=false)
abstract class CurioGoggleDrawMixin {
    private static final String DRAW="render(Lnet/minecraft/world/item/ItemStack;Ltop/theillusivec4/curios/api/SlotContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/entity/RenderLayerParent;Lnet/minecraft/client/renderer/MultiBufferSource;IFFFFFF)V";
    private static final String TRANSLATE="Lcom/mojang/blaze3d/vertex/PoseStack;translate(DDD)V";
    @Inject(method=DRAW,at=@At("HEAD"),cancellable=true,require=1)
    private void goggleplacementPick(ItemStack item,SlotContext slot,PoseStack pose,RenderLayerParent<?,?> layer,
            MultiBufferSource buffers,int light,float swing,float speed,float partial,float age,float yaw,float pitch,CallbackInfo ci,
            @Share("goggleplacementPose") LocalRef<PlacementPolicy.Pose> chosen){
        var profile=PlacementPolicy.choose(!slot.entity().getItemBySlot(EquipmentSlot.HEAD).isEmpty(),ClientPlacementConfig.snapshot());
        chosen.set(profile);
        if(profile.hidden())ci.cancel();
    }
    @WrapOperation(method=DRAW,at=@At(value="INVOKE",target=TRANSLATE,ordinal=1),require=1)
    private void goggleplacementWithoutHelmet(PoseStack pose,double x,double y,double z,Operation<Void> vanilla,
            @Share("goggleplacementPose") LocalRef<PlacementPolicy.Pose> chosen){
        vanilla.call(pose,x,y+chosen.get().noHelmetShift(),z);
    }
    @ModifyExpressionValue(method=DRAW,at=@At(value="INVOKE",target="Lnet/minecraft/world/item/ItemStack;isEmpty()Z"),require=1)
    private boolean goggleplacementLoweringChoice(boolean original,@Share("goggleplacementPose") LocalRef<PlacementPolicy.Pose> chosen){
        return !chosen.get().helmetBranch();
    }
    @WrapOperation(method=DRAW,at=@At(value="INVOKE",target=TRANSLATE,ordinal=2),require=1)
    private void goggleplacementWithHelmet(PoseStack pose,double x,double y,double z,Operation<Void> vanilla,
            @Share("goggleplacementPose") LocalRef<PlacementPolicy.Pose> chosen){
        vanilla.call(pose,x,chosen.get().helmetY(),z);
    }
    @WrapOperation(method=DRAW,at=@At(value="INVOKE",target="Lcom/mojang/math/Axis;rotationDegrees(F)Lorg/joml/Quaternionf;",ordinal=1),require=1)
    private Quaternionf goggleplacementFlip(Axis axis,float value,Operation<Quaternionf> vanilla,
            @Share("goggleplacementPose") LocalRef<PlacementPolicy.Pose> chosen){
        return vanilla.call(axis,chosen.get().helmetXDegrees());
    }
}
