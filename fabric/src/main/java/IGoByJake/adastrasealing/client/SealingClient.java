package IGoByJake.adastrasealing.client;

import IGoByJake.adastrasealing.Oxygen;
import IGoByJake.adastrasealing.SealData;
import IGoByJake.adastrasealing.SealType;
import IGoByJake.adastrasealing.SuitLogic;
import IGoByJake.adastrasealing.SuitTank;
import com.mojang.blaze3d.vertex.PoseStack;
import earth.terrarium.adastra.api.systems.PlanetData;
import earth.terrarium.adastra.client.config.AdAstraConfigClient;
import earth.terrarium.adastra.client.utils.ClientData;
import earth.terrarium.adastra.common.items.armor.SpaceSuitItem;
import earth.terrarium.adastra.common.utils.TooltipUtils;
import earth.terrarium.common_storage_lib.resources.ResourceStack;
import earth.terrarium.common_storage_lib.resources.fluid.FluidResource;
import earth.terrarium.common_storage_lib.resources.fluid.util.FluidAmounts;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Client-side drawing shared by both loaders: the oxygen bar and the tooltip lines. */
public final class SealingClient {
    // Ad Astra's own HUD art and tooltip text, so sealed armor looks exactly like a real suit.
    private static final ResourceLocation OXYGEN_TANK_EMPTY = ResourceLocation.fromNamespaceAndPath("ad_astra", "textures/gui/sprites/overlay/oxygen_tank_empty.png");
    private static final ResourceLocation OXYGEN_TANK = ResourceLocation.fromNamespaceAndPath("ad_astra", "textures/gui/sprites/overlay/oxygen_tank.png");
    private static final String AD_ASTRA_FLUID_LINE = "tooltip.ad_astra.fluid";

    private SealingClient() {
    }

    /**
     * The oxygen bar. A copy of the oxygen part of Ad Astra's OverlayScreen.render (same textures, same position,
     * scale and colours, read from Ad Astra's client config), drawn only for suits that include a sealed piece.
     * Ad Astra draws its own bar for sets made only of its suit pieces, so the two never show together.
     */
    public static void renderHud(GuiGraphics graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || player.isSpectator()) return;
        if (minecraft.getDebugOverlay().showDebugScreen()) return;
        if (!SuitLogic.hasMixedSuit(player)) return;
        long capacity = SuitLogic.chestCapacity(player);
        if (capacity <= 0) return;
        long amount = SuitLogic.chestOxygen(player);

        Font font = minecraft.font;
        PoseStack poseStack = graphics.pose();

        double ratio = (double) amount / capacity;
        int barHeight = (int) (ratio * 52);

        int x = AdAstraConfigClient.oxygenBarX;
        int y = AdAstraConfigClient.oxygenBarY;
        float scale = AdAstraConfigClient.oxygenBarScale;

        poseStack.pushPose();
        poseStack.scale(scale, scale, scale);
        graphics.blit(OXYGEN_TANK_EMPTY, x, y, 0, 0, 62, 52, 62, 52);
        graphics.blit(OXYGEN_TANK, x, y + 52 - barHeight, 0, 52 - barHeight, 62, barHeight, 62, 52);

        String text = String.format("%.1f%%", ratio * 100);
        int textWidth = font.width(text);
        int color = ratio <= 0 ? 0xDC143C : 0xFFFFFF;
        PlanetData localData = ClientData.getLocalData();
        if (localData != null && localData.oxygen()) {
            color = 0x55ff55;
        }
        graphics.drawString(font, text, (int) (x + (62 - textWidth) / 2f), y + 52 + 3, color);
        poseStack.popPose();
    }

    /** Adds this mod's lines to an item's tooltip (straight under the name). */
    public static void addTooltip(ItemStack stack, List<Component> tooltip) {
        SealType seal = SealData.getSeal(stack);

        if (seal.isSealed()) {
            List<Component> lines = new ArrayList<>();
            lines.add(Component.translatable("tooltip.adastra_sealing.sealed." + seal.id())
                    .withStyle(seal.protectsFromHeat() ? ChatFormatting.GOLD : ChatFormatting.LIGHT_PURPLE));
            if (SealData.hasTank(stack)) {
                lines.add(oxygenLine(SealData.getOxygen(stack), SealData.getCapacity(stack)));
            }
            // Ad Astra's own Space Suit description ("Hold SHIFT for more information"). Insulated pieces don't get
            // Ad Astra's netherite suit text (Jake: no extreme-heat note on sealed suits).
            if (!seal.protectsFromHeat()) {
                TooltipUtils.addDescriptionComponent(lines,
                        Component.translatable("info.ad_astra.space_suit").withStyle(ChatFormatting.GRAY));
            }
            tooltip.addAll(Math.min(1, tooltip.size()), lines);
            return;
        }

        // A real Ad Astra suit with Capacity Upgrades: make sure its oxygen line shows the upgraded size.
        if (stack.getItem() instanceof SpaceSuitItem && SealData.getCapacityBonus(stack) > 0) {
            Component corrected = oxygenLine(SuitTank.amount(stack), SuitTank.capacity(stack));
            for (int i = 0; i < tooltip.size(); i++) {
                if (tooltip.get(i).getContents() instanceof TranslatableContents contents
                        && AD_ASTRA_FLUID_LINE.equals(contents.getKey())) {
                    tooltip.set(i, corrected);
                    break;
                }
            }
        }
    }

    /** "250 / 1K Oxygen" in gold: the same line, wording and number format Ad Astra shows on its suits. Amounts in mB. */
    /** Ad Astra's own oxygen line ("Oxygen: 250 mB / 1,000 mB"), built by Ad Astra so it matches a real suit's. */
    private static Component oxygenLine(long amount, long capacity) {
        ResourceStack<FluidResource> contents = amount > 0
                ? new ResourceStack<>(FluidResource.of(Oxygen.fluid()), FluidAmounts.toPlatformAmount(amount))
                : ResourceStack.EMPTY_FLUID;
        return TooltipUtils.getFluidComponent(contents, FluidAmounts.toPlatformAmount(capacity), Oxygen.fluid());
    }
}
