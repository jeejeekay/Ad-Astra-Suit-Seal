package IGoByJake.adastrasealing.neoforge;

import IGoByJake.adastrasealing.Oxygen;
import IGoByJake.adastrasealing.SealData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import org.jetbrains.annotations.NotNull;

/**
 * The oxygen tank of a sealed chestplate, as NeoForge's item fluid handler. It reads and writes the item's NBT
 * directly (in millibuckets, like NeoForge), so copies of the stack never go stale.
 */
public class SealedTankNeoForge implements IFluidHandlerItem {
    private final ItemStack stack;

    public SealedTankNeoForge(ItemStack stack) {
        this.stack = stack;
    }

    private static boolean isOxygen(FluidStack fluid) {
        return !fluid.isEmpty() && Oxygen.is(fluid.getFluid());
    }

    @Override
    public @NotNull ItemStack getContainer() {
        return stack;
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public @NotNull FluidStack getFluidInTank(int tank) {
        long amount = SealData.getOxygen(stack);
        Fluid oxygen = Oxygen.fluid();
        if (amount <= 0 || oxygen == Fluids.EMPTY) return FluidStack.EMPTY;
        return new FluidStack(oxygen, (int) amount);
    }

    @Override
    public int getTankCapacity(int tank) {
        return (int) SealData.getCapacity(stack);
    }

    @Override
    public boolean isFluidValid(int tank, @NotNull FluidStack fluid) {
        return isOxygen(fluid);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (!isOxygen(resource)) return 0;
        long stored = SealData.getOxygen(stack);
        long filled = Math.max(0, Math.min(resource.getAmount(), SealData.getCapacity(stack) - stored));
        if (filled > 0 && action.execute()) {
            SealData.setOxygen(stack, stored + filled);
        }
        return (int) filled;
    }

    @Override
    public @NotNull FluidStack drain(FluidStack resource, FluidAction action) {
        if (!isOxygen(resource)) return FluidStack.EMPTY;
        return drain(resource.getAmount(), action);
    }

    @Override
    public @NotNull FluidStack drain(int maxDrain, FluidAction action) {
        long stored = SealData.getOxygen(stack);
        long drained = Math.max(0, Math.min(maxDrain, stored));
        Fluid oxygen = Oxygen.fluid();
        if (drained <= 0 || oxygen == Fluids.EMPTY) return FluidStack.EMPTY;
        if (action.execute()) {
            SealData.setOxygen(stack, stored - drained);
        }
        return new FluidStack(oxygen, (int) drained);
    }
}
