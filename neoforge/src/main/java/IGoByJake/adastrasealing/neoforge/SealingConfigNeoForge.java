package IGoByJake.adastrasealing.neoforge;

import IGoByJake.adastrasealing.SealingConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/** config/adastra_sealing-common.toml */
public final class SealingConfigNeoForge {
    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.IntValue BASE_CAPACITY;
    private static final ModConfigSpec.IntValue MAX_CAPACITY;
    private static final ModConfigSpec.BooleanValue INSULATED_FIRE_IMMUNITY;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("oxygen");
        BASE_CAPACITY = builder
                .comment("Oxygen a sealed chestplate holds before any Capacity Upgrade, in millibuckets.",
                        "Ad Astra's space suit holds 1000. A netherite chestplate starts at twice this.")
                .defineInRange("baseCapacity", SealingConfig.DEFAULT_BASE_CAPACITY, 1, 1_000_000);
        MAX_CAPACITY = builder
                .comment("The most oxygen any chestplate can hold after Capacity Upgrades, in millibuckets.",
                        "Applies to sealed chestplates and to upgraded Ad Astra suits. Each tank's own limit is in its recipe.")
                .defineInRange("maxCapacity", SealingConfig.DEFAULT_MAX_CAPACITY, 1, 1_000_000);
        builder.pop();
        builder.push("protection");
        INSULATED_FIRE_IMMUNITY = builder
                .comment("A full set of Insulated-sealed pieces (netherite space suit pieces count too) takes no fire",
                        "or lava damage, the same as a full netherite space suit in Ad Astra.")
                .define("insulatedFireImmunity", SealingConfig.DEFAULT_INSULATED_FIRE_IMMUNITY);
        builder.pop();
        SPEC = builder.build();
    }

    private SealingConfigNeoForge() {
    }

    static void bind() {
        SealingConfig.bind(BASE_CAPACITY::get, MAX_CAPACITY::get, INSULATED_FIRE_IMMUNITY::get);
    }
}
