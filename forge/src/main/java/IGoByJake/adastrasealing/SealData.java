package IGoByJake.adastrasealing;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Everything this mod stores on an item lives in one NBT compound, {@value #ROOT}:
 * <ul>
 *   <li>{@code Seal}: "space" or "insulated" (sealed armor only)</li>
 *   <li>{@code Oxygen}: millibuckets of oxygen in a sealed chestplate's own tank</li>
 *   <li>{@code CapacityBonus}: extra tank capacity from Capacity Upgrades (sealed chestplates and Ad Astra suits)</li>
 * </ul>
 * It is ordinary item NBT, so it survives anvils, enchanting, repairs and vanilla smithing upgrades.
 */
public final class SealData {
    public static final String ROOT = "AdAstraSealing";
    private static final String SEAL = "Seal";
    private static final String OXYGEN = "Oxygen";
    private static final String BONUS = "CapacityBonus";

    private SealData() {
    }

    @Nullable
    private static CompoundTag read(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(ROOT, Tag.TAG_COMPOUND)) return null;
        return tag.getCompound(ROOT);
    }

    public static SealType getSeal(ItemStack stack) {
        CompoundTag data = read(stack);
        return data == null ? SealType.NONE : SealType.byId(data.getString(SEAL));
    }

    public static boolean isSealed(ItemStack stack) {
        return getSeal(stack).isSealed();
    }

    public static void setSeal(ItemStack stack, SealType type) {
        stack.getOrCreateTagElement(ROOT).putString(SEAL, type.id());
    }

    /** True for a sealed item that is worn on the chest: those carry their own oxygen tank. */
    public static boolean hasTank(ItemStack stack) {
        return !stack.isEmpty() && SuitLogic.isChestItem(stack.getItem()) && isSealed(stack);
    }

    public static long getCapacityBonus(ItemStack stack) {
        CompoundTag data = read(stack);
        return data == null ? 0 : Math.max(0, data.getLong(BONUS));
    }

    public static void setCapacityBonus(ItemStack stack, long bonus) {
        stack.getOrCreateTagElement(ROOT).putLong(BONUS, Math.max(0, bonus));
    }

    /**
     * Size of a sealed chest piece's tank before any Capacity Upgrade, in millibuckets: the config's base capacity
     * (1,000) for Space Suit sealing, twice that (2,000) for Insulated sealing, like Ad Astra's netherite space suit.
     * Insulating a space-sealed chest piece raises it and keeps the oxygen inside.
     */
    public static long getBaseCapacity(ItemStack stack) {
        long base = SealingConfig.baseCapacity();
        return getSeal(stack).protectsFromHeat() ? base * 2 : base;
    }

    /** Capacity of a sealed chestplate's own tank, in millibuckets. */
    public static long getCapacity(ItemStack stack) {
        long base = getBaseCapacity(stack);
        long capacity = base + getCapacityBonus(stack);
        return Math.max(1, Math.min(capacity, Math.max(base, SealingConfig.maxCapacity())));
    }

    /** Oxygen in a sealed chestplate's own tank, in millibuckets. */
    public static long getOxygen(ItemStack stack) {
        CompoundTag data = read(stack);
        return data == null ? 0 : Math.max(0, Math.min(data.getLong(OXYGEN), getCapacity(stack)));
    }

    public static void setOxygen(ItemStack stack, long amount) {
        stack.getOrCreateTagElement(ROOT).putLong(OXYGEN, Math.max(0, Math.min(amount, getCapacity(stack))));
    }

    /** A copy with everything this mod stored removed (seal, oxygen, capacity bonus). Empty tags are dropped so it stacks again. */
    public static ItemStack unsealed(ItemStack stack) {
        ItemStack result = stack.copy();
        CompoundTag tag = result.getTag();
        if (tag != null) {
            tag.remove(ROOT);
            if (tag.isEmpty()) result.setTag(null);
        }
        return result;
    }
}
