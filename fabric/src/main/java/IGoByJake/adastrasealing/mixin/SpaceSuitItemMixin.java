package IGoByJake.adastrasealing.mixin;

import IGoByJake.adastrasealing.SealData;
import earth.terrarium.adastra.common.items.armor.SpaceSuitItem;
import earth.terrarium.common_storage_lib.context.ItemContext;
import earth.terrarium.common_storage_lib.fluid.impl.SimpleFluidStorage;
import earth.terrarium.common_storage_lib.fluid.util.FluidStorageData;
import earth.terrarium.common_storage_lib.resources.fluid.util.FluidAmounts;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Lets a Capacity Upgrade make a real Ad Astra suit's oxygen tank bigger.
 * <p>
 * Ad Astra builds a suit's tank with a fixed size. This adds the chestplate's CapacityBonus to that size when the
 * tank is built (every time it is looked up), so the suit's own bar, HUD, loader and gas tank refilling all see one
 * bigger tank.
 * <p>
 * The target is Ad Astra's own method (not obfuscated), hence remap = false. It is named without a descriptor because
 * on Fabric the Minecraft types in it have intermediary names at runtime. If a different Ad Astra version doesn't
 * match, the mixin is skipped quietly and CapacityUpgradeRecipe refuses to upgrade real suits.
 */
@Mixin(value = SpaceSuitItem.class, remap = false)
public abstract class SpaceSuitItemMixin {

    @Redirect(
            method = "getFluids",
            at = @At(
                    value = "NEW",
                    target = "earth/terrarium/common_storage_lib/fluid/impl/SimpleFluidStorage"),
            require = 0)
    private SimpleFluidStorage adastra_sealing$upgradableTank(ItemContext context, DataComponentType<FluidStorageData> type,
                                                            int size, long limit, ItemStack stack, ItemContext methodContext) {
        return new SimpleFluidStorage(context, type, size, limit + FluidAmounts.toPlatformAmount(SealData.getCapacityBonus(stack)));
    }
}
