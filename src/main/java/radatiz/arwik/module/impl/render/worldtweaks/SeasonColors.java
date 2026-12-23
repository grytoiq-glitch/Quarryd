package radatiz.arwik.module.impl.render.worldtweaks;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class SeasonColors {
   public static final int[] aZM = new int[]{11547676, 13653546, 14711330, 15114540, 14336060, 10250798, 10790970};
   public static final int aZN = 15254586;
   public static final int aZO = 12034650;
   public static final int aZP = 10185268;
   public static final int aZQ = 8834110;
   public static final int aZR = 8245064;
   public static final int aZS = 10409556;
   public static final int aZT = 4099870;
   public static final int aZU = 6268468;
   public static final int aZV = 14215388;
   public static final int aZW = 13821144;
   public static final int aZX = 7310458;
   public static final float INV_24_BIT = 5.9604645E-8F;
   public static final double INV_13 = 0.07692307692307693;
   public static final double INV_4_5 = 0.2222222222222222;

   public static int II1Il11l111II11IIl(Season var0, int var1, double var2, double var4, float var6) {
      return switch (var0) {
         case SPRING -> I1l11IIlIIIll1l1lI1II(var1, 8834110, 0.45F);
         case SUMMER -> I1l11IIlIIIll1l1lI1II(var1, 4099870, 0.3F);
         case AUTUMN -> I1l11IIlIIIll1l1lI1II(var1, IV1dmv(var2, var4), 0.9F * bE4pMfXDF2c(var6));
         case WINTER -> I1l11IIlIIIll1l1lI1II(var1, 13821144, 0.85F);
      };
   }

   public static int l1I1IlllIlI(Season var0, int var1, double var2, double var4, float var6) {
      return switch (var0) {
         case SPRING -> I1l11IIlIIIll1l1lI1II(var1, 8245064, 0.38F);
         case SUMMER -> I1l11IIlIIIll1l1lI1II(var1, 6268468, 0.22F);
         case AUTUMN -> I1l11IIlIIIll1l1lI1II(
            var1, 12034650, (0.35F + 0.3F * IIlIlll11I1III1IIlIl111111ll(var2 * 0.11 + 17.0, var4 * 0.11 - 5.0)) * bE4pMfXDF2c(var6)
         );
         case WINTER -> I1l11IIlIIIll1l1lI1II(var1, 14215388, 0.85F);
      };
   }

   public static int II1Il11l111II11IIl(Season var0, int var1) {
      return var0 == Season.AUTUMN
         ? I1l11IIlIIIll1l1lI1II(var1, 10185268, 0.55F)
         : (var0 == Season.WINTER ? I1l11IIlIIIll1l1lI1II(var1, 13821144, 0.6F) : var1);
   }

   public static int II1Il11l111II11IIl(Season var0, int var1, double var2, double var4) {
      return switch (var0) {
         case SPRING -> I1l11IIlIIIll1l1lI1II(var1, 10409556, 0.55F);
         case SUMMER -> var1;
         case AUTUMN -> I1l11IIlIIIll1l1lI1II(15254586, 14264372, IIlIlll11I1III1IIlIl111111ll(var2 * 0.09, var4 * 0.09) * 0.6F);
         case WINTER -> I1l11IIlIIIll1l1lI1II(var1, 13821144, 0.85F);
      };
   }

   public static int l1I1IlllIlI(Season var0, int var1) {
      return var0 == Season.WINTER ? I1l11IIlIIIll1l1lI1II(var1, 7310458, 0.6F) : (var0 == Season.SPRING ? I1l11IIlIIIll1l1lI1II(var1, 6200396, 0.25F) : var1);
   }

   public static int II1Il11l111II11IIl(Season var0, double var1, double var3, long var5) {
      float var7 = lIIl11l111lIIl1ll(var5, 1);
      if (var0 == Season.AUTUMN) {
         int var8 = IV1dmv(var1, var3);
         int var9 = aZM[(int)(lIIl11l111lIIl1ll(var5, 2) * aZM.length) % aZM.length];
         int var10 = I1l11IIlIIIll1l1lI1II(var8, var9, 0.35F + 0.3F * var7);
         return I1l11IIlIIIll1l1lI1II(var10, 7227940, 0.12F + 0.2F * lIIl11l111lIIl1ll(var5, 3));
      } else if (var0 == Season.SPRING) {
         return I1l11IIlIIIll1l1lI1II(16774390, 16103628, var7);
      } else {
         return var0 == Season.SUMMER ? I1l11IIlIIIll1l1lI1II(4099870, 9285699, var7 * 0.6F) : I1l11IIlIIIll1l1lI1II(9202244, 6178352, var7);
      }
   }

   public static int IV1dmv(double var0, double var2) {
      float var4 = IIlIlll11I1III1IIlIl111111ll(var0 * 0.07692307692307693, var2 * 0.07692307692307693) * 0.75F
         + IIlIlll11I1III1IIlIl111111ll(var0 * 0.2222222222222222 + 31.0, var2 * 0.2222222222222222 - 11.0) * 0.25F;
      float var5 = Math.clamp(var4, 0.0F, 0.9999F) * (aZM.length - 1);
      int var6 = (int)var5;
      return I1l11IIlIIIll1l1lI1II(aZM[var6], aZM[var6 + 1], var5 - var6);
   }

   public static float bE4pMfXDF2c(float var0) {
      return 1.0F - 0.7F * Math.clamp((var0 - 0.85F) * 4.0F, 0.0F, 1.0F);
   }

   public static int I1l11IIlIIIll1l1lI1II(int var0, int var1, float var2) {
      float var3 = Math.clamp(var2, 0.0F, 1.0F);
      int r0 = var0 >> 16 & 0xFF;
      int g0 = var0 >> 8 & 0xFF;
      int b0 = var0 & 0xFF;
      int var4 = (int)(r0 + ((var1 >> 16 & 0xFF) - r0) * var3 + 0.5F);
      int var5 = (int)(g0 + ((var1 >> 8 & 0xFF) - g0) * var3 + 0.5F);
      int var6 = (int)(b0 + ((var1 & 0xFF) - b0) * var3 + 0.5F);
      return var0 & 0xFF000000 | var4 << 16 | var5 << 8 | var6;
   }

   public static float IIlIlll11I1III1IIlIl111111ll(double var0, double var2) {
      int var4 = (int)Math.floor(var0);
      int var5 = (int)Math.floor(var2);
      float var6 = (float)(var0 - var4);
      float var7 = (float)(var2 - var5);
      var6 = var6 * var6 * (3.0F - 2.0F * var6);
      var7 = var7 * var7 * (3.0F - 2.0F * var7);
      float var8 = SrHtxtjwp(var4, var5);
      float var9 = SrHtxtjwp(var4 + 1, var5);
      float var10 = SrHtxtjwp(var4, var5 + 1);
      float var11 = SrHtxtjwp(var4 + 1, var5 + 1);
      return (var8 + (var9 - var8) * var6) * (1.0F - var7) + (var10 + (var11 - var10) * var6) * var7;
   }

   public static float SrHtxtjwp(int var0, int var1) {
      long var2 = var0 * -7046029254386353131L ^ var1 * -4417276706812531889L ^ 1587872029L;
      var2 ^= var2 >>> 31;
      var2 *= -4658895280553007687L;
      var2 ^= var2 >>> 27;
      return (float)(var2 >>> 40) * 5.9604645E-8F;
   }

   public static float lIIl11l111lIIl1ll(long var0, int var2) {
      long var3 = var0 * -7046029254386353131L + var2 * -3335678366873096957L;
      var3 ^= var3 >>> 33;
      var3 *= -49064778989728563L;
      var3 ^= var3 >>> 33;
      return (float)(var3 >>> 40) * 5.9604645E-8F;
   }
}
