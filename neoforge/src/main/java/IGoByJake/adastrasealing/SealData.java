package IGoByJake.adastrasealing;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Everything this mod stores on an item lives in one compound, {@value #ROOT}, inside the item's custom data
 * ({@code minecraft:custom_data}), the same layout as the NBT used up to 1.20.4:
 * <ul>
 *   <li>{@code Seal}: "space" or "insulated" (sealed armor only)</li>
 *   <li>{@code Oxygen}: millibuckets of oxygen in a sealed chestplate's own tank</li>
 *   <li>{@code CapacityBonus}: extra tank capacity from Capacity Upgrades (sealed chestplates and Ad Astra suits)</li>
 * </ul>
 * Custom data is copied by anvils, enchanting, repairs and vanilla smithing upgrades.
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
        CustomData custom = stack.get(DataComponents.CUSTOM_DATA);
        if (custom == null || !custom.contains(ROOT)) return null;
        CompoundTag tag = custom.copyTag();
        return tag.contains(ROOT, Tag.TAG_COMPOUND) ? tag.getCompound(ROOT) : null;
    }

    private static void write(ItemStack stack, Consumer<CompoundTag> change) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            CompoundTag data = tag.getCompound(ROOT);
            change.accept(data);
            tag.put(ROOT, data);
        });
    }

    public static SealType getSeal(ItemStack stack) {
        CompoundTag data = read(stack);
        return data == null ? SealType.NONE : SealType.byId(data.getString(SEAL));
    }

    public static boolean isSealed(ItemStack stack) {
        return getSeal(stack).isSealed();
    }

    public static void setSeal(ItemStack stack, SealType type) {
        write(stack, data -> data.putString(SEAL, type.id()));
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
        write(stack, data -> data.putLong(BONUS, Math.max(0, bonus)));
    }

    /**
     * Size of a sealed chest piece's tank before any Capacity Upgrade, in millibuckets: the config's base capacity
     * (1,000), twice that for #adastra_sealing:netherite_tank (the netherite chestplate, so 2,000). Upgrading a sealed
     * diamond chestplate to netherite at the smithing table moves it up with it.
     */
    public static long getBaseCapacity(ItemStack stack) {
        long base = SealingConfig.baseCapacity();
        return stack.is(SuitLogic.NETHERITE_TANK) ? base * 2 : base;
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
        long clamped = Math.max(0, Math.min(amount, getCapacity(stack)));
        write(stack, data -> data.putLong(OXYGEN, clamped));
    }

    /** A copy with everything this mod stored removed (seal, oxygen, capacity bonus). Empty custom data is dropped so it stacks again. */
    public static ItemStack unsealed(ItemStack stack) {
        ItemStack result = stack.copy();
        CustomData.update(DataComponents.CUSTOM_DATA, result, tag -> tag.remove(ROOT));
        return result;
    }
}
