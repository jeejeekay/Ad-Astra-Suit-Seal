package IGoByJake.adastrasealing;

import earth.terrarium.ad_astra.common.util.OxygenUtils;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The gameplay rules, shared by both loaders. On these versions Ad Astra has no events: it asks
 * {@code ModUtils.armourIsOxygenated / armourIsFreezeResistant / armourIsHeatResistant} (see ModUtilsMixin), so a mixed
 * suit counts there, and the oxygen it breathes is taken from the chest piece here, at Ad Astra's own rate.
 */
public final class SealingLogic {
    /** The most a Sulfur Creeper takes out of a real suit (7/8 of a bucket, right next to it). */
    public static final long SULFUR_CREEPER_DRAIN = 7 * 125;

    private SealingLogic() {
    }

    /**
     * Every tick on the server. Ad Astra checks oxygen every 10 ticks and uses 1 mB every third check, so a mixed
     * suit uses 1 mB every 30 ticks while the wearer has no air (and refills their air underwater, like a real suit).
     */
    public static void onLivingTick(LivingEntity entity) {
        if (entity.level.isClientSide()) return;
        if (entity.level.getGameTime() % 30 != 0) return;
        if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) return;
        if (!SuitLogic.suppliesOxygen(entity)) return;

        boolean underwater = entity.isUnderWater() && !entity.canBreatheUnderwater() && !entity.hasEffect(MobEffects.WATER_BREATHING);
        if (!underwater && OxygenUtils.entityHasOxygen(entity.level, entity)) return;

        drainChest(entity, 1);
        if (underwater) {
            entity.setAirSupply(Math.min(entity.getMaxAirSupply(), entity.getAirSupply() + 4 * 10));
        }
    }

    /** Insulated suits take no fire or lava damage, like Ad Astra's netherite space suit. */
    public static boolean blocksDamage(LivingEntity entity, DamageSource source) {
        if (!source.is(DamageTypeTags.IS_FIRE)) return false;
        if (!SealingConfig.insulatedFireImmunity()) return false;
        if (!SuitLogic.isFireImmune(entity)) return false;
        entity.clearFire();
        return true;
    }

    /**
     * A Sulfur Creeper blast drains a sealed chest piece the way it drains a real suit. (Ad Astra drains real suit
     * chestplates itself, so this only handles sealed ones.)
     */
    public static void onSulfurCreeperHit(Player player) {
        if (player.isSpectator() || (player.isCreative() && player.getAbilities().flying)) return;
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!SealData.hasTank(chest)) return;
        SealData.setOxygen(chest, SealData.getOxygen(chest) - SULFUR_CREEPER_DRAIN);
    }

    /** Takes oxygen out of the worn chest piece: a sealed tank or a real suit's tank. */
    public static void drainChest(LivingEntity entity, long millibuckets) {
        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        if (SealData.hasTank(chest)) {
            SealData.setOxygen(chest, SealData.getOxygen(chest) - millibuckets);
            return;
        }
        if (SuitLogic.isRealSuitPiece(chest)) {
            entity.setItemSlot(EquipmentSlot.CHEST, SuitTank.drain(chest, millibuckets));
        }
    }

    /**
     * Grindstone: a sealed item on its own comes out unsealed, with everything this mod stored removed and its
     * enchantments kept. Empty if this isn't such a case (then vanilla's grindstone rules apply).
     */
    public static ItemStack grindstoneResult(ItemStack top, ItemStack bottom) {
        ItemStack sealed;
        if (!top.isEmpty() && bottom.isEmpty()) sealed = top;
        else if (top.isEmpty() && !bottom.isEmpty()) sealed = bottom;
        else return ItemStack.EMPTY;
        if (!SealData.isSealed(sealed)) return ItemStack.EMPTY;
        return SealData.unsealed(sealed);
    }

    /** Oxygen in a chest piece, sealed or real, in millibuckets. */
    public static long oxygenIn(ItemStack stack) {
        if (SealData.hasTank(stack)) return SealData.getOxygen(stack);
        return SuitTank.amount(stack);
    }
}
