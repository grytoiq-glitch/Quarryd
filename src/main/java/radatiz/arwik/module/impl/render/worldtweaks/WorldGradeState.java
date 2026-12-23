package radatiz.arwik.module.impl.render.worldtweaks;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class WorldGradeState {
   public static final float[] blN = new float[]{1.0F, 1.0F, 1.0F, 1.0F};
   public static final float[] blO = new float[]{1.0F, 1.0F, 1.0F, 1.0F};
   public static float blP = 1.0F;
   public static boolean blQ;
   public static final float[] blR = new float[]{1.0F, 1.0F, 1.0F, 1.0F};
   public static float blS = 1.0F;
   public static boolean blT;

   public static void beginFrame() {
      WorldVisuals var0 = WorldVisuals.INSTANCE;
      WorldWeather var1 = WorldWeather.INSTANCE;
      if (var1.getWeatherIntensity() == 0.0F) {
         blO[0] = 1.0F;
         blO[1] = 1.0F;
         blO[2] = 1.0F;
         blO[3] = var0.getExposure();
         blP = var0.getSaturation();
         blQ = true;
      } else {
         var1.fillGrade(blO);
         blO[3] = blO[3] * var0.getExposure();
         blP = var0.getSaturation() * var1.getSaturation();
         blQ = true;
      }
   }

   public static void endFrame() {
      blQ = false;
   }

   public static void lIIl11l111lIIl1ll(float var0, float var1, float var2, float var3, float var4) {
      blS = var0;
      blR[0] = var1;
      blR[1] = var2;
      blR[2] = var3;
      blR[3] = var4;
      blT = true;
   }

   public static void IIlIlIl1lI1() {
      blT = false;
   }

   public static float getSaturation() {
      return llIl1l11lllIIlIll1l11IlIIIl();
   }

   public static float llIl1l11lllIIlIll1l11IlIIIl() {
      if (blT) {
         return blS;
      } else {
         return blQ ? blP : 1.0F;
      }
   }

   public static float[] IlI1IlI111ll11lIl1llII() {
      if (blT) {
         return blR;
      } else {
         return blQ ? blO : blN;
      }
   }
}
