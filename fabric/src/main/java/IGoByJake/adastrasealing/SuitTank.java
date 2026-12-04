package IGoByJake.adastrasealing;

import com.github.alexnijjar.ad_astra.items.armour.SpaceSuit;
import net.minecraft.world.item.ItemStack;

/**
 * The oxygen tank of a real Ad Astra suit chestplate, in millibuckets. Ad Astra 1.0 stores it in the item's NBT in
 * Fabric droplets (81 to the millibucket).
 */
public final class SuitTank {
    private static final long DROPLETS_PER_MB = 81;

    private SuitTank() {
    }

    /** Oxygen in the suit's tank, in millibuckets (0 if it isn't an Ad Astra suit). */
    public static long amount(ItemStack stack) {
        return stack.getItem() instanceof SpaceSuit suit ? suit.getAmount(stack) / DROPLETS_PER_MB : 0;
    }

    /** Size of the suit's tank, in millibuckets (0 if it isn't an Ad Astra suit). */
    public static long capacity(ItemStack stack) {
        return stack.getItem() instanceof SpaceSuit suit ? suit.getTankSize() / DROPLETS_PER_MB : 0;
    }

    /** Takes up to this many millibuckets out of the suit's tank and returns the stack (changed in place). */
    public static ItemStack drain(ItemStack stack, long millibuckets) {
        if (stack.getItem() instanceof SpaceSuit suit) {
            suit.setAmount(stack, Math.max(0, suit.getAmount(stack) - millibuckets * DROPLETS_PER_MB));
        }
        return stack;
    }
}
