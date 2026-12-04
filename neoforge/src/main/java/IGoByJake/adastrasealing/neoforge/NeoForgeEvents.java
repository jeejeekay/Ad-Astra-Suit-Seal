package IGoByJake.adastrasealing.neoforge;

import IGoByJake.adastrasealing.AdAstraSealing;
import IGoByJake.adastrasealing.SealingLogic;
import earth.terrarium.adastra.common.entities.mob.SulfurCreeper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.GrindstoneEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** NeoForge's side of the gameplay rules in {@link SealingLogic}. */
@EventBusSubscriber(modid = AdAstraSealing.MODID)
public final class NeoForgeEvents {
    private NeoForgeEvents() {
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof LivingEntity living) SealingLogic.onLivingTick(living);
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (SealingLogic.blocksDamage(event.getEntity(), event.getSource())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getExplosion().getDirectSourceEntity() instanceof SulfurCreeper)) return;
        for (Entity hit : event.getAffectedEntities()) {
            if (hit instanceof Player player) SealingLogic.onSulfurCreeperHit(player);
        }
    }

    @SubscribeEvent
    public static void onGrindstonePlace(GrindstoneEvent.OnPlaceItem event) {
        ItemStack result = SealingLogic.grindstoneResult(event.getTopItem(), event.getBottomItem());
        if (result.isEmpty()) return;
        event.setOutput(result);
        event.setXp(0);
    }
}
