package IGoByJake.adastrasealing.fabric;

import IGoByJake.adastrasealing.AdAstraSealing;
import IGoByJake.adastrasealing.SealingConfig;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** config/adastra_sealing.json, written with the defaults on first start. Read once at startup. */
public final class SealingConfigFabric {
    private static final Logger LOGGER = LoggerFactory.getLogger(AdAstraSealing.MODID);
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private SealingConfigFabric() {
    }

    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve(AdAstraSealing.MODID + ".json");
        JsonObject json = new JsonObject();
        try {
            if (Files.exists(file)) {
                json = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
            }
        } catch (Exception e) {
            LOGGER.error("Could not read {}, using the defaults", file, e);
        }
        int base = clamp(intOr(json, "baseCapacity", SealingConfig.DEFAULT_BASE_CAPACITY));
        int max = clamp(intOr(json, "maxCapacity", SealingConfig.DEFAULT_MAX_CAPACITY));
        boolean fire = json.has("insulatedFireImmunity") ? json.get("insulatedFireImmunity").getAsBoolean()
                : SealingConfig.DEFAULT_INSULATED_FIRE_IMMUNITY;
        SealingConfig.bind(() -> base, () -> max, () -> fire);

        JsonObject out = new JsonObject();
        out.addProperty("_baseCapacity", "Oxygen a sealed chestplate holds before any Capacity Upgrade, in millibuckets. Ad Astra's space suit holds 1000. A netherite chestplate starts at twice this.");
        out.addProperty("baseCapacity", base);
        out.addProperty("_maxCapacity", "The most oxygen any chestplate can hold after Capacity Upgrades, in millibuckets. Each tank's own limit is in its recipe.");
        out.addProperty("maxCapacity", max);
        out.addProperty("_insulatedFireImmunity", "A full set of Insulated-sealed pieces (netherite space suit pieces count too) takes no fire or lava damage.");
        out.addProperty("insulatedFireImmunity", fire);
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(out), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.warn("Could not write {}", file, e);
        }
    }

    private static int intOr(JsonObject json, String key, int fallback) {
        try {
            return json.has(key) ? json.get(key).getAsInt() : fallback;
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    private static int clamp(int value) {
        return Math.max(1, Math.min(1_000_000, value));
    }
}
