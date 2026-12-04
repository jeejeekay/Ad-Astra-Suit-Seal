package IGoByJake.adastrasealing.fabric;

import IGoByJake.adastrasealing.AdAstraSealing;
import IGoByJake.adastrasealing.SealData;
import IGoByJake.adastrasealing.SealingLogic;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.minecraft.world.item.CreativeModeTabs;

public class AdAstraSealingFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        SealingConfigFabric.load();
        AdAstraSealing.init();
        AdAstraSealing.setup();

        // The oxygen tank of a sealed chestplate. Botarium (and so Ad Astra's loader and gas tanks) finds item
        // tanks through this lookup. The fallback is asked for every item; it only answers for sealed chest items.
        FluidStorage.ITEM.registerFallback((stack, context) -> SealData.hasTank(stack) ? new SealedTankFabric(context) : null);

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> !SealingLogic.blocksDamage(entity, source));

        LootTableEvents.MODIFY.register((resourceManager, lootManager, id, tableBuilder, source) ->
                TemplateLootFabric.modify(resourceManager, id, tableBuilder));

        ItemGroupEvents.modifyEntriesEvent(AdAstraSealing.AD_ASTRA_TAB).register(entries -> AdAstraSealing.templates().forEach(entries::accept));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(entries -> AdAstraSealing.templates().forEach(entries::accept));
    }
}
