package IGoByJake.adastrasealing.forge;

import IGoByJake.adastrasealing.AdAstraSealing;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

@Mod(AdAstraSealing.MODID)
public class AdAstraSealingForge {
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, AdAstraSealing.MODID);

    static {
        RECIPE_SERIALIZERS.register("sealing", () -> AdAstraSealing.SEALING_SERIALIZER);
        RECIPE_SERIALIZERS.register("capacity_upgrade", () -> AdAstraSealing.CAPACITY_UPGRADE_SERIALIZER);
    }

    public AdAstraSealingForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        RECIPE_SERIALIZERS.register(modBus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, SealingConfigForge.SPEC);
        SealingConfigForge.bind();
    }
}
