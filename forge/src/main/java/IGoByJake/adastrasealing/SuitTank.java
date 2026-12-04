package IGoByJake.adastrasealing;

import earth.terrarium.ad_astra.common.item.armor.SpaceSuit;
import earth.terrarium.botarium.common.fluid.base.FluidHolder;
import earth.terrarium.botarium.common.fluid.utils.FluidHooks;
import earth.terrarium.botarium.common.fluid.base.PlatformFluidItemHandler;
import earth.terrarium.botarium.common.item.ItemStackHolder;
import net.minecraft.world.item.ItemStack;

/**
 * The oxygen tank of a real Ad Astra suit chestplate, in millibuckets. Botarium counts in the loader's own unit
 * (droplets on Fabric), so everything is converted here.
 */
public final class SuitTank {
    private SuitTank() {
    }

    private static long perMillibucket() {
        return Math.max(1, FluidHooks.buckets(1) / 1000);
    }

    /** Oxygen in the suit's tank, in millibuckets (0 if it isn't an Ad Astra suit). */
    public static long amount(ItemStack stack) {
        if (!(stack.getItem() instanceof SpaceSuit)) return 0;
        return FluidHooks.safeGetItemFluidManager(stack)
                .map(tank -> tank.getFluidInTank(0).getFluidAmount() / perMillibucket()).orElse(0L);
    }

    /** Size of the suit's tank, in millibuckets (0 if it isn't an Ad Astra suit). */
    public static long capacity(ItemStack stack) {
        if (!(stack.getItem() instanceof SpaceSuit)) return 0;
        return FluidHooks.safeGetItemFluidManager(stack)
                .map(tank -> tank.getTankCapacity(0) / perMillibucket()).orElse(0L);
    }

    /** Takes up to this many millibuckets out of the suit's tank and returns the changed stack. */
    public static ItemStack drain(ItemStack stack, long millibuckets) {
        if (!(stack.getItem() instanceof SpaceSuit)) return stack;
        PlatformFluidItemHandler tank = FluidHooks.safeGetItemFluidManager(stack).orElse(null);
        if (tank == null) return stack;
        FluidHolder contents = tank.getFluidInTank(0);
        if (contents.isEmpty()) return stack;
        ItemStackHolder holder = new ItemStackHolder(stack);
        tank.extractFluid(holder, contents.copyWithAmount(millibuckets * perMillibucket()), false);
        return holder.getStack();
    }
}
