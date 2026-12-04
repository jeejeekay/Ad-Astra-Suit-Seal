package IGoByJake.adastrasealing;

import earth.terrarium.adastra.common.items.armor.SpaceSuitItem;
import earth.terrarium.common_storage_lib.context.impl.ModifyOnlyContext;
import earth.terrarium.common_storage_lib.fluid.FluidApi;
import earth.terrarium.common_storage_lib.resources.fluid.FluidResource;
import earth.terrarium.common_storage_lib.resources.fluid.util.FluidAmounts;
import earth.terrarium.common_storage_lib.storage.base.CommonStorage;
import net.minecraft.world.item.ItemStack;

/**
 * The oxygen tank of a real Ad Astra suit chestplate, in millibuckets. Ad Astra 1.21.1 keeps item tanks in
 * Common Storage Lib, which counts in the loader's own unit (droplets on Fabric), so everything is converted here.
 */
public final class SuitTank {
    private SuitTank() {
    }

    private static CommonStorage<FluidResource> storage(ModifyOnlyContext context) {
        return context.find(FluidApi.ITEM);
    }

    /** Oxygen in the suit's tank, in millibuckets (0 if it isn't an Ad Astra suit). */
    public static long amount(ItemStack stack) {
        if (!(stack.getItem() instanceof SpaceSuitItem)) return 0;
        CommonStorage<FluidResource> tank = storage(new ModifyOnlyContext(stack));
        return tank == null ? 0 : FluidAmounts.toMillibuckets(tank.getAmount(0));
    }

    /** Size of the suit's tank, in millibuckets (0 if it isn't an Ad Astra suit). */
    public static long capacity(ItemStack stack) {
        if (!(stack.getItem() instanceof SpaceSuitItem)) return 0;
        CommonStorage<FluidResource> tank = storage(new ModifyOnlyContext(stack));
        return tank == null ? 0 : FluidAmounts.toMillibuckets(tank.getLimit(0, FluidResource.BLANK));
    }

    /** Takes up to this many millibuckets out of the suit's tank. Changes the stack itself. */
    public static void drain(ItemStack stack, long millibuckets) {
        if (!(stack.getItem() instanceof SpaceSuitItem)) return;
        ModifyOnlyContext context = new ModifyOnlyContext(stack);
        CommonStorage<FluidResource> tank = storage(context);
        if (tank == null) return;
        FluidResource contents = tank.getResource(0);
        if (contents.isBlank()) return;
        tank.extract(contents, FluidAmounts.toPlatformAmount(millibuckets), false);
    }
}
