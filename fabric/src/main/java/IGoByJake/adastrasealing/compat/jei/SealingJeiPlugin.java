package IGoByJake.adastrasealing.compat.jei;

import IGoByJake.adastrasealing.AdAstraSealing;
import IGoByJake.adastrasealing.SealData;
import IGoByJake.adastrasealing.SealType;
import IGoByJake.adastrasealing.SuitLogic;
import IGoByJake.adastrasealing.recipe.CapacityUpgradeRecipe;
import IGoByJake.adastrasealing.recipe.SealingRecipe;
import earth.terrarium.adastra.common.items.armor.SpaceSuitItem;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.extensions.vanilla.smithing.ISmithingCategoryExtension;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * JEI pages. Sealing and Capacity Upgrades are shown in JEI's own Smithing tab: the armour slot cycles through
 * everything that can be sealed, the suit piece follows the armour's slot, and the result is the real assembled item
 * (with its tooltip). The templates get an info page that also explains the grindstone.
 * <p>
 * Loaded by JEI only when JEI is installed. EMI and REI pick JEI plugins up through their JEI compatibility.
 */
@JeiPlugin
public class SealingJeiPlugin implements IModPlugin {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(AdAstraSealing.MODID, "jei");

    @Override
    public ResourceLocation getPluginUid() {
        return ID;
    }

