package IGoByJake.adastrasealing.fabric.mixin;

import IGoByJake.adastrasealing.SealingLogic;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Unsealing gives no experience (the enchantments stay on the item). The grindstone's result slot is an anonymous
 * class inside GrindstoneMenu; if a Minecraft version numbers it differently this simply doesn't apply.
 */
@Mixin(targets = "net.minecraft.world.inventory.GrindstoneMenu$4")
public abstract class GrindstoneResultSlotMixin {
    @Shadow(remap = false)
    @Final
    GrindstoneMenu this$0;

    @Inject(method = "getExperienceAmount", at = @At("HEAD"), cancellable = true, require = 0)
    private void adastra_sealing$noExperience(Level level, CallbackInfoReturnable<Integer> cir) {
        Container inputs = ((GrindstoneMenuAccessor) this$0).adastra_sealing$repairSlots();
        if (!SealingLogic.grindstoneResult(inputs.getItem(0), inputs.getItem(1)).isEmpty()) {
            cir.setReturnValue(0);
        }
    }
}
