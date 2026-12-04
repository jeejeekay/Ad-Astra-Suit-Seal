package IGoByJake.adastrasealing.recipe;

import IGoByJake.adastrasealing.AdAstraSealing;
import IGoByJake.adastrasealing.SealData;
import IGoByJake.adastrasealing.SealingConfig;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.LegacyUpgradeRecipe;
import net.minecraft.world.level.Level;

/**
 * Smithing table: a sealed chest piece + a tank = a bigger oxygen tank. (Before 1.20 Ad Astra's own suits have a fixed
 * tank size, so only sealed chest pieces can be upgraded.)
 *
 * <pre>
 * {
 *   "type": "adastra_sealing:capacity_upgrade",
 *   "addition": { "item": "ad_astra:desh_tank" },
 *   "amount": 250,
 *   "max_capacity": 4000
 * }
 * </pre>
 * "amount" is the capacity added and "max_capacity" the tank size this upgrade stops at, both in millibuckets.
 */
public class CapacityUpgradeRecipe extends LegacyUpgradeRecipe {
    private final ResourceLocation id;
    private final Ingredient addition;
    private final int amount;
    private final int maxCapacity;

    public CapacityUpgradeRecipe(ResourceLocation id, Ingredient addition, int amount, int maxCapacity) {
        super(id, Ingredient.EMPTY, addition, ItemStack.EMPTY);
        this.id = id;
        this.addition = addition;
        this.amount = amount;
        this.maxCapacity = maxCapacity;
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        return addition.test(stack);
    }

    @Override
    public boolean matches(Container container, Level level) {
        return addition.test(container.getItem(1)) && !upgrade(container.getItem(0)).isEmpty();
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        return upgrade(container.getItem(0));
    }

    /** The upgraded copy, or empty if this chest piece can't take the upgrade. */
    private ItemStack upgrade(ItemStack base) {
        if (!SealData.hasTank(base)) return ItemStack.EMPTY;
        int max = Math.min(maxCapacity, SealingConfig.maxCapacity());
        long room = max - SealData.getCapacity(base);
        if (room <= 0) return ItemStack.EMPTY;
        ItemStack result = base.copy();
        result.setCount(1);
        SealData.setCapacityBonus(result, SealData.getCapacityBonus(base) + Math.min(amount, room));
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
        return AdAstraSealing.CAPACITY_UPGRADE_SERIALIZER;
    }

    public static class Serializer implements RecipeSerializer<CapacityUpgradeRecipe> {
        @Override
        public CapacityUpgradeRecipe fromJson(ResourceLocation id, JsonObject json) {
            Ingredient addition = Ingredient.fromJson(json.get("addition"));
            int amount = GsonHelper.getAsInt(json, "amount");
            if (amount <= 0) {
                throw new JsonSyntaxException("'amount' must be more than 0");
            }
            int maxCapacity = GsonHelper.getAsInt(json, "max_capacity", Integer.MAX_VALUE);
            return new CapacityUpgradeRecipe(id, addition, amount, maxCapacity);
        }

        @Override
        public CapacityUpgradeRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            Ingredient addition = Ingredient.fromNetwork(buffer);
            int amount = buffer.readVarInt();
            int maxCapacity = buffer.readVarInt();
            return new CapacityUpgradeRecipe(id, addition, amount, maxCapacity);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, CapacityUpgradeRecipe recipe) {
            recipe.addition.toNetwork(buffer);
            buffer.writeVarInt(recipe.amount);
            buffer.writeVarInt(recipe.maxCapacity);
        }
    }
}
