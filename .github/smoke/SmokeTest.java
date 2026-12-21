package smoketest;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Paths;
import net.fabricmc.api.ModInitializer;

/**
 * CI only, never shipped. Once the build script says the server is up (by creating the file "smoke-go"), asks
 * Mixin to force-load every class that still has a mixin waiting for it, so a mixin that fails to apply shows up
 * in the log, then checks the grindstone result slot (intermediary net.minecraft.class_3803$4) got our field.
 */
public class SmokeTest implements ModInitializer {
    @Override
    public void onInitialize() {
        Thread thread = new Thread(() -> {
            try {
                while (!Files.exists(Paths.get("smoke-go"))) Thread.sleep(500);
                Class<?> env = Class.forName("org.spongepowered.asm.mixin.MixinEnvironment");
                Object current = env.getMethod("getCurrentEnvironment").invoke(null);
                env.getMethod("audit").invoke(current);
                boolean found = false;
                try {
                    Class<?> slot = Class.forName("net.minecraft.class_3803$4", false, SmokeTest.class.getClassLoader());
                    for (Field field : slot.getDeclaredFields()) {
                        if (field.getName().contains("adastra_sealing")) found = true;
                    }
                    System.out.println(found ? "SMOKE-GRINDSTONE-OK" : "SMOKE-FAIL grindstone result slot has no adastra_sealing field");
                } catch (ClassNotFoundException e) {
                    System.out.println("SMOKE-FAIL no class net.minecraft.class_3803$4");
                }
                System.out.println("SMOKE-AUDIT-DONE");
            } catch (Throwable e) {
                e.printStackTrace();
                System.out.println("SMOKE-AUDIT-ERROR " + e);
            }
        }, "smoke-test");
        thread.setDaemon(true);
        thread.start();
    }
}
