package radatiz.arwik.utils.render.font;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import radatiz.arwik.Client;

@Environment(EnvType.CLIENT)
public class FontInitializer {
   public static final Logger LOGGER = LoggerFactory.getLogger("client/FontInitializer");
   public static boolean registered = false;
   public static boolean initialized = false;

   public static void register() {
      if (!registered) {
         registered = true;
         ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> {
            if (!initialized && client.getResourceManager() != null && client.getWindow() != null) {
               try {
                  FontRenderer fontRenderer = Client.get().render2D().getFontRenderer();
                  if (fontRenderer != null && !fontRenderer.isInitialized()) {
                     fontRenderer.initialize();
                     initialized = true;
                     LOGGER.info("Fonts initialized successfully");
                  }
               } catch (Exception var2) {
                  LOGGER.error("Failed to initialize fonts", var2);
               }
            }
         });
      }
   }

   public static boolean isInitialized() {
      return initialized;
   }
}
