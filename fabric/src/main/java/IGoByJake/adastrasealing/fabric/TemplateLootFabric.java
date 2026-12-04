package IGoByJake.adastrasealing.fabric;

import IGoByJake.adastrasealing.AdAstraSealing;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Puts the templates in Ad Astra's chests on Fabric. Reads the same files NeoForge uses as global loot modifiers,
 * {@code data/adastra_sealing/loot_modifiers/*.json} (type {@code adastra_sealing:add_item}, conditions
 * {@code neoforge:loot_table_id} + {@code minecraft:random_chance}, {@code item}).
 * <p>
 * Fabric's loot event has no resource manager on 1.21, so the files are read from this mod's own jar: on Fabric a
 * datapack can't change them.
 */
public final class TemplateLootFabric {
    private static final Logger LOGGER = LoggerFactory.getLogger(AdAstraSealing.MODID);
    private static List<Entry> entries;

    private record Entry(ResourceLocation table, float chance, Item item) {
    }

    private TemplateLootFabric() {
    }

    public static void modify(ResourceLocation table, LootTable.Builder builder) {
        for (Entry entry : entries()) {
            if (!entry.table().equals(table)) continue;
            builder.withPool(LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .when(LootItemRandomChanceCondition.randomChance(entry.chance()))
                    .add(LootItem.lootTableItem(entry.item())));
        }
    }

    private static synchronized List<Entry> entries() {
        if (entries == null) entries = read();
        return entries;
    }

    private static List<Entry> read() {
        List<Entry> list = new ArrayList<>();
        ModContainer mod = FabricLoader.getInstance().getModContainer(AdAstraSealing.MODID).orElse(null);
        if (mod == null) return list;
        mod.findPath("data/" + AdAstraSealing.MODID + "/loot_modifiers").ifPresent(dir -> {
            try (Stream<Path> files = Files.list(dir)) {
                files.filter(file -> file.toString().endsWith(".json")).forEach(file -> {
                    try (Reader reader = Files.newBufferedReader(file)) {
                        JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                        if (!(AdAstraSealing.MODID + ":add_item").equals(json.get("type").getAsString())) return;
                        ResourceLocation table = null;
                        float chance = 1;
                        for (JsonElement element : json.getAsJsonArray("conditions")) {
                            JsonObject condition = element.getAsJsonObject();
                            String type = condition.get("condition").getAsString();
                            if (type.endsWith(":loot_table_id")) table = ResourceLocation.parse(condition.get("loot_table_id").getAsString());
                            else if (type.equals("minecraft:random_chance")) chance = condition.get("chance").getAsFloat();
                        }
                        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(json.get("item").getAsString()));
                        if (table != null && item != Items.AIR) list.add(new Entry(table, chance, item));
                    } catch (Exception e) {
                        LOGGER.error("Could not read loot modifier {}", file, e);
                    }
                });
            } catch (Exception e) {
                LOGGER.error("Could not list loot modifiers", e);
            }
        });
        return list;
    }
}
