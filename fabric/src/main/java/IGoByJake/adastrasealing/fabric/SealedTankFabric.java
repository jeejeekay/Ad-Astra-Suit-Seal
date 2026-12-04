package IGoByJake.adastrasealing.fabric;

import IGoByJake.adastrasealing.Oxygen;
import IGoByJake.adastrasealing.SealData;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleVariantItemStorage;
import net.minecraft.world.item.ItemStack;

/**
 * The oxygen tank of a sealed chestplate as a Fabric item fluid storage. Amounts are stored in the item's NBT in
 * millibuckets (like on Forge); Fabric counts in droplets, 81 to the millibucket.
 */
@SuppressWarnings("UnstableApiUsage")
public class SealedTankFabric extends SingleVariantItemStorage<FluidVariant> {
    private static final long DROPLETS_PER_MB = FluidConstants.BUCKET / 1000;

    private final ContainerItemContext context;

    public SealedTankFabric(ContainerItemContext context) {
        super(context);
        this.context = context;
    }

    @Override
    protected FluidVariant getBlankResource() {
        return FluidVariant.blank();
    }

    @Override
    protected FluidVariant getResource(ItemVariant currentVariant) {
        return SealData.getOxygen(currentVariant.toStack()) > 0 ? FluidVariant.of(Oxygen.fluid()) : FluidVariant.blank();
    }

    @Override
    protected long getAmount(ItemVariant currentVariant) {
        return SealData.getOxygen(currentVariant.toStack()) * DROPLETS_PER_MB;
    }

    @Override
    protected long getCapacity(FluidVariant variant) {
        return SealData.getCapacity(ctxStack()) * DROPLETS_PER_MB;
    }

    @Override
    protected ItemVariant getUpdatedVariant(ItemVariant currentVariant, FluidVariant newResource, long newAmount) {
        ItemStack stack = currentVariant.toStack();
        SealData.setOxygen(stack, newResource.isBlank() ? 0 : newAmount / DROPLETS_PER_MB);
        return ItemVariant.of(stack);
    }

    /** Only Ad Astra's oxygen goes in. */
    @Override
    protected boolean canInsert(FluidVariant resource) {
        return Oxygen.is(resource.getFluid());
    }

    private ItemStack ctxStack() {
        return context.getItemVariant().toStack();
    }
}
