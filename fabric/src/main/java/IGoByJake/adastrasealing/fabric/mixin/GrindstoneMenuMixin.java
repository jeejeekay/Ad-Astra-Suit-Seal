package IGoByJake.adastrasealing.fabric.mixin;

import IGoByJake.adastrasealing.SealingLogic;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Grindstone unsealing on Fabric (Forge uses GrindstoneEvent.OnPlaceItem). */
@Mixin(GrindstoneMenu.class)
public abstract class GrindstoneMenuMixin {
    @Shadow
    @Final
    Container repairSlots;

    @Shadow
    @Final
    private Container resultSlots;

    @Inject(method = "createResult", at = @At("TAIL"))
    private void adastra_sealing$unseal(CallbackInfo ci) {
        ItemStack result = SealingLogic.grindstoneResult(repairSlots.getItem(0), repairSlots.getItem(1));
        if (!result.isEmpty()) {
            resultSlots.setItem(0, result);
            ((GrindstoneMenu) (Object) this).broadcastChanges();
        }
    }
}
