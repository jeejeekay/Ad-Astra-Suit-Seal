package IGoByJake.adastrasealing;

import IGoByJake.adastrasealing.recipe.CapacityUpgradeRecipe;
import IGoByJake.adastrasealing.recipe.SealingRecipe;
import com.teamresourceful.resourcefullib.common.registry.RegistryEntry;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistries;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.crafting.RecipeSerializer;

import java.util.List;

/**
 * Shared setup for both loaders. Registration goes through Resourceful Lib (already required by Ad Astra), which works
 * on Forge and Fabric alike. Each loader's entry point calls {@link #init()} and {@link #setup()}.
 */
public final class AdAstraSealing {
    public static final String MODID = "adastra_sealing";

    public static final ResourcefulRegistry<Item> ITEMS = ResourcefulRegistries.create(BuiltInRegistries.ITEM, MODID);
    public static final ResourcefulRegistry<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            ResourcefulRegistries.create(BuiltInRegistries.RECIPE_SERIALIZER, MODID);

    // Vanilla's own empty-slot outlines, shown in the smithing table like they are for armor trims.
    private static final List<ResourceLocation> ARMOR_ICONS = List.of(
            ResourceLocation.withDefaultNamespace("item/empty_armor_slot_helmet"),
            ResourceLocation.withDefaultNamespace("item/empty_armor_slot_chestplate"),
            ResourceLocation.withDefaultNamespace("item/empty_armor_slot_leggings"),
            ResourceLocation.withDefaultNamespace("item/empty_armor_slot_boots"));
    private static final List<ResourceLocation> CHEST_ICON = List.of(
            ResourceLocation.withDefaultNamespace("item/empty_armor_slot_chestplate"));
    private static final List<ResourceLocation> TANK_ICON = List.of(
            ResourceLocation.fromNamespaceAndPath(MODID, "item/empty_slot_tank"));

    public static final RegistryEntry<Item> SPACE_SUIT_SEALING_TEMPLATE =
            ITEMS.register("space_suit_sealing_template", () -> template("space_suit_sealing", ARMOR_ICONS, ARMOR_ICONS));
    public static final RegistryEntry<Item> INSULATED_SUIT_SEALING_TEMPLATE =
            ITEMS.register("insulated_suit_sealing_template", () -> template("insulated_suit_sealing", ARMOR_ICONS, ARMOR_ICONS));
    public static final RegistryEntry<Item> CAPACITY_UPGRADE_TEMPLATE =
            ITEMS.register("capacity_upgrade_template", () -> template("capacity_upgrade", CHEST_ICON, TANK_ICON));

    public static final RegistryEntry<RecipeSerializer<SealingRecipe>> SEALING_SERIALIZER =
            RECIPE_SERIALIZERS.register("sealing", SealingRecipe.Serializer::new);
    public static final RegistryEntry<RecipeSerializer<CapacityUpgradeRecipe>> CAPACITY_UPGRADE_SERIALIZER =
            RECIPE_SERIALIZERS.register("capacity_upgrade", CapacityUpgradeRecipe.Serializer::new);

    /** Ad Astra's creative tab; the templates are also added to vanilla's Ingredients tab. */
    public static final ResourceKey<CreativeModeTab> AD_ASTRA_TAB =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.fromNamespaceAndPath("ad_astra", "main"));

    private AdAstraSealing() {
    }

    /** Called from each loader's mod constructor / initializer. */
    public static void init() {
        ITEMS.init();
        RECIPE_SERIALIZERS.init();
    }

    /** Called once mods are loaded (Forge common setup / Fabric initializer). */
    public static void setup() {
        AdAstraHooks.register();
    }

    public static List<Item> templates() {
        return List.of(SPACE_SUIT_SEALING_TEMPLATE.get(), INSULATED_SUIT_SEALING_TEMPLATE.get(), CAPACITY_UPGRADE_TEMPLATE.get());
    }

    /**
     * A smithing template in the vanilla style: the item is called "Smithing Template" with the upgrade's name
     * under it, plus the "Applies to" and "Ingredients" lines. The text is in the lang file under
     * {@code upgrade.adastra_sealing.<name>} and {@code item.adastra_sealing.smithing_template.<name>.*}.
     */
    private static SmithingTemplateItem template(String name, List<ResourceLocation> baseIcons, List<ResourceLocation> additionIcons) {
        String key = "item." + MODID + ".smithing_template." + name;
        return new SmithingTemplateItem(
                Component.translatable(key + ".applies_to").withStyle(ChatFormatting.BLUE),
                Component.translatable(key + ".ingredients").withStyle(ChatFormatting.BLUE),
                Component.translatable("upgrade." + MODID + "." + name).withStyle(ChatFormatting.GRAY),
                Component.translatable(key + ".base_slot_description"),
                Component.translatable(key + ".additions_slot_description"),
                baseIcons,
                additionIcons);
    }
}
