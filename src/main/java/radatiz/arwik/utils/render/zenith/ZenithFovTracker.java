package radatiz.arwik.utils.render.zenith;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public final class ZenithFovTracker {
   public static float Ms;

   public static void lllIIlI1l1II11I1lII1(float var0) {
      Ms = var0;
   }

   public static float lIIlIlllIII1() {
      float var0 = Ms;
      if (var0 <= 1.0F || var0 >= 179.0F) {
         var0 = ((Integer)MinecraftClient.getInstance().options.getFov().getValue()).floatValue();
      }

      return (float)Math.tan(Math.toRadians(var0) * 0.5);
   }
}
