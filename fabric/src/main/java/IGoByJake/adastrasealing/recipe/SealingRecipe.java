package IGoByJake.adastrasealing.recipe;

import IGoByJake.adastrasealing.AdAstraSealing;
import IGoByJake.adastrasealing.SealData;
import IGoByJake.adastrasealing.SealType;
import IGoByJake.adastrasealing.SealingLogic;
import IGoByJake.adastrasealing.SuitLogic;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.LegacyUpgradeRecipe;
import net.minecraft.world.level.Level;

/**
 * Smithing table: any armor piece + the matching suit piece = the same armor piece, sealed. (Before 1.20 the smithing
 * table has no template slot.)
 * <p>
 * The result is a copy of the armor piece with a marker added, so its looks, stats, enchantments, damage and any
 * other NBT stay as they were.
 *
 * <pre>
 * {
 *   "type": "adastra_sealing:sealing",
 *   "addition": { "tag": "adastra_sealing:space_suit_pieces" },
 *   "seal": "space"
 * }
 * </pre>
 * "seal" is "space" or "insulated". The addition must be worn in the same slot as the armor piece.
 */
public class SealingRecipe extends LegacyUpgradeRecipe {
    private final ResourceLocation id;
    private final Ingredient addition;
    private final SealType seal;

    public SealingRecipe(ResourceLocation id, Ingredient addition, SealType seal) {
        super(id, Ingredient.EMPTY, addition, ItemStack.EMPTY);
        this.id = id;
        this.addition = addition;
        this.seal = seal;
    }

    /** Any armor that isn't already sealed this well. A space-sealed piece can still be made insulated. */
    public boolean isBaseIngredient(ItemStack stack) {
        EquipmentSlot slot = SuitLogic.armorSlot(stack);
        if (slot == null) return false;
        if (SuitLogic.isRealSuitPiece(stack) || stack.is(SuitLogic.CANNOT_BE_SEALED)) return false;
        if (slot == EquipmentSlot.CHEST && !SuitLogic.isChestItem(stack.getItem())) return false;
        return SealData.getSeal(stack).ordinal() < seal.ordinal();
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        return addition.test(stack);
    }

    @Override
    public boolean matches(Container container, Level level) {
        ItemStack base = container.getItem(0);
        ItemStack suitPiece = container.getItem(1);
        if (!isBaseIngredient(base) || !addition.test(suitPiece)) return false;
        // A helmet is sealed with a suit helmet, boots with suit boots, and so on.
        return SuitLogic.armorSlot(base) == SuitLogic.armorSlot(suitPiece);
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        ItemStack result = container.getItem(0).copy();
        result.setCount(1);
        SealData.setSeal(result, seal);
        if (SealData.hasTank(result)) {
            // Oxygen left in the suit chestplate being used up moves into the new tank.
            long carried = SealingLogic.oxygenIn(container.getItem(1));
            if (carried > 0) {
                SealData.setOxygen(result, SealData.getOxygen(result) + carried);
            }
        }
        return result;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean isIncomplete() {
        return addition.isEmpty();
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return AdAstraSealing.SEALING_SERIALIZER;
    }

    public static class Serializer implements RecipeSerializer<SealingRecipe> {
        @Override
        public SealingRecipe fromJson(ResourceLocation id, JsonObject json) {
            Ingredient addition = Ingredient.fromJson(json.get("addition"));
            String sealName = GsonHelper.getAsString(json, "seal");
            SealType seal = SealType.byId(sealName);
            if (!seal.isSealed()) {
                throw new JsonSyntaxException("Unknown seal '" + sealName + "', expected 'space' or 'insulated'");
            }
            return new SealingRecipe(id, addition, seal);
        }

        @Override
        public SealingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            Ingredient addition = Ingredient.fromNetwork(buffer);
            SealType seal = buffer.readEnum(SealType.class);
            return new SealingRecipe(id, addition, seal);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, SealingRecipe recipe) {
            recipe.addition.toNetwork(buffer);
            buffer.writeEnum(recipe.seal);
        }
    }
}
