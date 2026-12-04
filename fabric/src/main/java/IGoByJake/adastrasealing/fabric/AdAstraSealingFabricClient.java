package IGoByJake.adastrasealing.fabric;

import IGoByJake.adastrasealing.client.SealingClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;

public class AdAstraSealingFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> SealingClient.clientTick());
        ItemTooltipCallback.EVENT.register((stack, context, lines) -> SealingClient.addTooltip(stack, lines));
    }
}
