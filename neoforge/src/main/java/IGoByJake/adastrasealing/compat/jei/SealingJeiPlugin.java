package IGoByJake.adastrasealing.compat.jei;

import IGoByJake.adastrasealing.AdAstraSealing;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * JEI pages: info pages on the templates (sealing, unsealing at the grindstone, capacity upgrades).
 * <p>
 * JEI for 1.20.4 (17.x) has no way to add other recipe types to its Smithing tab, so the sealing and upgrade
 * recipes themselves are only explained on these pages here (1.20.1 and 1.21.1 show them in the Smithing tab).
 */
@JeiPlugin
public class SealingJeiPlugin implements IModPlugin {
    private static final ResourceLocation ID = new ResourceLocation(AdAstraSealing.MODID, "jei");

    @Override
    public ResourceLocation getPluginUid() {
        return ID;
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addItemStackInfo(
                List.of(new ItemStack(AdAstraSealing.SPACE_SUIT_SEALING_TEMPLATE.get()),
                        new ItemStack(AdAstraSealing.INSULATED_SUIT_SEALING_TEMPLATE.get())),
                Component.translatable("jei.adastra_sealing.sealing_info"),
                Component.translatable("jei.adastra_sealing.unsealing_info"));
        registration.addItemStackInfo(
                new ItemStack(AdAstraSealing.CAPACITY_UPGRADE_TEMPLATE.get()),
                Component.translatable("jei.adastra_sealing.capacity_info"));
    }
}
