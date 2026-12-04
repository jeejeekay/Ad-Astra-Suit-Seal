package IGoByJake.adastrasealing.neoforge;

import IGoByJake.adastrasealing.AdAstraSealing;
import IGoByJake.adastrasealing.SealData;
import IGoByJake.adastrasealing.SuitLogic;
import IGoByJake.adastrasealing.neoforge.loot.AddItemModifier;
import com.mojang.serialization.MapCodec;
import earth.terrarium.adastra.common.items.armor.SpaceSuitItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@Mod(AdAstraSealing.MODID)
public class AdAstraSealingNeoForge {
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, AdAstraSealing.MODID);
    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<AddItemModifier>> ADD_ITEM_MODIFIER =
            LOOT_MODIFIERS.register("add_item", () -> AddItemModifier.CODEC);

    public AdAstraSealingNeoForge(IEventBus modBus, ModContainer container) {
        AdAstraSealing.init();
        LOOT_MODIFIERS.register(modBus);
        container.registerConfig(ModConfig.Type.COMMON, SealingConfigNeoForge.SPEC);
        SealingConfigNeoForge.bind();
        modBus.addListener(this::commonSetup);
        modBus.addListener(this::addToCreativeTabs);
        modBus.addListener(this::registerCapabilities);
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

    /**
     * Every chest item gets the oxygen tank; it only exists once the item is sealed (the provider returns null
     * otherwise, so other mods' tanks on the same item still work). Botarium finds item tanks through this
     * capability, so Ad Astra's oxygen loader and gas tanks fill a sealed chestplate like a real suit.
     */
    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        Item[] chestItems = BuiltInRegistries.ITEM.stream()
                .filter(item -> SuitLogic.isChestItem(item) && !(item instanceof SpaceSuitItem))
                .toArray(Item[]::new);
        event.registerItem(Capabilities.FluidHandler.ITEM,
                (stack, context) -> SealData.hasTank(stack) ? new SealedTankNeoForge(stack) : null,
                chestItems);
    }
}
