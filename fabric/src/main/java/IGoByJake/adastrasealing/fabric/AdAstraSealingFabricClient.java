package IGoByJake.adastrasealing.fabric;

import IGoByJake.adastrasealing.client.SealingClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public class AdAstraSealingFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register((graphics, tickDelta) -> SealingClient.renderHud(graphics));
        ItemTooltipCallback.EVENT.register((stack, context, lines) -> SealingClient.addTooltip(stack, lines));
    }
}
