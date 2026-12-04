package IGoByJake.adastrasealing.client;

import IGoByJake.adastrasealing.SealData;
import IGoByJake.adastrasealing.SealType;
import IGoByJake.adastrasealing.SuitLogic;
import com.github.alexnijjar.ad_astra.client.screens.PlayerOverlayScreen;
import com.github.alexnijjar.ad_astra.util.entity.OxygenUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Client side: Ad Astra's own oxygen HUD for mixed suits, and the sealed armor tooltip. */
public final class SealingClient {
    private SealingClient() {
    }

    /**
     * At the end of each client tick, after Ad Astra has decided whether to draw its oxygen tank (it only does for a
     * full real suit): for a mixed suit, switch it on and fill it from the chest piece.
     */
    public static void clientTick() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !SuitLogic.hasMixedSuit(player)) return;
        long capacity = SuitLogic.chestCapacity(player);
        if (capacity <= 0) return;
        PlayerOverlayScreen.shouldRenderOxygen = true;
        PlayerOverlayScreen.oxygenRatio = Mth.clamp((double) SuitLogic.chestOxygen(player) / capacity, 0.0, 1.0);
        PlayerOverlayScreen.doesNotNeedOxygen = OxygenUtils.entityHasOxygen(player.level, player) && !player.isUnderWater();
    }

    /** "Space Suit" (purple) or "Insulated Space Suit" (gold) under the item name, then the oxygen line for chest pieces. */
    public static void addTooltip(ItemStack stack, List<Component> tooltip) {
        SealType seal = SealData.getSeal(stack);
        if (!seal.isSealed()) return;
        List<Component> lines = new ArrayList<>();
        lines.add(new TranslatableComponent("tooltip.adastra_sealing.sealed." + seal.id())
                .withStyle(seal.protectsFromHeat() ? ChatFormatting.GOLD : ChatFormatting.LIGHT_PURPLE));
        if (SealData.hasTank(stack)) {
            long oxygen = SealData.getOxygen(stack);
            // Ad Astra's own suit line.
            lines.add(new TranslatableComponent("tooltip.ad_astra.space_suit", oxygen, SealData.getCapacity(stack))
                    .setStyle(Style.EMPTY.withColor(oxygen > 0 ? ChatFormatting.GREEN : ChatFormatting.RED)));
        }
        tooltip.addAll(Math.min(1, tooltip.size()), lines);
    }
}
