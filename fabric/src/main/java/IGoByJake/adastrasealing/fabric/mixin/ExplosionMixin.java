package IGoByJake.adastrasealing.fabric.mixin;

import IGoByJake.adastrasealing.SealingLogic;
import com.github.alexnijjar.ad_astra.entities.mobs.SulfurCreeperEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;

/** Sulfur Creeper oxygen drain on Fabric (Forge uses ExplosionEvent.Detonate). Uses the same hit list Ad Astra does. */
@Mixin(Explosion.class)
public abstract class ExplosionMixin {
    @Shadow
    @Final
    @Nullable
    private Entity source;

    @Shadow
    @Final
    private Level level;

    @Inject(method = "explode", at = @At("TAIL"))
    private void adastra_sealing$sulfurCreeper(CallbackInfo ci) {
        if (level.isClientSide() || !(source instanceof SulfurCreeperEntity)) return;
        for (Player player : new ArrayList<>(((Explosion) (Object) this).getHitPlayers().keySet())) {
            SealingLogic.onSulfurCreeperHit(player);
        }
    }
}
