package radatiz.arwik.module.impl.render.worldtweaks;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import radatiz.arwik.utils.render.zenith.ZenithColor;
import radatiz.arwik.utils.render.zenith.ZenithFovTracker;
import radatiz.arwik.utils.render.zenith.ZenithParticleBatcher;

@Environment(EnvType.CLIENT)
public final class WeatherPrecipitationRenderer {
   public static final Identifier bcO = Identifier.of("zenith", "visuals/weather/drop.png");
   public static final Identifier bcP = Identifier.of("zenith", "visuals/weather/flake.png");
   public static final long bcQ = 374227287185L;
   public static final int bcR = 22;
   public static final float bcS = 7.0F;
   public static final float bcT = 11.0F;
   public static final float bcU = 5.0F;
   public static final float bcV = 6.0F;
   public static final Identifier bcW = Identifier.of("zenith", "visuals/weather/ripple.png");
   public static final float bcX = 0.075F;
   public static final float bcY = 1.4F;
   public static final float bcZ = 0.42F;
   public static final float bda = 9.5F;
   public static final float bdb = 1.5F;
   public static final float bdc = 3.2F;
   public static final float bdd = 3.2F;
   public static final float bde = 1.6F;
   public static final float bdf = 1.1F;
   public static final float bdg = 0.5F;
   public static final int bdh = 3;
   public static final int bdi = 3;
   public static final float bdj = 0.085F;
   public static final float bdk = 0.17F;
   public static final float bdl = 0.032F;
   public static final float bdm = 0.046F;
   public static final float bdn = 2.5F;
   public static final double bdo = 0.25;
   public static boolean bdp;
   public static double bdq;
   public static double bdr;
   public static final double bds = 0.55;
   public static final float bdt = 0.16F;
   public static final float bdu = 0.3F;
   public static final double bdv = 0.03125;
   public static float[] bdw = new float[0];
   public static int bdx;
   public static double bdy;
   public static double bdz;
   public static double bdA;
   public static double bdB;
   public static double bdC;
   public static double bdD;
   public static final float bdE = 1.0F;
   public static final float bdF = 0.74F;
   public static final float bdG = 0.46F;
   public static final double STEP_W1 = 0.0165625;
   public static final double COS_STEP_1 = Math.cos(0.0165625);
   public static final double SIN_STEP_1 = Math.sin(0.0165625);
   public static final double STEP_W2 = 0.0409375;
   public static final double COS_STEP_2 = Math.cos(0.0409375);
   public static final double SIN_STEP_2 = Math.sin(0.0409375);
   public static final double COEFF_1 = 0.5283018867924528;
   public static final double COEFF_2 = 0.13740458015267173;

   public static void II1Il11l111II11IIl(
      ZenithParticleBatcher var0, WeatherCoverGrid var1, WeatherPreset var2, float var3, double var4, double var6, double var8, double var10
   ) {
      if (var2.biP == 2) {
         var3 *= 1.0F - Math.clamp(var2.bjh, 0.0F, 1.0F);
      }

      waLsrAy6(var0, var1, var2, var3, var4, var6, var8, var10, 11.0F, 5.0F, 6.0F, 22, 7.0F);
   }

   public static void UeMK7uXkqg1e(ZenithParticleBatcher var0) {
      var0.IlIIIIlllI1lll();
      bdp = var0.ll1llI11II1I11();
      bdq = var0.lIII1lIllllIlI1II1l();
      bdr = var0.IllI1I1IIl111();
   }

   public static boolean dXa3EQ(ZenithParticleBatcher var0, double var1, double var3, double var5, double var7) {
      if (!bdp) {
         return false;
      } else {
         double var9 = var1 - var0.l11I1llIlIlllIllI11Ill1();
         double var11 = var3 - var0.Ill1lIII1lI11lI11l1I();
         double var13 = var5 - var0.I1lIlI1llll1I1II1llII1();
         double var15 = var9 * var0.I1l11lIlI1lll1lI1l11() + var11 * var0.llI1Ill1l11lIIlIll1lIl11ll() + var13 * var0.I1l1lIl1111();
         double var17 = var7 + 0.25 + var15 * bdr;
         if (var17 < 0.0) {
            return true;
         } else {
            double var19 = var9 * var9 + var11 * var11 + var13 * var13 - var15 * var15;
            return var19 * bdq * bdq > var17 * var17;
         }
      }
   }

