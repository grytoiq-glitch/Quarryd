package radatiz.arwik.module.impl.render.worldtweaks;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.utils.render.zenith.ZenithParticleBatcher;

@Environment(EnvType.CLIENT)
public final class WeatherMistRenderer {
   public static final long bcL = 501470595897L;
   public static final int bcM = 2;
   public static final int bcN = 15;

   public static void II1Il11l111II11IIl(
      ZenithParticleBatcher var0, WeatherCoverGrid var1, WeatherPreset var2, float var3, float var4, double var5, double var7, double var9
   ) {
      float var11 = var2.bjf * var3;
      if (!(var11 <= 0.02F)) {
         var0.ll1I1IlIl1ll1lI111I1lIl1I(1.0F);
         byte var12 = 7;
         int var13 = (int)Math.floor(var5 / 2.0);
         int var14 = (int)Math.floor(var9 / 2.0);
         int var15 = var11 > 0.6F ? 4 : 3;
         double fwdX = var0.I1l11lIlI1lll1lI1l11();
         double fwdZ = var0.I1l1lIl1111();

         for (int var16 = -var12; var16 <= var12; var16++) {
            int var18 = var13 + var16;
            double cellCenterDX = var18 * 2.0 + 1.0 - var5;

            for (int var17 = -var12; var17 <= var12; var17++) {
               int var19 = var14 + var17;
               double cellCenterDZ = var19 * 2.0 + 1.0 - var9;
               if (!(cellCenterDX * cellCenterDX + cellCenterDZ * cellCenterDZ > 300.0)) {
                  long var20 = QhALjScDWOph(var18, var19);

                  for (int var22 = 0; var22 < var15; var22++) {
                     double var23 = ZenithParticleBatcher.II1Il11l111II11IIl(var20, var22, 0) * 2.0F;
                     double var25 = ZenithParticleBatcher.II1Il11l111II11IIl(var20, var22, 1) * 2.0F;
                     double var27 = var4 * (0.16 + 0.22 * ZenithParticleBatcher.II1Il11l111II11IIl(var20, var22, 2));
                     double var29 = var18 * 2.0 + VgnFsAs(var23 + var2.biS * var27, 2.0);
                     double var31 = var19 * 2.0 + VgnFsAs(var25 + var2.biT * var27, 2.0);
                     double var33 = var29 - var5;
                     double var35 = var31 - var9;
                     double dSq = var33 * var33 + var35 * var35;
                     if (dSq <= 225.0) {
                        if (dSq > 9.0) {
                           double dot = var33 * fwdX + var35 * fwdZ;
                           if (dot < 0.0 && dot * dot > 0.0625 * dSq) {
                              continue;
                           }
                        }

                        double var37 = Math.sqrt(dSq);
                        float var39 = (float)Math.min(1.0, var37 / 2.6);
                        float var40 = 1.0F - (float)Math.min(1.0, Math.max(0.0, var37 - 15.0 + 4.0) / 4.0);
                        float var41 = var11 * var39 * var40;
                        if (!(var41 * 0.13F <= 0.002F)) {
                           double var42 = var1.I1lll11Il1l1lIllIll(var29, var31);
                           if (var42 != Double.NEGATIVE_INFINITY) {
                              double var44 = var42 + 0.25 + 1.15 * ZenithParticleBatcher.II1Il11l111II11IIl(var20, var22, 3);
                              double var46 = Math.abs(var44 - var7);
                              if (!(var46 > 11.0)) {
                                 float var48 = (float)Math.min(1.0, (11.0 - var46) / 3.0);
                                 float var49 = var41 * var48;
                                 if (!(var49 * 0.13F <= 0.002F)) {
                                    float var50 = 0.55F
                                       + 0.45F
                                          * (float)Math.sin(
                                             var4 * (0.25 + 0.35 * ZenithParticleBatcher.II1Il11l111II11IIl(var20, var22, 4))
                                                + ZenithParticleBatcher.II1Il11l111II11IIl(var20, var22, 5) * 6.283F
                                          );
                                    float var51 = var49 * var50;
                                    if (!(var51 * 0.13F <= 0.002F)) {
                                       float var52 = 0.35F + 0.65F * jKbPcOrRQm(var29, var31, var4, var2.biS, var2.biT);
                                       float var53 = var51 * var52 * 0.13F;
                                       if (!(var53 <= 0.002F)) {
                                          float var54 = ZenithParticleBatcher.II1Il11l111II11IIl(var20, var22, 6);
                                          float var55 = 1.2F + 4.6F * var54 * var54;
                                          double var56 = (ZenithParticleBatcher.II1Il11l111II11IIl(var20, var22, 7) - 0.5F) * var55 * 0.7;
                                          double var58 = (ZenithParticleBatcher.II1Il11l111II11IIl(var20, var22, 8) - 0.5F) * var55 * 0.7;
                                          double var60 = (ZenithParticleBatcher.II1Il11l111II11IIl(var20, var22, 9) - 0.5F) * var55 * 0.35;
                                          var0.l1I1IlllIlI(var29 - var56, var44 - var60, var31 - var58, var55 * 0.78F, var2.bjg, var53);
                                          var0.l1I1IlllIlI(var29 + var56, var44 + var60, var31 + var58, var55 * 1.25F, var2.bjg, var53 * 0.72F);
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static float jKbPcOrRQm(double var0, double var2, float var4, float var5, float var6) {
      double var7 = var0 - var5 * var4 * 0.35;
      double var9 = var2 - var6 * var4 * 0.35;
      double var11 = Math.sin(var7 * 0.21 + var9 * 0.13) + Math.sin(var7 * 0.07 - var9 * 0.31 + 2.1) + Math.sin((var7 + var9) * 0.045 + var4 * 0.12);
      return (float)Math.clamp((var11 + 3.0) / 6.0, 0.0, 1.0);
   }

   public static double VgnFsAs(double var0, double var2) {
      double var4 = var0 % var2;
      return var4 < 0.0 ? var4 + var2 : var4;
   }

   public static long QhALjScDWOph(int var0, int var1) {
      return 501470595897L ^ var0 * -6752110988234923001L ^ var1 * -6939452855193903323L;
   }
}
