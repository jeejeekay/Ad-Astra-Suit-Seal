package IGoByJake.adastrasealing.fabric;

import IGoByJake.adastrasealing.AdAstraSealing;
import IGoByJake.adastrasealing.SealData;
import IGoByJake.adastrasealing.SealingLogic;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

@SuppressWarnings("UnstableApiUsage")
public class AdAstraSealingFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        SealingConfigFabric.load();
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, new ResourceLocation(AdAstraSealing.MODID, "sealing"), AdAstraSealing.SEALING_SERIALIZER);
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, new ResourceLocation(AdAstraSealing.MODID, "capacity_upgrade"), AdAstraSealing.CAPACITY_UPGRADE_SERIALIZER);

        // The oxygen tank of a sealed chest piece. Botarium (and so Ad Astra's loader and gas tanks) finds item
        // tanks through this lookup. The fallback is asked for every item; it only answers for sealed chest items.
        FluidStorage.ITEM.registerFallback((stack, context) -> SealData.hasTank(stack) ? new SealedTankFabric(context) : null);

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> !SealingLogic.blocksDamage(entity, source));
    }
}
