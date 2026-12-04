package IGoByJake.adastrasealing.fabric;

import IGoByJake.adastrasealing.AdAstraSealing;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Puts the templates in Ad Astra's chests on Fabric. Reads the same files Forge uses as global loot modifiers,
 * {@code data/adastra_sealing/loot_modifiers/*.json} (type {@code adastra_sealing:add_item}, conditions
 * {@code forge:loot_table_id} + {@code minecraft:random_chance}, {@code item}), so datapacks change both loaders the same way.
 */
public final class TemplateLootFabric {
    private static final Logger LOGGER = LoggerFactory.getLogger(AdAstraSealing.MODID);
    private static final Map<ResourceManager, List<Entry>> CACHE = new WeakHashMap<>();

    private record Entry(ResourceLocation table, float chance, Item item) {
    }

    private TemplateLootFabric() {
    }

    public static void modify(ResourceManager resources, ResourceLocation table, LootTable.Builder builder) {
        for (Entry entry : entries(resources)) {
            if (!entry.table().equals(table)) continue;
            builder.withPool(LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .when(LootItemRandomChanceCondition.randomChance(entry.chance()))
                    .add(LootItem.lootTableItem(entry.item())));
        }
    }

    private static synchronized List<Entry> entries(ResourceManager resources) {
        return CACHE.computeIfAbsent(resources, TemplateLootFabric::read);
    }

    private static List<Entry> read(ResourceManager resources) {
        List<Entry> list = new ArrayList<>();
        Map<ResourceLocation, Resource> files = resources.listResources("loot_modifiers",
                id -> id.getNamespace().equals(AdAstraSealing.MODID) && id.getPath().endsWith(".json"));
        files.forEach((id, resource) -> {
            try (Reader reader = resource.openAsReader()) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                if (!(AdAstraSealing.MODID + ":add_item").equals(json.get("type").getAsString())) return;
                ResourceLocation table = null;
                float chance = 1;
                for (JsonElement element : json.getAsJsonArray("conditions")) {
                    JsonObject condition = element.getAsJsonObject();
                    String type = condition.get("condition").getAsString();
                    if (type.equals("forge:loot_table_id")) table = new ResourceLocation(condition.get("loot_table_id").getAsString());
                    else if (type.equals("minecraft:random_chance")) chance = condition.get("chance").getAsFloat();
                }
                Item item = BuiltInRegistries.ITEM.get(new ResourceLocation(json.get("item").getAsString()));
                if (table != null && item != Items.AIR) list.add(new Entry(table, chance, item));
            } catch (Exception e) {
                LOGGER.error("Could not read loot modifier {}", id, e);
            }
        });
        return list;
    }
}
