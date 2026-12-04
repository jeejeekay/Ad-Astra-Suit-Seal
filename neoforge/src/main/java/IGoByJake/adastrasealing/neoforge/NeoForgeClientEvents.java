package IGoByJake.adastrasealing.neoforge;

import IGoByJake.adastrasealing.AdAstraSealing;
import IGoByJake.adastrasealing.client.SealingClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@Mod.EventBusSubscriber(modid = AdAstraSealing.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class NeoForgeClientEvents {
    private NeoForgeClientEvents() {
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        SealingClient.renderHud(event.getGuiGraphics());
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        SealingClient.addTooltip(event.getItemStack(), event.getToolTip());
    }
}
