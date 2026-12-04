package IGoByJake.adastrasealing.mixin;

import IGoByJake.adastrasealing.SuitLogic;
import earth.terrarium.ad_astra.common.util.ModUtils;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ad Astra (before 1.20) asks these three helpers whether worn armor keeps out vacuum, cold and heat. A mixed suit
 * (sealed pieces with or without real suit pieces) answers yes the same way a real suit does; the oxygen it breathes
 * is taken in SealingLogic.onLivingTick.
 * <p>
 * The targets are Ad Astra's own methods (not obfuscated), hence remap = false. They are named without a descriptor
 * because on Fabric the LivingEntity in them has an intermediary name at runtime.
 */
@Mixin(value = ModUtils.class, remap = false)
public abstract class ModUtilsMixin {

    @Inject(method = "armourIsOxygenated", at = @At("HEAD"), cancellable = true, require = 0)
    private static void adastra_sealing$oxygen(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        if (SuitLogic.suppliesOxygen(entity)) cir.setReturnValue(true);
    }

    @Inject(method = "armourIsFreezeResistant", at = @At("HEAD"), cancellable = true, require = 0)
    private static void adastra_sealing$cold(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        if (SuitLogic.protectsFromCold(entity)) cir.setReturnValue(true);
    }

    @Inject(method = "armourIsHeatResistant", at = @At("HEAD"), cancellable = true, require = 0)
    private static void adastra_sealing$heat(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        if (SuitLogic.protectsFromHeat(entity)) cir.setReturnValue(true);
    }
}
