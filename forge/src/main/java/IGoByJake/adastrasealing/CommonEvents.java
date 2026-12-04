package IGoByJake.adastrasealing;

import earth.terrarium.adastra.api.systems.OxygenApi;
import earth.terrarium.adastra.common.entities.mob.SulfurCreeper;
import earth.terrarium.adastra.common.items.armor.SpaceSuitItem;
import earth.terrarium.botarium.common.fluid.FluidConstants;
import earth.terrarium.botarium.common.fluid.base.FluidContainer;
import earth.terrarium.botarium.common.item.ItemStackHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.GrindstoneEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AdAstraSealing.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CommonEvents {
    private CommonEvents() {
    }

    /** Every chest item gets the (dormant) oxygen tank; it only switches on once the item is sealed. */
    @SubscribeEvent
    public static void onAttachItemCapabilities(AttachCapabilitiesEvent<ItemStack> event) {
        Item item = event.getObject().getItem();
        if (!SuitLogic.isChestItem(item) || item instanceof SpaceSuitItem) return;
        event.addCapability(SealedTank.ID, new SealedTank(event.getObject()));
    }

    /**
     * A worn sealed chestplate behaves like Ad Astra's space suit chestplate (SpaceSuitItem.inventoryTick):
     * it stops powder-snow style freezing, uses 1 mB of oxygen every 12 ticks where there is no oxygen
     * (10 minutes per 1,000 mB), and lets the wearer breathe underwater for 1 mB more.
     */
    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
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

    /** Fire and lava immunity for a full insulated set, as Ad Astra gives a full netherite space suit. */
    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        DamageSource source = event.getSource();
        if (!source.is(DamageTypeTags.IS_FIRE) && !source.is(DamageTypes.HOT_FLOOR)) return;
        if (!SealingConfig.insulatedFireImmunity()) return;
        LivingEntity entity = event.getEntity();
        if (!SuitLogic.isFireImmune(entity)) return;
        entity.setRemainingFireTicks(0);
        event.setCanceled(true);
    }

    /**
     * Ad Astra's Sulfur Creeper punctures space suits: its explosion takes oxygen out of the chest tank of every player
     * it hits who wears a full suit (SulfurCreeper.explodeCreeper). Ad Astra only checks all-real suits, so this does the
     * same for suits that include sealed pieces. The amount copies Ad Astra's formula, which works out to 875 mB
     * (it measures the player's distance to themselves, so it is always 7 x 125 mB).
     */
    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getExplosion().getExploder() instanceof SulfurCreeper)) return;
        for (Entity hit : event.getAffectedEntities()) {
            if (!(hit instanceof Player player)) continue;
            if (player.isSpectator() || (player.isCreative() && player.getAbilities().flying)) continue;
            if (!SuitLogic.hasMixedSuit(player)) continue;
            drainChest(player, SULFUR_CREEPER_DRAIN);
        }
    }

    private static final long SULFUR_CREEPER_DRAIN = 7 * 125;

    /** Takes oxygen out of the worn chest piece's tank: a sealed tank or a real suit's tank. */
    private static void drainChest(Player player, long millibuckets) {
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
     * A sealed piece on its own in a grindstone comes out unsealed: same item, enchantments kept, the seal, its oxygen
     * and any capacity upgrades gone, no experience. Grind it again to take the enchantments off the vanilla way.
     */
    @SubscribeEvent
    public static void onGrindstonePlace(GrindstoneEvent.OnPlaceItem event) {
        ItemStack top = event.getTopItem();
        ItemStack bottom = event.getBottomItem();
        ItemStack sealed;
        if (!top.isEmpty() && bottom.isEmpty()) sealed = top;
        else if (top.isEmpty() && !bottom.isEmpty()) sealed = bottom;
        else return;
        if (!SealData.isSealed(sealed)) return;
        event.setOutput(SealData.unsealed(sealed));
        event.setXp(0);
    }
}
