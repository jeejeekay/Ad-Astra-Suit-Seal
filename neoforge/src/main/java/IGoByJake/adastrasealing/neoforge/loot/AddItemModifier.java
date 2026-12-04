package IGoByJake.adastrasealing.neoforge.loot;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.minecraft.core.registries.BuiltInRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

/**
 * Adds one item to a loot table's results when its conditions pass. Used to put the templates in Ad Astra's
 * structure chests, the way vanilla's smithing templates are found in structures.
 *
 * <pre>
 * {
 *   "type": "adastra_sealing:add_item",
 *   "conditions": [
 *     { "condition": "neoforge:loot_table_id", "loot_table_id": "ad_astra:chests/dungeon/moon/dungeon_chest" },
 *     { "condition": "minecraft:random_chance", "chance": 0.2 }
 *   ],
 *   "item": "adastra_sealing:space_suit_sealing_template"
 * }
 * </pre>
 * Listed in data/neoforge/loot_modifiers/global_loot_modifiers.json. Datapacks can turn one off by replacing its file
 * with an impossible condition, or change the chance.
 */
public class AddItemModifier extends LootModifier {
    public static final Supplier<Codec<AddItemModifier>> CODEC = Suppliers.memoize(() -> RecordCodecBuilder.create(instance ->
            codecStart(instance)
                    .and(BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(modifier -> modifier.item))
                    .apply(instance, AddItemModifier::new)));

    private final Item item;

    public AddItemModifier(LootItemCondition[] conditions, Item item) {
        super(conditions);
        this.item = item;
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        generatedLoot.add(new ItemStack(item));
        return generatedLoot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC.get();
    }
}
