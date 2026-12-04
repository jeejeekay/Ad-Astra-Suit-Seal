package IGoByJake.adastrasealing;

import earth.terrarium.adastra.api.systems.OxygenApi;
import earth.terrarium.adastra.common.items.armor.SpaceSuitItem;
import earth.terrarium.botarium.common.fluid.FluidConstants;
import earth.terrarium.botarium.common.fluid.base.FluidContainer;
import earth.terrarium.botarium.common.item.ItemStackHolder;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Gameplay rules shared by both loaders. Forge calls these from its events, Fabric from its events and mixins.
 */
public final class SealingLogic {
    /** Ad Astra's Sulfur Creeper drain: its formula always works out to 7 x 125 mB (it measures the player's distance to themselves). */
    public static final long SULFUR_CREEPER_DRAIN = 7 * 125;

    private SealingLogic() {
    }

    /**
     * Every tick for every living entity. A worn sealed chestplate behaves like Ad Astra's space suit chestplate
     * (SpaceSuitItem.inventoryTick): no powder-snow freezing, 1 mB of oxygen every 12 ticks where there is no oxygen
     * (10 minutes per 1,000 mB), and breathing underwater for 1 mB more.
     */
    public static void onLivingTick(LivingEntity entity) {
        if (entity.level().isClientSide()) return;
        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        if (!SealData.hasTank(chest)) return;
        if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) return;

        entity.setTicksFrozen(0);
        if (entity.tickCount % 12 != 0) return;
        long oxygen = SealData.getOxygen(chest);
        if (oxygen <= 0) return;

        long used = 0;
        if (!OxygenApi.API.hasOxygen(entity)) {
            used++;
        }
        if (entity.isEyeInFluid(FluidTags.WATER)) {
            used++;
            entity.setAirSupply(Math.min(entity.getMaxAirSupply(), entity.getAirSupply() + 4 * 10));
        }
        if (used > 0) {
            SealData.setOxygen(chest, oxygen - used);
        }
    }

    /**
     * True when this damage should not happen: fire and lava against a full insulated set, as Ad Astra does for a full
     * netherite space suit. Also puts the fire out.
     */
    public static boolean blocksDamage(LivingEntity entity, DamageSource source) {
        if (!source.is(DamageTypeTags.IS_FIRE) && !source.is(DamageTypes.HOT_FLOOR)) return false;
        if (!SealingConfig.insulatedFireImmunity()) return false;
        if (!SuitLogic.isFireImmune(entity)) return false;
        entity.setRemainingFireTicks(0);
        return true;
    }

    /**
     * A player was hit by a Sulfur Creeper explosion. Ad Astra drains the tank of a player in an all-real suit; this does
     * the same when the suit includes sealed pieces (so nothing is drained twice).
     */
    public static void onSulfurCreeperHit(Player player) {
        if (player.isSpectator() || (player.isCreative() && player.getAbilities().flying)) return;
        if (!SuitLogic.hasMixedSuit(player)) return;
        drainChest(player, SULFUR_CREEPER_DRAIN);
    }

    /** Takes oxygen out of the worn chest piece's tank: a sealed tank or a real suit's tank. */
    public static void drainChest(Player player, long millibuckets) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (SealData.hasTank(chest)) {
            SealData.setOxygen(chest, SealData.getOxygen(chest) - millibuckets);
            return;
        }
        if (chest.getItem() instanceof SpaceSuitItem && FluidContainer.holdsFluid(chest)) {
            // The same steps Ad Astra uses on its own suits.
            ItemStackHolder holder = new ItemStackHolder(chest);
            FluidContainer container = FluidContainer.of(holder);
            if (container == null) return;
            container.extractFluid(container.getFirstFluid().copyWithAmount(FluidConstants.fromMillibuckets(millibuckets)), false);
            player.setItemSlot(EquipmentSlot.CHEST, holder.getStack());
        }
    }

    /**
     * What the grindstone shows for these two inputs: a sealed piece on its own comes out unsealed (same item,
     * enchantments kept; seal, oxygen and capacity upgrades gone). Empty if this mod has nothing to do with it.
     * The grindstone must give no experience for it.
     */
    public static ItemStack grindstoneResult(ItemStack top, ItemStack bottom) {
        ItemStack sealed;
        if (!top.isEmpty() && bottom.isEmpty()) sealed = top;
        else if (top.isEmpty() && !bottom.isEmpty()) sealed = bottom;
        else return ItemStack.EMPTY;
        if (!SealData.isSealed(sealed)) return ItemStack.EMPTY;
        return SealData.unsealed(sealed);
    }

    /** Oxygen the stack holds right now, in millibuckets: a sealed tank or a real suit's tank. */
    public static long oxygenIn(ItemStack stack) {
        if (SealData.hasTank(stack)) return SealData.getOxygen(stack);
        if (stack.getItem() instanceof SpaceSuitItem suit) {
            return FluidConstants.toMillibuckets(suit.getFluidContainer(stack).getFirstFluid().getFluidAmount());
        }
        return 0;
    }
}
