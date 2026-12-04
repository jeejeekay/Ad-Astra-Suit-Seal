package IGoByJake.adastrasealing;

import IGoByJake.adastrasealing.recipe.CapacityUpgradeRecipe;
import IGoByJake.adastrasealing.recipe.SealingRecipe;

/**
 * Ad Astra Space Suit Sealing for Minecraft 1.19 (Ad Astra's older API).
 * <p>
 * The smithing table before 1.20 has two slots and no templates, so sealing is armor + the matching suit piece, and a
 * Capacity Upgrade is a sealed chest piece + a tank. There are no template items on these versions.
 */
public final class AdAstraSealing {
    public static final String MODID = "adastra_sealing";

    public static final SealingRecipe.Serializer SEALING_SERIALIZER = new SealingRecipe.Serializer();
    public static final CapacityUpgradeRecipe.Serializer CAPACITY_UPGRADE_SERIALIZER = new CapacityUpgradeRecipe.Serializer();

    private AdAstraSealing() {
    }
}
