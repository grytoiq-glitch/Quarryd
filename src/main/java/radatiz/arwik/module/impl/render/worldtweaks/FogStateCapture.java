package radatiz.arwik.module.impl.render.worldtweaks;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.fog.FogData;
import org.joml.Vector4f;

@Environment(EnvType.CLIENT)
public final class FogStateCapture {
   public static final Vector4f aIJ = new Vector4f();
   public static float aIK = Float.MAX_VALUE;
   public static float aIL = Float.MAX_VALUE;
   public static float aIM = Float.MAX_VALUE;
   public static float aIN = Float.MAX_VALUE;

   public static void II1Il11l111II11IIl(Vector4f var0, FogData var1) {
      aIJ.set(var0);
      aIK = var1.environmentalStart;
      aIL = var1.environmentalEnd;
      aIM = var1.renderDistanceStart;
      aIN = var1.renderDistanceEnd;
   }

   public static Vector4f l1l11l1l1l1IllIl1111IlI1111() {
      return aIJ;
   }

   public static float ll1II1llllI1IlIl() {
      return aIK;
   }

   public static float lIIlIIllIlII1I() {
      return aIL;
   }

   public static float IlIllIllIl1() {
      return aIM;
   }

   public static float I1llIII111l1l() {
      return aIN;
   }
}