    @Override
    public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration) {
        registration.getSmithingCategory().addExtension(SealingRecipe.class, new SealingExtension());
        registration.getSmithingCategory().addExtension(CapacityUpgradeRecipe.class, new CapacityExtension());
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addItemStackInfo(
                List.of(new ItemStack(AdAstraSealing.SPACE_SUIT_SEALING_TEMPLATE.get()),
                        new ItemStack(AdAstraSealing.INSULATED_SUIT_SEALING_TEMPLATE.get())),
                Component.translatable("jei.adastra_sealing.sealing_info"),
                Component.translatable("jei.adastra_sealing.unsealing_info"));
        registration.addItemStackInfo(
                new ItemStack(AdAstraSealing.CAPACITY_UPGRADE_TEMPLATE.get()),
                Component.translatable("jei.adastra_sealing.capacity_info"));
    }

    /** Runs the recipe the same way the smithing table does. */
    private static ItemStack assemble(SmithingRecipe recipe, ItemStack template, ItemStack base, ItemStack addition) {
        SmithingRecipeInput container = new SmithingRecipeInput(template, base, addition);
        return recipe.matches(container, null) ? recipe.assemble(container, RegistryAccess.EMPTY) : ItemStack.EMPTY;
    }

    private static ItemStack first(List<ItemStack> stacks) {
        return stacks.isEmpty() ? ItemStack.EMPTY : stacks.get(0);
    }

    private static final class SealingExtension implements ISmithingCategoryExtension<SealingRecipe> {
        private final Map<SealingRecipe, List<ItemStack>> bases = new ConcurrentHashMap<>();

        /** Every registered item the recipe accepts in the armour slot. */
        private List<ItemStack> bases(SealingRecipe recipe) {
            return bases.computeIfAbsent(recipe, r -> {
                List<ItemStack> list = new ArrayList<>();
                for (Item item : BuiltInRegistries.ITEM) {
                    ItemStack stack = new ItemStack(item);
                    if (recipe.isBaseIngredient(stack) && !suitPieceFor(recipe, stack).isEmpty()) list.add(stack);
                }
                return list;
            });
        }

        private static ItemStack suitPieceFor(SealingRecipe recipe, ItemStack base) {
            EquipmentSlot slot = SuitLogic.armorSlot(base);
            return Arrays.stream(recipe.addition().getItems())
                    .filter(piece -> SuitLogic.armorSlot(piece) == slot)
                    .findFirst().orElse(ItemStack.EMPTY);
        }

        @Override
        public <T extends IIngredientAcceptor<T>> void setTemplate(SealingRecipe recipe, T ingredients) {
            ingredients.addIngredients(recipe.template());
        }

        @Override
        public <T extends IIngredientAcceptor<T>> void setBase(SealingRecipe recipe, T ingredients) {
            ingredients.addItemStacks(bases(recipe));
        }

        @Override
        public <T extends IIngredientAcceptor<T>> void setAddition(SealingRecipe recipe, T ingredients) {
            ingredients.addIngredients(recipe.addition());
        }

        @Override
        public <T extends IIngredientAcceptor<T>> void setOutput(SealingRecipe recipe, T ingredients) {
            ItemStack template = first(Arrays.asList(recipe.template().getItems()));
            List<ItemStack> outputs = new ArrayList<>();
            for (ItemStack base : bases(recipe)) {
                ItemStack result = assemble(recipe, template, base, suitPieceFor(recipe, base));
                if (!result.isEmpty()) outputs.add(result);
            }
            ingredients.addItemStacks(outputs);
        }

        /** Keeps the suit piece in step with the armour slot shown, and shows the real result. */
        @Override
        public void onDisplayedIngredientsUpdate(SealingRecipe recipe, IRecipeSlotDrawable templateSlot, IRecipeSlotDrawable baseSlot,
                                                 IRecipeSlotDrawable additionSlot, IRecipeSlotDrawable outputSlot, IFocusGroup focuses) {
            ItemStack template = templateSlot.getDisplayedItemStack().orElse(ItemStack.EMPTY);
            ItemStack base = baseSlot.getDisplayedItemStack().orElse(ItemStack.EMPTY);
            if (base.isEmpty()) return;
            ItemStack piece = suitPieceFor(recipe, base);
            if (piece.isEmpty()) return;
            additionSlot.createDisplayOverrides().addItemStack(piece);
            ItemStack result = assemble(recipe, template, base, piece);
            if (!result.isEmpty()) outputSlot.createDisplayOverrides().addItemStack(result);
        }
    }

    private static final class CapacityExtension implements ISmithingCategoryExtension<CapacityUpgradeRecipe> {
        private final Map<CapacityUpgradeRecipe, List<ItemStack>> bases = new ConcurrentHashMap<>();

        /** Ad Astra's suit chestplates, plus a few sealed examples, that this upgrade can still go on. */
        private List<ItemStack> bases(CapacityUpgradeRecipe recipe) {
            return bases.computeIfAbsent(recipe, r -> {
                List<ItemStack> candidates = new ArrayList<>();
                for (Item item : BuiltInRegistries.ITEM) {
                    if (item instanceof SpaceSuitItem && SuitLogic.isChestItem(item)) candidates.add(new ItemStack(item));
                }
                for (Item item : List.of(Items.IRON_CHESTPLATE, Items.DIAMOND_CHESTPLATE, Items.NETHERITE_CHESTPLATE, Items.ELYTRA)) {
                    ItemStack sealed = new ItemStack(item);
                    SealData.setSeal(sealed, SealType.SPACE);
                    candidates.add(sealed);
                }
                ItemStack template = first(Arrays.asList(recipe.template().getItems()));
                ItemStack tank = first(Arrays.asList(recipe.addition().getItems()));
                List<ItemStack> list = new ArrayList<>();
                for (ItemStack candidate : candidates) {
                    if (!assemble(recipe, template, candidate, tank).isEmpty()) list.add(candidate);
                }
                return list;
            });
        }

        @Override
        public <T extends IIngredientAcceptor<T>> void setTemplate(CapacityUpgradeRecipe recipe, T ingredients) {
            ingredients.addIngredients(recipe.template());
        }

        @Override
        public <T extends IIngredientAcceptor<T>> void setBase(CapacityUpgradeRecipe recipe, T ingredients) {
            ingredients.addItemStacks(bases(recipe));
        }

        @Override
        public <T extends IIngredientAcceptor<T>> void setAddition(CapacityUpgradeRecipe recipe, T ingredients) {
            ingredients.addIngredients(recipe.addition());
        }

        @Override
        public <T extends IIngredientAcceptor<T>> void setOutput(CapacityUpgradeRecipe recipe, T ingredients) {
            ItemStack template = first(Arrays.asList(recipe.template().getItems()));
            ItemStack tank = first(Arrays.asList(recipe.addition().getItems()));
            List<ItemStack> outputs = new ArrayList<>();
            for (ItemStack base : bases(recipe)) {
                ItemStack result = assemble(recipe, template, base, tank);
                if (!result.isEmpty()) outputs.add(result);
            }
            ingredients.addItemStacks(outputs);
        }

        @Override
        public void onDisplayedIngredientsUpdate(CapacityUpgradeRecipe recipe, IRecipeSlotDrawable templateSlot, IRecipeSlotDrawable baseSlot,
                                                 IRecipeSlotDrawable additionSlot, IRecipeSlotDrawable outputSlot, IFocusGroup focuses) {
            ItemStack result = assemble(recipe,
                    templateSlot.getDisplayedItemStack().orElse(ItemStack.EMPTY),
                    baseSlot.getDisplayedItemStack().orElse(ItemStack.EMPTY),
                    additionSlot.getDisplayedItemStack().orElse(ItemStack.EMPTY));
            if (!result.isEmpty()) outputSlot.createDisplayOverrides().addItemStack(result);
        }
    }
}
