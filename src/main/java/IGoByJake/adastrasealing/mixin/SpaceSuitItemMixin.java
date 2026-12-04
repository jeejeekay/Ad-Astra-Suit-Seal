package IGoByJake.adastrasealing.mixin;

import IGoByJake.adastrasealing.SealData;
import IGoByJake.adastrasealing.SuitLogic;
import earth.terrarium.adastra.common.items.armor.SpaceSuitItem;
import earth.terrarium.botarium.common.fluid.base.FluidHolder;
import earth.terrarium.botarium.common.fluid.impl.SimpleFluidContainer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.BiPredicate;

/**
 * Two changes to Ad Astra's suit item:
 * <ul>
 *   <li>A worn piece in {@code #adastra_sealing:not_a_suit} (and not sealed) means no full set, for every suit check
 *   Ad Astra makes (oxygen, cold, heat, fire, Sulfur Creepers, the HUD), since they all go through
 *   {@code SpaceSuitItem.hasFullSet(entity, tag)}.</li>
 *   <li>The tank change below.</li>
 * </ul>
 * Lets a Capacity Upgrade make a real Ad Astra suit's oxygen tank bigger.
 * <p>
 * Ad Astra builds a suit's tank with a fixed size. This swaps that fixed size for "the suit's size plus this
 * chestplate's CapacityBonus", read from the item each time it is asked, so the suit's own bar, HUD, loader and
 * gas tank refilling all see one bigger tank.
 * <p>
 * The target is Ad Astra's own method (not obfuscated), hence remap = false and no refmap. If a different Ad Astra
 * version doesn't match, the mixin is skipped quietly and CapacityUpgradeRecipe refuses to upgrade real suits.
 */
@Mixin(value = SpaceSuitItem.class, remap = false)
public abstract class SpaceSuitItemMixin {

    @Redirect(
            method = "getFluidContainer(Lnet/minecraft/world/item/ItemStack;)Learth/terrarium/botarium/common/fluid/impl/WrappedItemFluidContainer;",
            at = @At(
                    value = "NEW",
                    target = "(JILjava/util/function/BiPredicate;)Learth/terrarium/botarium/common/fluid/impl/SimpleFluidContainer;"),
            require = 0)
    private SimpleFluidContainer adastra_sealing$upgradableTank(long maxAmount, int tanks, BiPredicate<Integer, FluidHolder> filter, ItemStack holder) {
        return new SimpleFluidContainer(tank -> maxAmount + SealData.getCapacityBonus(holder), tanks, filter);
    }

    @Inject(
            method = "hasFullSet(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/tags/TagKey;)Z",
            at = @At("HEAD"),
            cancellable = true,
            require = 0)
    private static void adastra_sealing$notASuit(LivingEntity entity, TagKey<Item> tag, CallbackInfoReturnable<Boolean> cir) {
        if (SuitLogic.wearsNotASuit(entity)) cir.setReturnValue(false);
    }
}
