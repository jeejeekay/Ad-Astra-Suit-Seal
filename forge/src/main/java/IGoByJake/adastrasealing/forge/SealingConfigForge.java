package IGoByJake.adastrasealing.forge;

import IGoByJake.adastrasealing.SealingConfig;
import net.minecraftforge.common.ForgeConfigSpec;

/** config/adastra_sealing-common.toml */
public final class SealingConfigForge {
    public static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.IntValue BASE_CAPACITY;
    private static final ForgeConfigSpec.IntValue MAX_CAPACITY;
    private static final ForgeConfigSpec.BooleanValue INSULATED_FIRE_IMMUNITY;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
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

    private SealingConfigForge() {
    }

    public static void bind() {
        SealingConfig.bind(BASE_CAPACITY::get, MAX_CAPACITY::get, INSULATED_FIRE_IMMUNITY::get);
    }
}
