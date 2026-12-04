package IGoByJake.adastrasealing.forge;

import IGoByJake.adastrasealing.AdAstraSealing;
import IGoByJake.adastrasealing.client.SealingClient;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AdAstraSealing.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ForgeClientEvents {
    private ForgeClientEvents() {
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
