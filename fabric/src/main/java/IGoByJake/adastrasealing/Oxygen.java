package IGoByJake.adastrasealing;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/** Ad Astra's oxygen fluid, looked up by id so it works on every loader. */
public final class Oxygen {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("ad_astra", "oxygen");
    public static final TagKey<Fluid> TAG = TagKey.create(Registries.FLUID, ID);

    private Oxygen() {
    }

    /** Ad Astra's oxygen fluid, or empty if it is somehow missing. */
    public static Fluid fluid() {
        Fluid fluid = BuiltInRegistries.FLUID.get(ID);
        return fluid == null ? Fluids.EMPTY : fluid;
    }

    public static boolean is(Fluid fluid) {
        return fluid != null && fluid != Fluids.EMPTY && fluid.builtInRegistryHolder().is(TAG);
    }
}
