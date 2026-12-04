package IGoByJake.adastrasealing.forge;

import IGoByJake.adastrasealing.AdAstraSealing;
import IGoByJake.adastrasealing.SealingLogic;
import IGoByJake.adastrasealing.SuitLogic;
import earth.terrarium.ad_astra.common.entity.mob.SulfurCreeper;
import earth.terrarium.ad_astra.common.item.armor.SpaceSuit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.GrindstoneEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Forge's side of the gameplay rules in {@link SealingLogic}. */
@Mod.EventBusSubscriber(modid = AdAstraSealing.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ForgeEvents {
    private ForgeEvents() {
    }

    /** Every chest item gets the (dormant) oxygen tank; it only switches on once the item is sealed. */
    @SubscribeEvent
    public static void onAttachItemCapabilities(AttachCapabilitiesEvent<ItemStack> event) {
        Item item = event.getObject().getItem();
        if (!SuitLogic.isChestItem(item) || item instanceof SpaceSuit) return;
        event.addCapability(SealedTankForge.ID, (ICapabilityProvider) new SealedTankForge(event.getObject()));
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        SealingLogic.onLivingTick(event.getEntity());
    }

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        if (SealingLogic.blocksDamage(event.getEntity(), event.getSource())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getExplosion().getSourceMob() instanceof SulfurCreeper)) return;
        for (Entity hit : event.getAffectedEntities()) {
            if (hit instanceof Player player) SealingLogic.onSulfurCreeperHit(player);
        }
    }

    @SubscribeEvent
    public static void onGrindstonePlace(GrindstoneEvent.OnplaceItem event) {
        ItemStack result = SealingLogic.grindstoneResult(event.getTopItem(), event.getBottomItem());
        if (result.isEmpty()) return;
        event.setOutput(result);
        event.setXp(0);
    }
}
