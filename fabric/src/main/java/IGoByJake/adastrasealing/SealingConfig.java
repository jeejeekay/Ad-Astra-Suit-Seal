package IGoByJake.adastrasealing;

import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;

/**
 * The mod's settings. Each loader fills these in from its own config file:
 * Forge {@code config/adastra_sealing-common.toml}, Fabric {@code config/adastra_sealing.json}.
 * Until then (and if loading fails) the defaults apply.
 */
public final class SealingConfig {
    public static final int DEFAULT_BASE_CAPACITY = 1000;
    public static final int DEFAULT_MAX_CAPACITY = 10000;
    public static final boolean DEFAULT_INSULATED_FIRE_IMMUNITY = true;

    private static IntSupplier baseCapacity = () -> DEFAULT_BASE_CAPACITY;
    private static IntSupplier maxCapacity = () -> DEFAULT_MAX_CAPACITY;
    private static BooleanSupplier insulatedFireImmunity = () -> DEFAULT_INSULATED_FIRE_IMMUNITY;

    private SealingConfig() {
    }

    public static void bind(IntSupplier base, IntSupplier max, BooleanSupplier fireImmunity) {
        baseCapacity = base;
        maxCapacity = max;
        insulatedFireImmunity = fireImmunity;
    }

    /** Oxygen a sealed chestplate holds before any Capacity Upgrade, in millibuckets. Ad Astra's space suit holds 1000. A netherite chestplate starts at twice this. */
    public static int baseCapacity() {
        try {
            return baseCapacity.getAsInt();
        } catch (RuntimeException notLoadedYet) {
            return DEFAULT_BASE_CAPACITY;
        }
    }

    /** The most oxygen any chestplate can hold after Capacity Upgrades, in millibuckets. */
    public static int maxCapacity() {
        try {
            return maxCapacity.getAsInt();
        } catch (RuntimeException notLoadedYet) {
            return DEFAULT_MAX_CAPACITY;
        }
    }

    /** A full insulated set takes no fire or lava damage, like a full netherite space suit. */
    public static boolean insulatedFireImmunity() {
        try {
            return insulatedFireImmunity.getAsBoolean();
        } catch (RuntimeException notLoadedYet) {
            return DEFAULT_INSULATED_FIRE_IMMUNITY;
        }
    }
}
