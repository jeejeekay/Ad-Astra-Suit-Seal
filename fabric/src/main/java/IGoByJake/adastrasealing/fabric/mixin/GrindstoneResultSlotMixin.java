package IGoByJake.adastrasealing.fabric.mixin;

import IGoByJake.adastrasealing.SealingLogic;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Unsealing gives no experience (the enchantments stay on the item). The grindstone's result slot is an anonymous
 * class inside GrindstoneMenu; if a Minecraft version numbers it differently this simply doesn't apply.
 * <p>
 * The menu is found through the player taking the result, not through the slot's hidden link to its menu
 * ({@code this$0}): that field only has that name in a dev run, so shadowing it failed in real installs.
 * {@code onTake} awards the experience straight away (through {@code access.execute}), so the flag set here is
 * current when {@code getExperienceAmount} runs.
 */
@Mixin(targets = "net.minecraft.world.inventory.GrindstoneMenu$4")
public abstract class GrindstoneResultSlotMixin {
    @Unique
    private boolean adastra_sealing$unsealing;

    @Inject(method = "onTake", at = @At("HEAD"), require = 1)
    private void adastra_sealing$checkUnsealing(Player player, ItemStack taken, CallbackInfo ci) {
        adastra_sealing$unsealing = false;
        if (player.containerMenu instanceof GrindstoneMenu menu) {
            Container inputs = ((GrindstoneMenuAccessor) menu).adastra_sealing$repairSlots();
            adastra_sealing$unsealing = !SealingLogic.grindstoneResult(inputs.getItem(0), inputs.getItem(1)).isEmpty();
        }
    }

    @Inject(method = "getExperienceAmount", at = @At("HEAD"), cancellable = true, require = 1)
    private void adastra_sealing$noExperience(Level level, CallbackInfoReturnable<Integer> cir) {
        if (adastra_sealing$unsealing) {
            cir.setReturnValue(0);
        }
    }
}
