package IGoByJake.adastrasealing.fabric.mixin;

import IGoByJake.adastrasealing.SealingLogic;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fabric has no living-entity tick event; Forge uses LivingTickEvent. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void adastra_sealing$tick(CallbackInfo ci) {
        SealingLogic.onLivingTick((LivingEntity) (Object) this);
    }
}