   public static void waLsrAy6(
      ZenithParticleBatcher var0,
      WeatherCoverGrid var1,
      WeatherPreset var2,
      float var3,
      double var4,
      double var6,
      double var8,
      double var10,
      float var12,
      float var13,
      float var14,
      int var15,
      float var16
   ) {
      if (var2.biP != 0) {
         float var17 = var2.biQ * var3;
         if (!(var17 <= 0.01F)) {
            UeMK7uXkqg1e(var0);
            boolean var18 = var2.biP == 2;
            var0.ll1I1IlIl1ll1lI111I1lIl1I(0.0F);
            float var19 = 2.0F * ZenithFovTracker.lIIlIlllIII1() / Math.max(1, MinecraftClient.getInstance().getWindow().getFramebufferHeight());
            int var20 = (int)Math.floor(var6);
            int var21 = (int)Math.floor(var10);
            float var22 = (var18 ? 3.2F : 3.2F) * var17;
            float var23 = (var18 ? 1.5F : 9.5F) * Math.max(0.05F, var2.biR);
            float var24 = (float)II1IIIII1ll1IIIl1lI1l1IIlI1I(var4);
            float var25 = var2.biS * var24;
            float var26 = var2.biT * var24;
            float var27 = (float)Math.sqrt(var25 * var25 + var26 * var26);
            GaWWWJaiYYj(var4, var18 ? 48.0 : 8.0);
            var0.l11lIlIIll1III1(var18 ? bcP : bcO);
            if (var18) {
               eXpIOpAxYEWY(var0);
            }

            float var28 = var18 ? bTb0K3AYTOP1(var2.biO) : 1.0F;
            float var29 = var18 ? var13 * 1.6F : var13 * 1.8F;
            float var30 = var18 ? var14 : var14 * 1.35F;
            float var31 = var29 + var30;
            double var32 = var8 - var30;
            double var34 = var8 + var29;
            float var36 = var18 ? 1.1F : 1.6F;
            float var37 = var31 / var12;
            int var38 = Math.min(var15, var1.I1IlIlII1lI1lI11lIl1IIIII());
            int var39 = var38 * var38;
            boolean cullBack = bdp;
            double fwdX = var0.I1l11lIlI1lll1lI1l11();
            double fwdZ = var0.I1l1lIl1111();
            int gridOriginX = var1.llIIl11llIlI11lIlIl1();
            int gridOriginZ = var1.IlIlI111I111III11I1Il1I1l1l11I();
            int gridRad = var1.I1IlIlII1lI1lI11lIl1IIIII();
            int gridStride = var1.stride();
            double[] gridSkyHeights = var1.rawSkyHeights();
            byte[] gridLights = var1.rawLight();

            for (int var40 = -var38; var40 <= var38; var40++) {
               int var40Sq = var40 * var40;
               int var43 = var20 + var40;
               int gx = var43 - gridOriginX;
               boolean xInGrid = gx >= -gridRad && gx <= gridRad;
               if (xInGrid) {
                  int gridRow = (gx + gridRad) * gridStride + gridRad;
                  double var45 = var43 + 0.5 - var6;

                  for (int var41 = -var38; var41 <= var38; var41++) {
                     int var42 = var40Sq + var41 * var41;
                     if (var42 <= var39) {
                        int var44 = var21 + var41;
                        int gz = var44 - gridOriginZ;
                        if (gz >= -gridRad && gz <= gridRad) {
                           int gridIdx = gridRow + gz;
                           double var50 = gridSkyHeights[gridIdx];
                           if (var50 != Double.NEGATIVE_INFINITY && !(var50 > var34)) {
                              double var47 = var44 + 0.5 - var10;
                              double distSqXZ = var45 * var45 + var47 * var47;
                              if (cullBack && distSqXZ > 9.0) {
                                 double dot = var45 * fwdX + var47 * fwdZ;
                                 if (dot < 0.0 && dot * dot > 0.0625 * distSqXZ) {
                                    continue;
                                 }
                              }

                              float var49 = (float)Math.sqrt(distSqXZ);
                              float var52 = Math.min(1.0F, var49 / var36);
                              float var53 = 1.0F - alU2AGyzag(var38 - 4.0F, var38, var49);
                              float var54 = var52 * var53;
                              if (!(var54 <= 0.02F)) {
                                 long var55 = YXBdMPo0D(var43, var44);
                                 float var57 = var22 * var37 / (1.0F + var49 / var16);
                                 int var58 = (int)var57;
                                 if (ZenithParticleBatcher.II1Il11l111II11IIl(var55, 0, 7) < var57 - var58) {
                                    var58++;
                                 }

                                 float var59 = var18 ? ktHH3uXwnVEW(gridLights[gridIdx] / 15.0F, var2.biO) : 0.0F;

                                 for (int var60 = 0; var60 < var58; var60++) {
                                    if (var18) {
                                       hxd09I2vl(
                                          var0,
                                          var2,
                                          var55,
                                          var60,
                                          var50,
                                          var4,
                                          var23,
                                          var3 * var54,
                                          var43,
                                          var44,
                                          var25,
                                          var26,
                                          var27,
                                          var31,
                                          var32,
                                          var34,
                                          var28,
                                          var59
                                       );
                                    } else {
                                       ZE0MaZb8UXct(
                                          var0,
                                          var2,
                                          var55,
                                          var60,
                                          var50,
                                          var4,
                                          var23,
                                          var3 * var54,
                                          var43,
                                          var44,
                                          var25,
                                          var26,
                                          var31,
                                          var32,
                                          var34,
                                          var19,
                                          var49
                                       );
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }

            if (!var18) {
               PDpQP9PFFI(var0, var1, var2, var3, var4, var6, var8, var10, var15);
            }
         }
      }
   }

   public static void ZE0MaZb8UXct(
      ZenithParticleBatcher var0,
      WeatherPreset var1,
      long var2,
      int var4,
      double var5,
      double var7,
      float var9,
      float var10,
      int var11,
      int var12,
      float var13,
      float var14,
      float var15,
      double var16,
      double var18,
      float var20,
      float var21
   ) {
      float var22 = ZenithParticleBatcher.II1Il11l111II11IIl(var2, var4, 0);
      float var23 = ZenithParticleBatcher.II1Il11l111II11IIl(var2, var4, 1);
      float var24 = ZenithParticleBatcher.II1Il11l111II11IIl(var2, var4, 2);
      float var25 = ZenithParticleBatcher.II1Il11l111II11IIl(var2, var4, 4);
      float var26 = var9 * (0.8F + 0.45F * var25);
      double var27 = iySCrT(var7 * var26 + var24 * var15, var15);
      double var29 = QQcwD4SFC(-var27, var15, var16);
      if (!(var29 > var18)) {
         double var31 = var29 - var5;
         if (!(var31 < 0.0)) {
            float var33 = var26 * 0.075F * (0.62F + 0.76F * ZenithParticleBatcher.II1Il11l111II11IIl(var2, var4, 11));
            float var34 = var33 * 0.5F;
            float var35 = Math.max(0.014F + 0.016F * var25, var20 * var21 * 1.4F);
            float var36 = 0.05F + 0.04F * ZenithParticleBatcher.II1Il11l111II11IIl(var2, var4, 6);
            double var37 = 0.55 * var26 * YbafLdMY(var31 / var26);
            double var39 = var11 + var22 - var1.biS * var37;
            double var41 = var12 + var23 - var1.biT * var37;
            if (!dXa3EQ(var0, var39, var29, var41, var36 * 1.17F + var33 + var35)) {
               double var43 = Math.sin(var29 * 1.7 + var24 * 6.283) * var36;
               double var45 = var39 + var43;
               double var47 = var41 + var43 * 0.6;
               float var49 = Math.min(1.0F, (float)var31 / 0.45F);
               float var50 = Math.min(1.0F, (float)(var18 - var29) / 2.5F);
               float var51 = Math.min(1.0F, var21 / 3.2F);
               float var52 = var10 * var49 * var50 * var51 * (0.36F + 0.48F * var25 * var25);
               int var53 = ZenithColor.IIl1IlII1III1IIl1IIl(var1.biU, var52);
               float var54 = (ZenithParticleBatcher.II1Il11l111II11IIl(var2, var4, 12) - 0.5F) * 0.11F;
               double var55 = -var13 * 0.55 + var54;
               double var57 = -var14 * 0.55 + var54 * 0.6;
               double var59 = Math.sqrt(var55 * var55 + 1.0 + var57 * var57);
               var0.II1Il11l111II11IIl(
                  var45 + var55 / var59 * var34,
                  var29 + var34 / var59,
                  var47 + var57 / var59 * var34,
                  var55,
                  1.0,
                  var57,
                  var34,
                  var35,
                  0.0F,
                  0.0F,
                  1.0F,
                  1.0F,
                  var53
               );
            }
         }
      }
   }

   public static void PDpQP9PFFI(
      ZenithParticleBatcher var0, WeatherCoverGrid var1, WeatherPreset var2, float var3, double var4, double var6, double var8, double var10, int var12
   ) {
      float var13 = var2.biV * var2.biQ * var3;
      if (!(var13 <= 0.02F)) {
         var0.l11lIlIIll1III1(bcW);
         var0.ll1I1IlIl1ll1lI111I1lIl1I(0.0F);
         int var14 = (int)Math.floor(var6);
         int var15 = (int)Math.floor(var10);
         int var16 = Math.min(9, Math.min(var12, var1.I1IlIlII1lI1lI11lIl1IIIII()));
         int rMaxSq = var16 * var16;
         double fwdX = var0.I1l11lIlI1lll1lI1l11();
         double fwdZ = var0.I1l1lIl1111();

         for (int var17 = -var16; var17 <= var16; var17++) {
            int dxSq = var17 * var17;
            int var19 = var14 + var17;

            for (int var18 = -var16; var18 <= var16; var18++) {
               int rSq = dxSq + var18 * var18;
               if (rSq <= rMaxSq) {
                  if (rSq >= 9) {
                     double dot = var17 * fwdX + var18 * fwdZ;
                     if (dot < 0.0 && dot * dot > 0.0625 * rSq) {
                        continue;
                     }
                  }

                  int var20 = var15 + var18;
                  double var21 = var1.IlII1111lllIlllIlllII(var19, var20);
                  if (var21 != Double.NEGATIVE_INFINITY && !(Math.abs(var21 - var8) > 8.0)) {
                     float var23 = (float)Math.sqrt(rSq);
                     float var24 = (1.0F - alU2AGyzag(var16 - 3.0F, var16, var23)) * Math.min(1.0F, var23 / 1.5F);
                     if (!(var24 <= 0.02F)) {
                        long var25 = YXBdMPo0D(var19, var20) ^ 93L;
                        int var27 = var13 > 0.6F ? 2 : 1;

                        for (int var28 = 0; var28 < var27; var28++) {
                           float var29 = 0.9F + 0.7F * ZenithParticleBatcher.II1Il11l111II11IIl(var25, var28, 1);
                           float var30 = (float)iySCrT(var4 + ZenithParticleBatcher.II1Il11l111II11IIl(var25, var28, 2) * var29, var29);
                           if (!(var30 > 0.42F)) {
                              float var31 = var30 / 0.42F;
                              float var32 = 0.06F + 0.2F * (float)Math.sqrt(var31);
                              int var33 = ZenithColor.IIl1IlII1III1IIl1IIl(var2.biU, var13 * var24 * (1.0F - var31) * 0.55F);
                              if (var33 >>> 24 != 0) {
                                 double var34 = var19 + ZenithParticleBatcher.II1Il11l111II11IIl(var25, var28, 3);
                                 double var36 = var20 + ZenithParticleBatcher.II1Il11l111II11IIl(var25, var28, 4);
                                 if (!dXa3EQ(var0, var34, var21 + 0.02, var36, var32 * 1.42F)) {
                                    var0.II1Il11l111II11IIl(var34, var21 + 0.02, var36, 1.0, 0.0, var32, var32, 0.0F, 0.0F, 1.0F, 1.0F, var33);
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         var0.l11lIlIIll1III1(bcO);
      }
   }

   public static void hxd09I2vl(
      ZenithParticleBatcher var0,
      WeatherPreset var1,
      long var2,
      int var4,
      double var5,
      double var7,
      float var9,
      float var10,
      int var11,
      int var12,
      float var13,
      float var14,
      float var15,
      float var16,
      double var17,
      double var19,
      float var21,
      float var22
   ) {
      float var23 = ZenithParticleBatcher.II1Il11l111II11IIl(var2, var4, 0);
      float var24 = ZenithParticleBatcher.II1Il11l111II11IIl(var2, var4, 1);
      float var25 = ZenithParticleBatcher.II1Il11l111II11IIl(var2, var4, 2);
      boolean var26 = ZenithParticleBatcher.II1Il11l111II11IIl(var2, var4, 9) < 0.34F;
      float var27 = ZenithParticleBatcher.II1Il11l111II11IIl(var2, var4, 5);
      float var28 = var27 * var27;
      float var29 = var26 ? var9 * (2.1F + 0.7F * var28) : var9 * (1.25F - 0.5F * var28);
      double var30 = iySCrT(var7 * var29 + var25 * var16, var16);
      double var32 = QQcwD4SFC(-var30, var16, var17);
      if (!(var32 > var19)) {
         double var34 = Math.max(0.0, var32 - var5);
         float var36 = var26 ? 0.0F : (0.55F + 0.45F * var28) * 0.22F;
         var32 += Math.sin(var7 * 0.83 + var25 * 6.283F) * var36;
         double var37 = var32 - var5;
         if (!(var37 < 0.0)) {
            float var39 = var26 ? 0.032F + 0.046F * var28 : 0.085F + 0.17F * var28;
            float var40 = (0.2F + 0.5F * var15) * (0.55F + 0.75F * var28) * (var26 ? 0.35F : 1.0F);
            double var41 = 0.55 * var29 * YbafLdMY(var34 / var29);
            double var43 = var11 + var23 - var1.biS * var41;
            double var45 = var12 + var24 - var1.biT * var41;
            float var47 = alU2AGyzag(0.16F, 0.3F, var15);
            float var48 = var40 * 1.3F + var39 * 1.42F;
            if (var47 > 0.0F) {
               var48++;
            }

            if (!dXa3EQ(var0, var43, var32, var45, var48)) {
               double var49 = var25 * 6.283F + var7 * (0.55F + 0.45F * ZenithParticleBatcher.II1Il11l111II11IIl(var2, var4, 4));
               double var51 = var43 + Math.sin(var49) * var40;
               double var53 = var45 + Math.cos(var49 * 0.73F) * var40 * 0.8;
               double var55 = var25 * 6.283F + var7 * (1.1F + 2.3F * ZenithParticleBatcher.II1Il11l111II11IIl(var2, var4, 10));
               float var57 = var26 ? 1.0F : (float)Math.abs(Math.sin(var55));
               float var58 = var26 ? 1.0F : 0.58F + 0.42F * var57;
               float var59 = Math.min(1.0F, (float)var37 / 0.35F);
               float var60 = Math.min(1.0F, (float)(var19 - var32) / 2.5F);
               float var61 = var10
                  * var59
                  * var60
                  * var58
                  * (var26 ? 0.62F + 0.28F * var28 : 0.74F + 0.26F * ZenithParticleBatcher.II1Il11l111II11IIl(var2, var4, 6));
               int var62 = pfx2LiVLh(var1.biU, var21, var22);
               int var63 = ZenithColor.IIl1IlII1III1IIl1IIl(var62, var61);
               int var64 = var26 ? 3 : (int)(ZenithParticleBatcher.II1Il11l111II11IIl(var2, var4, 13) * 3.0F) % 3;
               float var65 = var64 % 2 * 0.5F;
               float var66 = var64 / 2 * 0.5F;
               double var67;
               double var69;
               double var71;
               if (var26) {
                  double var73 = Math.sin(var49 * 0.6) * 0.45;
                  var67 = -var13 * 0.3 + var73;
                  var69 = 1.0;
                  var71 = -var14 * 0.3 + var73 * 0.6;
               } else {
                  double var80 = var55 * 0.53;
                  double var75 = Math.cos(var80);
                  double var77 = Math.sin(var80);
                  var67 = bdB * var75 + bdz * var77;
                  var69 = bdC * var75;
                  var71 = bdD * var75 + bdA * var77;
               }

               var0.II1Il11l111II11IIl(var51, var32, var53, var67, var69, var71, var39, var39 * var58, var65, var66, var65 + 0.5F, var66 + 0.5F, var63);
               if (!(var47 <= 0.0F) && !(ZenithParticleBatcher.II1Il11l111II11IIl(var2, var4, 8) > 0.3F * var47)) {
                  float var81 = (0.3F + 0.45F * ZenithParticleBatcher.II1Il11l111II11IIl(var2, var4, 7)) * (0.6F + 0.8F * var47);
                  double var74 = var13 / Math.max(var15, 1.0E-4F);
                  double var76 = var14 / Math.max(var15, 1.0E-4F);
                  var0.II1Il11l111II11IIl(
                     var51,
                     var32,
                     var53,
                     var51 + var74 * var81,
                     var32 + var81 * 0.08,
                     var53 + var76 * var81,
                     ZenithColor.IIl1IlII1III1IIl1IIl(var62, var61 * 0.35F * var47)
                  );
               }
            }
         }
      }
   }

   public static float bTb0K3AYTOP1(float var0) {
      float var1 = (float)Math.sqrt(Math.clamp(var0, 0.0F, 1.0F));
      return Math.max(0.16F, var1) / Math.max(0.88F, var1);
   }

   public static float ktHH3uXwnVEW(float var0, float var1) {
      float var2 = var0 * var0;
      return var2 * (1.0F - Math.clamp(var1, 0.0F, 1.0F) * 0.85F);
   }

   public static int pfx2LiVLh(int var0, float var1, float var2) {
      if (var1 >= 0.999F && var2 <= 0.001F) {
         return var0;
      } else {
         float var3 = (var0 >> 16 & 0xFF) / 255.0F;
         float var4 = (var0 >> 8 & 0xFF) / 255.0F;
         float var5 = (var0 & 0xFF) / 255.0F;
         var3 = var3 * var1 + 1.0F * var2;
         var4 = var4 * var1 + 0.74F * var2;
         var5 = var5 * var1 + 0.46F * var2;
         return var0 & 0xFF000000
            | Math.clamp((long)((int)(var3 * 255.0F + 0.5F)), 0, 255) << 16
            | Math.clamp((long)((int)(var4 * 255.0F + 0.5F)), 0, 255) << 8
            | Math.clamp((long)((int)(var5 * 255.0F + 0.5F)), 0, 255);
      }
   }

   public static void eXpIOpAxYEWY(ZenithParticleBatcher var0) {
      double var1 = var0.I1l11lIlI1lll1lI1l11();
      double var3 = var0.llI1Ill1l11lIIlIll1lIl11ll();
      double var5 = var0.I1l1lIl1111();
      double var7 = Math.sqrt(var1 * var1 + var5 * var5);
      double var9 = var7 < 1.0E-4 ? 1.0 : var5 / var7;
      double var11 = var7 < 1.0E-4 ? 0.0 : -var1 / var7;
      bdz = var9;
      bdA = var11;
      bdB = -var11 * var3;
      bdC = var11 * var1 - var9 * var5;
      bdD = var9 * var3;
   }

   public static double ll1l1II1ll1lI1Il(double var0) {
      return II1IIIII1ll1IIIl1lI1l1IIlI1I(var0);
   }

   public static double II1IIIII1ll1IIIl1lI1l1IIlI1I(double var0) {
      return 0.72 + 0.28 * Math.sin(var0 * 0.53) + 0.18 * Math.sin(var0 * 1.31 + 2.1);
   }

   public static double YFYl9TdF(double var0) {
      return 0.72 * var0 - 0.5283018867924528 * Math.cos(var0 * 0.53) - 0.13740458015267173 * Math.cos(var0 * 1.31 + 2.1);
   }

   public static void GaWWWJaiYYj(double var0, double var2) {
      int var4 = (int)Math.ceil(var2 / 0.03125) + 2;
      if (bdw.length < var4) {
         bdw = new float[var4];
      }

      double var5 = YFYl9TdF(var0);
      double c1 = 0.0;
      double s1 = 0.0;
      double c2 = 0.0;
      double s2 = 0.0;

      for (int var7 = 0; var7 < var4; var7++) {
         double t = var0 + var7 * 0.03125;
         if ((var7 & 127) == 0) {
            double a1 = t * 0.53;
            double a2 = t * 1.31 + 2.1;
            c1 = Math.cos(a1);
            s1 = Math.sin(a1);
            c2 = Math.cos(a2);
            s2 = Math.sin(a2);
         } else {
            double nc1 = c1 * COS_STEP_1 - s1 * SIN_STEP_1;
            s1 = s1 * COS_STEP_1 + c1 * SIN_STEP_1;
            c1 = nc1;
            double nc2 = c2 * COS_STEP_2 - s2 * SIN_STEP_2;
            s2 = s2 * COS_STEP_2 + c2 * SIN_STEP_2;
            c2 = nc2;
         }

         double integral = 0.72 * t - 0.5283018867924528 * c1 - 0.13740458015267173 * c2;
         bdw[var7] = (float)(integral - var5);
      }

      bdx = var4;
      bdy = var0;
   }

   public static double YbafLdMY(double var0) {
      if (!(var0 > 0.0)) {
         return 0.0;
      } else {
         double var2 = var0 / 0.03125;
         int var4 = (int)var2;
         if (var4 >= bdx - 1) {
            return YFYl9TdF(bdy + var0) - YFYl9TdF(bdy);
         } else {
            float var5 = bdw[var4];
            return var5 + (bdw[var4 + 1] - var5) * (var2 - var4);
         }
      }
   }

   public static double QQcwD4SFC(double var0, float var2, double var3) {
      return var3 + iySCrT(var0 - var3, var2);
   }

   public static float alU2AGyzag(float var0, float var1, float var2) {
      float var3 = Math.clamp((var2 - var0) / Math.max(var1 - var0, 1.0E-4F), 0.0F, 1.0F);
      return var3 * var3 * (3.0F - 2.0F * var3);
   }

   public static double iySCrT(double var0, double var2) {
      double var4 = var0 - Math.floor(var0 / var2) * var2;
      if (var4 >= var2) {
         var4 -= var2;
      } else if (var4 < 0.0) {
         var4 += var2;
      }

      return var4;
   }

   public static boolean cIspq7jLVF(ZenithParticleBatcher var0, double var1, double var3, float var5) {
      return var5 < 3.0F ? false : var1 * var0.I1l11lIlI1lll1lI1l11() + var3 * var0.I1l1lIl1111() < -0.25 * var5;
   }

   public static long YXBdMPo0D(int var0, int var1) {
      return 374227287185L ^ var0 * -7046029254386353131L ^ var1 * -4417276706812531889L;
   }
}
