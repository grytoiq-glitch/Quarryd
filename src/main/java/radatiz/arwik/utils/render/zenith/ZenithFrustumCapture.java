package radatiz.arwik.utils.render.zenith;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Frustum;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public final class ZenithFrustumCapture {
   @Nullable
   public static volatile Frustum aTX;

   public static void II1Il11l111II11IIl(@Nullable Frustum var0) {
      aTX = var0;
   }

   @Nullable
   public static Frustum IIII1l1I11l1Il1IlII() {
      return aTX;
   }
}
