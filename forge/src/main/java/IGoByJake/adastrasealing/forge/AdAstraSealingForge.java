package IGoByJake.adastrasealing.forge;

import IGoByJake.adastrasealing.AdAstraSealing;
import IGoByJake.adastrasealing.forge.loot.AddItemModifier;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(AdAstraSealing.MODID)
public class AdAstraSealingForge {
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, AdAstraSealing.MODID);
    public static final RegistryObject<Codec<AddItemModifier>> ADD_ITEM_MODIFIER =
            LOOT_MODIFIERS.register("add_item", AddItemModifier.CODEC);

    public AdAstraSealingForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        AdAstraSealing.init();
        LOOT_MODIFIERS.register(modBus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, SealingConfigForge.SPEC);
        SealingConfigForge.bind();
        modBus.addListener(this::commonSetup);
        modBus.addListener(this::addToCreativeTabs);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // Ad Astra keeps its listeners in plain lists, so add ours on the main thread.
        event.enqueueWork(AdAstraSealing::setup);
    }

    private void addToCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == AdAstraSealing.AD_ASTRA_TAB || event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            AdAstraSealing.templates().forEach(event::accept);
        }
    }
}
