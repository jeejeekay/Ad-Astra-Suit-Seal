package IGoByJake.adastrasealing;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/** Ad Astra's oxygen fluid. */
public final class Oxygen {
    public static final ResourceLocation ID = new ResourceLocation("ad_astra", "oxygen");

    private Oxygen() {
    }

    public static Fluid fluid() {
        Fluid fluid = BuiltInRegistries.FLUID.get(ID);
        return fluid == null ? Fluids.EMPTY : fluid;
    }

    public static boolean is(Fluid fluid) {
        Fluid oxygen = fluid();
        return fluid != null && oxygen != Fluids.EMPTY && fluid.isSame(oxygen);
    }
}
