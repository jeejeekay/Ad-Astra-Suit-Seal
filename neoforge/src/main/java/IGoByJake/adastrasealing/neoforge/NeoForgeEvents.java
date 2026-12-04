package IGoByJake.adastrasealing.neoforge;

import IGoByJake.adastrasealing.AdAstraSealing;
import IGoByJake.adastrasealing.SealingLogic;
import earth.terrarium.adastra.common.entities.mob.SulfurCreeper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.GrindstoneEvent;
import net.neoforged.neoforge.event.entity.living.LivingAttackEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/** NeoForge's side of the gameplay rules in {@link SealingLogic}. */
@Mod.EventBusSubscriber(modid = AdAstraSealing.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class NeoForgeEvents {
    private NeoForgeEvents() {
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
