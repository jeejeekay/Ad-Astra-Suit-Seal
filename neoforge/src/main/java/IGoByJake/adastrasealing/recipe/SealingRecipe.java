package IGoByJake.adastrasealing.recipe;

import IGoByJake.adastrasealing.AdAstraSealing;
import IGoByJake.adastrasealing.SealData;
import IGoByJake.adastrasealing.SealType;
import IGoByJake.adastrasealing.SealingLogic;
import IGoByJake.adastrasealing.SuitLogic;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Smithing table: sealing template + any armor piece + the matching suit piece = the same armor piece, sealed.
 * <p>
 * The result is a copy of the armor piece with a marker added, so its looks, stats, enchantments, damage and any
 * other NBT stay as they were. Vanilla's smithing_transform can't do this for "any item", so this is its own type.
 *
 * <pre>
 * {
 *   "type": "adastra_sealing:sealing",
 *   "template": { "item": "adastra_sealing:space_suit_sealing_template" },
 *   "addition": { "tag": "adastra_sealing:space_suit_pieces" },
 *   "seal": "space"
 * }
 * </pre>
 * "seal" is "space" or "insulated". The addition must be worn in the same slot as the armor piece.
 */
public class SealingRecipe implements SmithingRecipe {
    private final Ingredient template;
    private final Ingredient addition;
    private final SealType seal;

    public SealingRecipe(Ingredient template, Ingredient addition, SealType seal) {
        this.template = template;
        this.addition = addition;
        this.seal = seal;
    }

    public Ingredient template() {
        return template;
    }

    public Ingredient addition() {
        return addition;
    }

    @Override
    public boolean isTemplateIngredient(ItemStack stack) {
        return template.test(stack);
    }

    /** Any armor that isn't already sealed this well. A space-sealed piece can still be made insulated. */
    @Override
    public boolean isBaseIngredient(ItemStack stack) {
        EquipmentSlot slot = SuitLogic.armorSlot(stack);
        if (slot == null) return false;
        if (SuitLogic.isRealSuitPiece(stack) || stack.is(SuitLogic.CANNOT_BE_SEALED)) return false;
        // The oxygen tank can only be attached to ordinary chest items.
        if (slot == EquipmentSlot.CHEST && !SuitLogic.isChestItem(stack.getItem())) return false;
        return SealData.getSeal(stack).ordinal() < seal.ordinal();
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        return addition.test(stack);
    }

    @Override
    public boolean matches(SmithingRecipeInput container, Level level) {
        ItemStack base = container.getItem(1);
        ItemStack suitPiece = container.getItem(2);
        if (!template.test(container.getItem(0)) || !isBaseIngredient(base) || !addition.test(suitPiece)) return false;
        // A helmet is sealed with a suit helmet, boots with suit boots, and so on.
        return SuitLogic.armorSlot(base) == SuitLogic.armorSlot(suitPiece);
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput container, HolderLookup.Provider registries) {
        ItemStack result = container.getItem(1).copyWithCount(1);
        SealData.setSeal(result, seal);
        if (SealData.hasTank(result)) {
            // Oxygen left in the suit chestplate being used up moves into the new tank.
            long carried = SealingLogic.oxygenIn(container.getItem(2));
            if (carried > 0) {
                SealData.setOxygen(result, SealData.getOxygen(result) + carried);
            }
        }
        return result;
    }

    /** The result depends on the armor piece put in, so there is no fixed item to show. */
    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean isIncomplete() {
        return template.isEmpty() || addition.isEmpty();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return AdAstraSealing.SEALING_SERIALIZER.get();
    }

    public static class Serializer implements RecipeSerializer<SealingRecipe> {
        /** "seal" is "space" or "insulated". */
        private static final Codec<SealType> SEAL = Codec.STRING.comapFlatMap(name -> {
            SealType seal = SealType.byId(name);
            return seal.isSealed() ? DataResult.success(seal)
                    : DataResult.error(() -> "Unknown seal '" + name + "', expected 'space' or 'insulated'");
        }, SealType::id);

        private static final MapCodec<SealingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("template").forGetter(r -> r.template),
                Ingredient.CODEC_NONEMPTY.fieldOf("addition").forGetter(r -> r.addition),
                SEAL.fieldOf("seal").forGetter(r -> r.seal)
        ).apply(instance, SealingRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, SealingRecipe> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, r -> r.template,
                Ingredient.CONTENTS_STREAM_CODEC, r -> r.addition,
                ByteBufCodecs.idMapper(i -> SealType.values()[i], SealType::ordinal), r -> r.seal,
                SealingRecipe::new);

        @Override
        public MapCodec<SealingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, SealingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
