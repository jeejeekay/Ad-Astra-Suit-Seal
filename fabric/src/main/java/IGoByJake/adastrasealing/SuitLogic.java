package IGoByJake.adastrasealing;

import com.github.alexnijjar.ad_astra.items.armour.NetheriteSpaceSuit;
import com.github.alexnijjar.ad_astra.items.armour.SpaceSuit;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

/**
 * Which armor counts as a space suit. A "mixed suit" is all four armor slots filled with sealed pieces or real Ad Astra
 * suit pieces, at least one of them sealed (a full real suit is Ad Astra's business).
 */
public final class SuitLogic {
    public static final TagKey<Item> FREEZE_RESISTANT = adAstraTag("freeze_resistant");
    public static final TagKey<Item> HEAT_RESISTANT = adAstraTag("heat_resistant");
    public static final TagKey<Item> CANNOT_BE_SEALED =
            TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation(AdAstraSealing.MODID, "cannot_be_sealed"));
    /** Chest pieces whose sealed tank starts at twice the base capacity: the netherite chestplate. */
    public static final TagKey<Item> NETHERITE_TANK =
            TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation(AdAstraSealing.MODID, "netherite_tank"));

    private SuitLogic() {
    }

    private static TagKey<Item> adAstraTag(String name) {
        return TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation("ad_astra", name));
    }

    /** The armor slot an item is worn in, or null for anything that isn't armor (or an Elytra). */
    @Nullable
    public static EquipmentSlot armorSlot(ItemStack stack) {
        if (stack.isEmpty()) return null;
        EquipmentSlot slot = LivingEntity.getEquipmentSlotForItem(stack);
        return slot.getType() == EquipmentSlot.Type.ARMOR ? slot : null;
    }

    /** Chestplates and Elytras: the pieces that carry the oxygen tank. */
    public static boolean isChestItem(Item item) {
        if (item instanceof ArmorItem armor) return armor.getSlot() == EquipmentSlot.CHEST;
        return item instanceof ElytraItem;
    }

    public static boolean isRealSuitPiece(ItemStack stack) {
        return stack.getItem() instanceof SpaceSuit;
    }

    private static boolean allArmor(LivingEntity entity, Predicate<ItemStack> test) {
        for (ItemStack stack : entity.getArmorSlots()) {
            if (!test.test(stack)) return false;
        }
        return true;
    }

    public static boolean wearsAnySealed(LivingEntity entity) {
        for (ItemStack stack : entity.getArmorSlots()) {
            if (SealData.isSealed(stack)) return true;
        }
        return false;
    }

    public static boolean hasMixedSuit(LivingEntity entity) {
        return wearsAnySealed(entity) && allArmor(entity, s -> SealData.isSealed(s) || isRealSuitPiece(s));
    }

    /** Oxygen the worn chest piece holds right now, in millibuckets: a sealed tank or a real suit's tank. */
    public static long chestOxygen(LivingEntity entity) {
        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        if (SealData.hasTank(chest)) return SealData.getOxygen(chest);
        return SuitTank.amount(chest);
    }

    public static long chestCapacity(LivingEntity entity) {
        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        if (SealData.hasTank(chest)) return SealData.getCapacity(chest);
        return SuitTank.capacity(chest);
    }

    /** A mixed suit with oxygen in its chest piece. */
    public static boolean suppliesOxygen(LivingEntity entity) {
        return hasMixedSuit(entity) && chestOxygen(entity) > 0;
    }

    /** Space suits keep out the cold: sealed pieces, real suit pieces, or anything Ad Astra tags freeze resistant. */
    public static boolean protectsFromCold(LivingEntity entity) {
        return wearsAnySealed(entity) && allArmor(entity, s -> SealData.isSealed(s) || isRealSuitPiece(s) || s.is(FREEZE_RESISTANT));
    }

    /** Only Insulated sealing, netherite space suit pieces or Ad Astra's heat resistant tag keep out Venus's heat. */
    public static boolean protectsFromHeat(LivingEntity entity) {
        return wearsAnySealed(entity) && allArmor(entity, s -> SealData.getSeal(s).protectsFromHeat()
                || s.getItem() instanceof NetheriteSpaceSuit || s.is(HEAT_RESISTANT));
    }

    public static boolean isFireImmune(LivingEntity entity) {
        return wearsAnySealed(entity) && allArmor(entity, s -> SealData.getSeal(s).protectsFromHeat()
                || s.getItem() instanceof NetheriteSpaceSuit);
    }
}
