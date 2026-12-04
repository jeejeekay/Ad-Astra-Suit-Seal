package IGoByJake.adastrasealing.fabric.mixin;

import IGoByJake.adastrasealing.SealingLogic;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Fabric has no living-entity tick event; Forge uses LivingTickEvent. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void adastra_sealing$tick(CallbackInfo ci) {
        SealingLogic.onLivingTick((LivingEntity) (Object) this);
    }

    /** Insulated suits take no fire or lava damage (Fabric API for 1.18 has no damage event). */
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void adastra_sealing$hurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (SealingLogic.blocksDamage((LivingEntity) (Object) this, source)) cir.setReturnValue(false);
    }
}
