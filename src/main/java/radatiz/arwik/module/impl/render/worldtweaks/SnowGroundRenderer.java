package radatiz.arwik.module.impl.render.worldtweaks;

import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import radatiz.arwik.utils.render.zenith.ZenithColor;
import radatiz.arwik.utils.render.zenith.ZenithParticleBatcher;

@Environment(EnvType.CLIENT)
public final class SnowGroundRenderer {
   public static final long beG = 488613995701L;
   public static final int beH = 48;
   public static final float beI = 0.55F;
   public static final double beJ = 0.01;
   public static final double beK = 0.004;
   public static final double beL = 0.006;
   public static final double beM = 0.05;
   public static final float beN = 0.015F;
   public static final float beO = 0.167F;
   public static final float beP = 0.147F;
   public static final float beQ = 0.054F;
   public static final float beR = 0.585F;
   public static final float beS = 5.5F;
   public static final float beT = 0.24F;
   public static final float beU = 0.58F;
   public static final float beV = 0.38F;
   public static final float beW = 2.0F;
   public static final float beX = 0.42F;
   public static final float beY = 14.0F;
   public static final float beZ = 0.16F;
   public static final float[] bfa = new float[]{0.78F, 0.84F, 0.96F};
   public static final float bfb = 1.6F;
   public static final float bfc = 0.1F;
   public static final float bfd = 90.0F;
   public static final float bfe = 0.95F;
   public static final int bff = 127;
   public static final float bfg = 0.35F;
   public static final long bfh = 400L;
   public static final float[] bfi = new float[]{0.95F, 0.97F, 1.0F};
   public static final float[] bfj = new float[]{0.74F, 0.81F, 0.96F};
   public static final SnowGroundRenderer.II1Il11l111II11IIl bfk = new SnowGroundRenderer.II1Il11l111II11IIl();
   public static final Identifier bfl = Identifier.of("zenith", "visuals/weather/flake.png");
   public static final float bfm = 15.0F;
   public static final int bfn = 18;
   public static double[] bfo = new double[0];
   public static int bfp;

   public static float lIIllllI1l1lII1lI1l1l1() {
      return 48.0F;
   }

   public static void II1Il11l111II11IIl(
      ZenithParticleBatcher var0,
      WeatherCoverGrid var1,
      WeatherPreset var2,
      float var3,
      SnowFootprints var4,
      long var5,
      double var7,
      double var9,
      double var11,
      float var13
   ) {
      xapDeF(bfk, var0, var1, var2, var3, var4, var5, var7, var9, var11, 48, var13);
   }

   public static float IIlIlllIIllIl1IlIl1I11I1II(double var0, double var2) {
      SnowGroundRenderer.II1Il11l111II11IIl var4 = bfk;
      WeatherCoverGrid var5 = var4.bfH;
      if (var4.bfC && var4.bfw != 0 && var4.bft.length != 0 && var5 != null) {
         int var6 = (int)Math.floor(var0);
         int var7 = (int)Math.floor(var2);
         int var8 = var4.NKzLvTRsgER(var6, var7);
         int var9 = var4.NKzLvTRsgER(var6 + 1, var7);
         int var10 = var4.NKzLvTRsgER(var6, var7 + 1);
         int var11 = var4.NKzLvTRsgER(var6 + 1, var7 + 1);
         if (var8 >= 0 && var9 >= 0 && var10 >= 0 && var11 >= 0) {
            int var12 = var6 - var5.llIIl11llIlI11lIlIl1();
            int var13 = var7 - var5.IlIlI111I111III11I1Il1I1l1l11I();
            double var14 = var5.l1l11II1IIIllIlll(var12, var13);
            if (var14 != Double.NEGATIVE_INFINITY && var5.ll11II1I1l1(var12, var13)) {
               float var16 = SnowDisturbanceTracker.II1Il11l111II11IIl(var6, var7, var14, System.currentTimeMillis());
               if (var16 <= 0.001F) {
                  return 0.0F;
               } else {
                  float var17 = var5.lllIl11lIl1l1l1l1(var12, var13) ? 0.55F : 1.0F;
                  float var18 = tKTSaKE(var4, var8, var14);
                  float var19 = tKTSaKE(var4, var9, var14);
                  float var20 = tKTSaKE(var4, var10, var14);
                  float var21 = tKTSaKE(var4, var11, var14);
                  float var22 = (float)(var0 - var6);
                  float var23 = (float)(var2 - var7);
                  float var24 = var18 + (var19 - var18) * var22;
                  float var25 = var20 + (var21 - var20) * var22;
                  return 0.006F + (var24 + (var25 - var24) * var23) * var17 * var16;
               }
            } else {
               return 0.0F;
            }
         } else {
            return 0.0F;
         }
      } else {
         return 0.0F;
      }
   }

   public static float tKTSaKE(SnowGroundRenderer.II1Il11l111II11IIl var0, int var1, double var2) {
      float var4 = var0.bft[var1];
      float var5 = var0.bfv[var1];
      if (var5 > 0.0F && var2 - var0.bfO[var1] < 0.05) {
         var4 += var5;
      }

      return var4;
   }

   public static void Ill111IlI11l(double[] var0, int var1) {
      if (var0 != null && var1 > 0) {
         if (bfo.length < var1 * 3) {
            bfo = new double[var1 * 3];
         }

         System.arraycopy(var0, 0, bfo, 0, var1 * 3);
         bfp = var1;
      } else {
         bfp = 0;
      }
   }

   public static void xapDeF(
      SnowGroundRenderer.II1Il11l111II11IIl var0,
      ZenithParticleBatcher var1,
      WeatherCoverGrid var2,
      WeatherPreset var3,
      float var4,
      SnowFootprints var5,
      long var6,
      double var8,
      double var10,
      double var12,
      int var14,
      float var15
   ) {
      boolean var16 = var0 == bfk;
      if (!var3.bjc) {
         var0.bfC = false;
         if (var16) {
            SnowDisturbanceTracker.l1lI1l1111II111I11l();
            HhtP6x();
         }
      } else {
         float var17 = var3.biW * Math.clamp(var4, 0.0F, 1.0F);
         if (var17 <= 0.02F) {
            var0.bfC = false;
            if (var16) {
               HhtP6x();
            }
         } else {
            var1.ll1I1IlIl1ll1lI111I1lIl1I(0.0F);
            int var18 = (int)Math.floor(var8);
            int var19 = (int)Math.floor(var12);
            int var20 = Math.min(var14, var2.I1IlIlII1lI1lI11lIl1IIIII());
            if (var16) {
               SnowDisturbanceTracker.IlllIIIl11Il11IIIlI1I11I1II1(var6);
            }

            CEjMbqt(var1, var3, var4, var6, var8, var10, var12);
            boolean var21 = var16 && SnowGroundShader.lIlIl1111lI1I11llIl1();
            boolean var22 = EpRNyMVXDW4m(var0, var2, var3, var18, var19, var20, var17 * var15, var8, var10, var12, var6, var21);
            long var23 = var16 ? Ud53ZK(var2) : 0L;
            if (!var22 && var23 != var0.bfB) {
               int len = var0.bfw * var0.bfw;
               System.arraycopy(var0.bfs, 0, var0.bft, 0, len);
               System.arraycopy(var0.bfu, 0, var0.bfv, 0, len);
            }

            if (var22 || var23 != var0.bfB) {
               if (var16) {
                  Cpm6Fp0xPZ(var0, var2);
               }

               var0.bfB = var23;
            }

            float[] var25 = var0.bft;
            int[] var26 = var0.apA;
            if (var21) {
               long var27 = (rFHZ7wxcr(var0, var18, var19, var20, var2) * 31L + SnowDisturbanceTracker.IlIl1I1IIllI11lIlIl(var6)) * 31L + var0.bfB;
               boolean var29 = Double.isNaN(var0.bfr) || Math.abs(var10 - var0.bfr) > 16.0;
               if (var27 == var0.bfq && !var29 && SnowGroundShader.Illl11IIIllI1111l1lII()) {
                  return;
               }

               var0.bfq = var27;
               var0.bfr = var10;
               SnowGroundShader.III1IIIlIl11l111ll1l();
            }

            int var56 = var20 * var20;
            int gridOriginX = var2.llIIl11llIlI11lIlIl1();
            int gridOriginZ = var2.IlIlI111I111III11I1Il1I1l1l11I();
            int gridRad = var2.I1IlIlII1lI1lI11lIl1IIIII();
            int gridStride = var2.stride();
            double[] gridHeights = var2.rawHeights();
            boolean[] gridOpen = var2.rawOpen();
            boolean[] gridCanopy = var2.rawCanopy();
            boolean hasDisturbances = SnowDisturbanceTracker.IIl11ll1IlI();
            int meshStride = var0.bfw;
            int meshRad = var0.bfx;
            int rowBaseOffset = (var18 - var0.bfy + meshRad) * meshStride + var19 - var0.bfz + meshRad;

            for (int var30 = -var20; var30 <= var20; var30++) {
               int dxSq = var30 * var30;
               int var32 = var18 + var30;
               int var34 = var32 - gridOriginX;
               if (var34 >= -gridRad && var34 <= gridRad) {
                  int gridRow = (var34 + gridRad) * gridStride + gridRad;
                  int meshRow = rowBaseOffset + var30 * meshStride;

                  for (int var31 = -var20; var31 <= var20; var31++) {
                     if (dxSq + var31 * var31 <= var56) {
                        int var33 = var19 + var31;
                        int var35 = var33 - gridOriginZ;
                        if (var35 >= -gridRad && var35 <= gridRad) {
                           int gridIdx = gridRow + var35;
                           double var36 = gridHeights[gridIdx];
                           if (var36 != Double.NEGATIVE_INFINITY && gridOpen[gridIdx] && !(Math.abs(var36 - var10) > 64.0)) {
                              int var38 = meshRow + var31;
                              int var39 = var38 + meshStride;
                              int var40 = var39 + 1;
                              int var41 = var38 + 1;
                              float var42 = hasDisturbances ? SnowDisturbanceTracker.II1Il11l111II11IIl(var32, var33, var36, var6) : 1.0F;
                              if (!(var42 <= 0.001F)) {
                                 float var43 = gridCanopy[gridIdx] ? 0.55F : 1.0F;
                                 float var44;
                                 float var45;
                                 float var46;
                                 float var47;
                                 if (var42 >= 1.0F) {
                                    var44 = tKTSaKE(var0, var38, var36) * var43;
                                    var45 = tKTSaKE(var0, var39, var36) * var43;
                                    var46 = tKTSaKE(var0, var40, var36) * var43;
                                    var47 = tKTSaKE(var0, var41, var36) * var43;
                                 } else {
                                    var44 = tKTSaKE(var0, var38, var36) * tdzLpLwO(var42, var32, var33) * var43;
                                    var45 = tKTSaKE(var0, var39, var36) * tdzLpLwO(var42, var32 + 1, var33) * var43;
                                    var46 = tKTSaKE(var0, var40, var36) * tdzLpLwO(var42, var32 + 1, var33 + 1) * var43;
                                    var47 = tKTSaKE(var0, var41, var36) * tdzLpLwO(var42, var32, var33 + 1) * var43;
                                 }

                                 if (!(var44 + var45 + var46 + var47 <= 0.008F)) {
                                    double var48 = var36 + 0.006;
                                    int var50 = var26[var38];
                                    int var51 = var26[var39];
                                    int var52 = var26[var40];
                                    int var53 = var26[var41];
                                    XhNtHNRYD(
                                       var1,
                                       var21,
                                       var32,
                                       var48 + var44,
                                       var33,
                                       var32,
                                       var48 + var47,
                                       var33 + 1,
                                       var32 + 1,
                                       var48 + var46,
                                       var33 + 1,
                                       var32 + 1,
                                       var48 + var45,
                                       var33,
                                       var50,
                                       var53,
                                       var52,
                                       var51
                                    );
                                    float var54 = var42 * var43;
                                    XBgcPKEHli(var1, var21, var2, var32, var33, var36, var48, 0, -1, var50, var51, var44, var45, var54, var6);
                                    XBgcPKEHli(var1, var21, var2, var32, var33, var36, var48, 1, 0, var51, var52, var45, var46, var54, var6);
                                    XBgcPKEHli(var1, var21, var2, var32, var33, var36, var48, 0, 1, var52, var53, var46, var47, var54, var6);
                                    XBgcPKEHli(var1, var21, var2, var32, var33, var36, var48, -1, 0, var53, var50, var47, var44, var54, var6);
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

   public static float tdzLpLwO(float var0, int var1, int var2) {
      if (var0 >= 1.0F) {
         return 1.0F;
      } else {
         float var3 = bGZKtnBmfLS(var1 + 811, var2 - 277) * 0.18F;
         float var4 = Math.clamp((var0 - var3) / (1.0F - var3), 0.0F, 1.0F);
         return Math.max(var4, var0 * 0.55F);
      }
   }

   public static void CEjMbqt(ZenithParticleBatcher var0, WeatherPreset var1, float var2, long var3, double var5, double var7, double var9) {
      List<SnowDisturbanceTracker.II1Il11l111II11IIl> var11 = SnowDisturbanceTracker.I1lI1l1llll1lllI1IlII1lI1();
      if (!var11.isEmpty()) {
         var0.l11lIlIIll1III1(bfl);
         var0.ll1I1IlIl1ll1lI111I1lIl1I(0.0F);

         for (SnowDisturbanceTracker.II1Il11l111II11IIl var13 : var11) {
            float var14 = (float)(var3 - var13.at()) / 900.0F;
            if (!(var14 < 0.0F) && !(var14 >= 1.0F)) {
               double var15 = var13.x() + 0.5;
               double var17 = var13.z() + 0.5;
               double var19 = var15 - var5;
               double var21 = var17 - var9;
               if (!(var19 * var19 + var21 * var21 > 4096.0)) {
                  float var23 = var14 * 0.9F;
                  double var24 = Math.max(0.02, var13.from() - var13.to());
                  float var26 = (float)Math.sqrt(2.0 * var24 / 15.0);
                  long var27 = 488613995701L ^ Double.doubleToLongBits(var13.x()) ^ Long.rotateLeft(var13.at(), 19);

                  for (int var29 = 0; var29 < 18; var29++) {
                     float var30 = var23 - ZenithParticleBatcher.II1Il11l111II11IIl(var27, var29, 0) * 0.14F;
                     if (!(var30 <= 0.0F)) {
                        double var31 = 7.5 * var30 * var30;
                        double var33 = var13.from() - var31;
                        float var35;
                        if (var33 <= var13.to()) {
                           var33 = var13.to() + 0.015;
                           var35 = Math.max(0.0F, 1.0F - (var30 - var26) / 0.3F);
                        } else {
                           var35 = 1.0F;
                        }

                        if (!(var35 <= 0.02F)) {
                           double var36 = ZenithParticleBatcher.II1Il11l111II11IIl(var27, var29, 1) * Math.PI * 2.0;
                           float var38 = 0.12F + 0.26F * ZenithParticleBatcher.II1Il11l111II11IIl(var27, var29, 2);
                           double var39 = 0.35 + var30 * 1.5;
                           double var41 = var15 + Math.cos(var36) * var38 * var39;
                           double var43 = var17 + Math.sin(var36) * var38 * var39;
                           float var45 = 0.028F + 0.04F * ZenithParticleBatcher.II1Il11l111II11IIl(var27, var29, 3);
                           int var46 = ZenithColor.IIl1IlII1III1IIl1IIl(
                              var1.biU, var35 * (0.55F + 0.35F * ZenithParticleBatcher.II1Il11l111II11IIl(var27, var29, 4)) * Math.clamp(var2, 0.0F, 1.0F)
                           );
                           var0.II1Il11l111II11IIl(var41, var33, var43, 0.0, 1.0, 0.0, var45, var45, 0.5F, 0.5F, 1.0F, 1.0F, var46);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static boolean tBoCMmhM(WeatherCoverGrid var0, int var1, int var2, double var3, float var5, long var6) {
      int var8 = var1 - var0.llIIl11llIlI11lIlIl1();
      int var9 = var2 - var0.IlIlI111I111III11I1Il1I1l1l11I();
      double var10 = var0.l1l11II1IIIllIlll(var8, var9);
      if (var10 != Double.NEGATIVE_INFINITY && !(Math.abs(var10 - var3) > 0.05)) {
         float var12 = SnowDisturbanceTracker.II1Il11l111II11IIl(var1, var2, var10, var6);
         if (var0.lllIl11lIl1l1l1l1(var8, var9)) {
            var12 *= 0.55F;
         }

         if (!var0.ll11II1I1l1(var8, var9)) {
            var12 = 0.0F;
         }

         return var12 < var5 - 0.12F;
      } else {
         return false;
      }
   }

   public static long rFHZ7wxcr(SnowGroundRenderer.II1Il11l111II11IIl var0, int var1, int var2, int var3, WeatherCoverGrid var4) {
      long var5 = 1125899906842597L;
      var5 = var5 * 31L + var1;
      var5 = var5 * 31L + var2;
      var5 = var5 * 31L + var3;
      var5 = var5 * 31L + var4.llIIl11llIlI11lIlIl1();
      var5 = var5 * 31L + var4.IlIlI111I111III11I1Il1I1l1l11I();
      return var5 * 31L + var0.bfA;
   }

   public static long g3HzRSHSTrG(SnowGroundRenderer.II1Il11l111II11IIl var0, int var1) {
      long var2 = 1L;

      for (int var4 = 0; var4 < var1; var4++) {
         var2 = var2 * 31L + Float.floatToRawIntBits(var0.bft[var4]);
         var2 = var2 * 31L + Float.floatToRawIntBits(var0.bfv[var4]);
         var2 = var2 * 31L + var0.apA[var4];
      }

      return var2;
   }

   public static void HhtP6x() {
      bfk.bfq = 0L;
      bfk.bfr = Double.NaN;
      SnowGroundShader.I1l11IlIl1Ill11111I();
   }

   public static boolean EpRNyMVXDW4m(
      SnowGroundRenderer.II1Il11l111II11IIl var0,
      WeatherCoverGrid var1,
      WeatherPreset var2,
      int var3,
      int var4,
      int var5,
      float var6,
      double var7,
      double var9,
      double var11,
      long var13,
      boolean var15
   ) {
      long var16 = eHWqao8QWrEL(var2, var6, var15) * 31L + (var15 ? 1 : 0);
      boolean var18 = var0.bfC
         && var0.bfD == var5
         && var0.bfy == var3
         && var0.bfz == var4
         && var0.bfE == var1.llIIl11llIlI11lIlIl1()
         && var0.bfF == var1.IlIlI111I111III11I1Il1I1l1l11I()
         && var0.bfG == var16
         && var0.bfH == var1
         && var0.bfI == var1.lI111l1l1I1l1()
         && (var15 || var13 - var0.bfJ < 400L);
      if (var18) {
         return false;
      } else {
         long var19 = 0L;
         if (var0 == bfk) {
         }

         OFVvpK(var0, var1, var2, var3, var4, var5, var6);
         xPyPO6bknm(var0, var1, var2, var5, var6, var7, var9, var11, var15);
         int var21 = var0.bfw * var0.bfw;
         System.arraycopy(var0.bfs, 0, var0.bft, 0, var21);
         System.arraycopy(var0.bfu, 0, var0.bfv, 0, var21);
         var0.bfA = g3HzRSHSTrG(var0, var21);
         var0.bfC = true;
         var0.bfD = var5;
         var0.bfE = var1.llIIl11llIlI11lIlIl1();
         var0.bfF = var1.IlIlI111I111III11I1Il1I1l1l11I();
         var0.bfG = var16;
         var0.bfH = var1;
         var0.bfI = var1.lI111l1l1I1l1();
         var0.bfJ = var13;
         return true;
      }
   }

   public static long eHWqao8QWrEL(WeatherPreset var0, float var1, boolean var2) {
      long var3 = Float.floatToIntBits(var1);
      var3 = var3 * 31L + Float.floatToIntBits(var0.biS);
      var3 = var3 * 31L + Float.floatToIntBits(var0.biT);
      if (var2) {
         return var3;
      } else {
         for (int var5 = 0; var5 < 3; var5++) {
            var3 = var3 * 31L + Float.floatToIntBits(var0.bim[var5]);
            var3 = var3 * 31L + Float.floatToIntBits(var0.bin[var5]);
            var3 = var3 * 31L + Float.floatToIntBits(var0.bij[var5]);
            var3 = var3 * 31L + Float.floatToIntBits(var0.bik[var5]);
         }

         return var3;
      }
   }

   public static void OFVvpK(SnowGroundRenderer.II1Il11l111II11IIl var0, WeatherCoverGrid var1, WeatherPreset var2, int var3, int var4, int var5, float var6) {
      var0.bfx = var5 + 2;
      var0.bfy = var3;
      var0.bfz = var4;
      var0.bfw = var0.bfx * 2 + 1;
      int var7 = var0.bfw * var0.bfw;
      if (var0.bfs.length < var7) {
         var0.bfs = new float[var7];
         var0.bft = new float[var7];
         var0.bfu = new float[var7];
         var0.bfv = new float[var7];
         var0.apA = new int[var7];
         var0.bgc = -1;
      }

      int var8 = var0.bfx;
      float[] var9 = var0.bfs;
      LMsubym(var0, var5);
      float[] var10 = var0.bga;
      float var11 = var2.biS;
      float var12 = var2.biT;
      float var13 = (float)Math.sqrt(var11 * var11 + var12 * var12);
      if (var13 < 1.0E-4F) {
         var11 = 0.7071F;
         var12 = 0.7071F;
      } else {
         var11 /= var13;
         var12 /= var13;
      }

      var0.auFmWVs3RriR(var0.bfw, var11, var12);
      YVxRZ8oh(var0, var1, var7, var11, var12);
      float[] var14 = var0.bfK;
      float[] var15 = var0.bfL;
      float[] var16 = var0.bfN;
      float[] var17 = var0.bfu;

      for (int var18 = -var8; var18 <= var8; var18++) {
         int row = (var18 + var8) * var0.bfw + var8;

         for (int var19 = -var8; var19 <= var8; var19++) {
            int var20 = row + var19;
            float var21 = var6 * var10[var20] * var15[var20];
            var9[var20] = var14[var20] * var21;
            var17[var20] = var16[var20] * var21;
         }
      }

      p386Sypbs(var0);
      HZfxyC9S1Zp(var0);
   }

   public static void YVxRZ8oh(SnowGroundRenderer.II1Il11l111II11IIl var0, WeatherCoverGrid var1, int var2, float var3, float var4) {
      int var5 = var0.bfx;
      int var6 = var0.bfw;
      long var7 = (long)Float.floatToIntBits(var3) << 32 ^ Float.floatToIntBits(var4) & 4294967295L;
      int var9 = var0.bfy - var0.bfY;
      int var10 = var0.bfz - var0.bfZ;
      boolean var11 = var0.bfU == var1
         && var0.bfV == var1.lI111l1l1I1l1()
         && var0.bfW == var7
         && var0.bfX == var5
         && var0.bfK.length >= var2
         && var0.bfN.length >= var2
         && Math.abs(var9) < var6
         && Math.abs(var10) < var6;
      if (!var11 || var9 != 0 || var10 != 0) {
         if (var0.bfP.length < var2) {
            var0.bfP = new float[var2];
            var0.bfQ = new float[var2];
            var0.bfR = new float[var2];
            var0.bfS = new float[var2];
            var0.bfT = new float[var2];
         }

         int var12 = Math.round(var3 * 1.0F);
         int var13 = Math.round(var4 * 1.0F);
         int var14 = Math.round(var3 * 2.0F);
         int var15 = Math.round(var4 * 2.0F);

         for (int var16 = -var5; var16 <= var5; var16++) {
            for (int var17 = -var5; var17 <= var5; var17++) {
               int var18 = var0.uAbehqq(var16, var17);
               int var19 = var16 + var9;
               int var20 = var17 + var10;
               if (var11 && var19 >= -var5 && var19 <= var5 && var20 >= -var5 && var20 <= var5) {
                  int var21 = var0.uAbehqq(var19, var20);
                  var0.bfP[var18] = var0.bfK[var21];
                  var0.bfQ[var18] = var0.bfL[var21];
                  var0.bfR[var18] = var0.bfM[var21];
                  var0.bfS[var18] = var0.bfN[var21];
                  var0.bfT[var18] = var0.bfO[var21];
               } else {
                  mtWMl3g(var0, var1, var0.bfy + var16, var0.bfz + var17, var3, var4, var12, var13, var14, var15, var18);
               }
            }
         }

         float[] var22 = var0.bfK;
         var0.bfK = var0.bfP;
         var0.bfP = var22;
         var22 = var0.bfL;
         var0.bfL = var0.bfQ;
         var0.bfQ = var22;
         var22 = var0.bfM;
         var0.bfM = var0.bfR;
         var0.bfR = var22;
         var22 = var0.bfN;
         var0.bfN = var0.bfS;
         var0.bfS = var22;
         var22 = var0.bfO;
         var0.bfO = var0.bfT;
         var0.bfT = var22;
         var0.bfU = var1;
         var0.bfV = var1.lI111l1l1I1l1();
         var0.bfW = var7;
         var0.bfX = var5;
         var0.bfY = var0.bfy;
         var0.bfZ = var0.bfz;
      }
   }

   public static void mtWMl3g(
      SnowGroundRenderer.II1Il11l111II11IIl var0,
      WeatherCoverGrid var1,
      int var2,
      int var3,
      float var4,
      float var5,
      int var6,
      int var7,
      int var8,
      int var9,
      int var10
   ) {
      int var11 = var0.dRaeQOzHDEd(var2, var3);
      float var12;
      if (var0.bgf[var11] == var2 && var0.bgg[var11] == var3) {
         var12 = var0.bgh[var11];
      } else {
         float var13 = var2 * var4 + var3 * var5;
         float var14 = -var2 * var5 + var3 * var4;
         float var15 = Jmzg33(var13 * 0.24F, var14 * 0.58F) * 0.68F + Jmzg33(var13 * 0.24F * 3.1F + 11.3F, var14 * 0.58F * 2.4F + 4.1F) * 0.32F;
         float var16 = Jmzg33(var13 * 0.9F + 31.1F, var14 * 2.2F + 7.7F);
         var12 = 0.147F * var15 + 0.054F * var16;
         var0.bgf[var11] = var2;
         var0.bgg[var11] = var3;
         var0.bgh[var11] = var12;
      }

      float var17 = ehtqqWun(var1, var2, var3);
      float var18 = 0.35F + 0.65F * var17;
      var0.bfP[var10] = 0.167F + var12 * var18;
      double var19 = sOfwFEK(var1, var2, var3);
      var0.bfT[var10] = var19 == Double.NEGATIVE_INFINITY ? Float.NEGATIVE_INFINITY : (float)var19;
      var0.bfS[var10] = var19 == Double.NEGATIVE_INFINITY ? 0.0F : 0.585F * kzfkcMYg(var1, var2, var3, var19, var6, var7, var8, var9);
      var0.bfQ[var10] = dxbKEI(var1, var2, var3) * (1.0F - TFGsmiImr(var1, var2, var3));
      var0.bfR[var10] = var17;
   }

   public static void LMsubym(SnowGroundRenderer.II1Il11l111II11IIl var0, int var1) {
      int var2 = var0.bfx;
      int var3 = var0.bfw * var0.bfw;
      if (var0.bgc != var1 || var0.bga.length < var3) {
         if (var0.bga.length < var3) {
            var0.bga = new float[var3];
            var0.bgb = new float[var3];
         }

         for (int var4 = -var2; var4 <= var2; var4++) {
            for (int var5 = -var2; var5 <= var2; var5++) {
               float var6 = (float)Math.sqrt(var4 * var4 + var5 * var5);
               int var7 = var0.uAbehqq(var4, var5);
               var0.bga[var7] = 1.0F - KyrFDC9(var2 - 9.0F, var2 - 2.0F, var6);
               var0.bgb[var7] = 1.0F - KyrFDC9(var1 - 8.0F, var1, var6);
            }
         }

         var0.bgc = var1;
      }
   }

   public static void p386Sypbs(SnowGroundRenderer.II1Il11l111II11IIl var0) {
      int var1 = var0.bfx - 1;
      int w = var0.bfw;
      int len = w * w;
      float[] var2 = var0.bfs;
      float[] var3 = var0.bft;

      for (int var4 = 0; var4 < 2; var4++) {
         System.arraycopy(var2, 0, var3, 0, len);

         for (int var5 = -var1; var5 <= var1; var5++) {
            int row = (var5 + var0.bfx) * w + var0.bfx;

            for (int var6 = -var1; var6 <= var1; var6++) {
               int idx = row + var6;
               float var7 = var3[idx - w] + var3[idx + w] + var3[idx - 1] + var3[idx + 1];
               var2[idx] = var3[idx] * 0.42F + var7 * 0.14500001F;
            }
         }
      }
   }

   public static void HZfxyC9S1Zp(SnowGroundRenderer.II1Il11l111II11IIl var0) {
      int var1 = var0.bfx - 1;
      int w = var0.bfw;
      float[] var2 = var0.bfu;
      float[] var3 = var0.bfv;
      float[] var4 = var0.bfO;
      int var5 = w * w;

      for (int var6 = 0; var6 < 2; var6++) {
         System.arraycopy(var2, 0, var3, 0, var5);

         for (int var7 = -var1; var7 <= var1; var7++) {
            int row = (var7 + var0.bfx) * w + var0.bfx;

            for (int var8 = -var1; var8 <= var1; var8++) {
               int var9 = row + var8;
               float var10 = var3[var9];
               float var11 = var4[var9];
               float var12 = (Math.abs(var4[var9 - w] - var11) < 0.05 ? var3[var9 - w] : var10)
                  + (Math.abs(var4[var9 + w] - var11) < 0.05 ? var3[var9 + w] : var10)
                  + (Math.abs(var4[var9 - 1] - var11) < 0.05 ? var3[var9 - 1] : var10)
                  + (Math.abs(var4[var9 + 1] - var11) < 0.05 ? var3[var9 + 1] : var10);
               var2[var9] = var10 * 0.42F + var12 * 0.14500001F;
            }
         }
      }
   }

   public static void xPyPO6bknm(
      SnowGroundRenderer.II1Il11l111II11IIl var0,
      WeatherCoverGrid var1,
      WeatherPreset var2,
      int var3,
      float var4,
      double var5,
      double var7,
      double var9,
      boolean var11
   ) {
      float[] var12 = var0.bfs;
      float[] var13 = var0.bfu;
      int var14 = var0.bfy;
      int var15 = var0.bfz;
      float var16 = QKcZpjeoLZGi(var2.bim);
      float var17 = var2.bim[0] / var16;
      float var18 = var2.bim[1] / var16;
      float var19 = var2.bim[2] / var16;
      float var20 = (var2.bij[0] + var2.bik[0]) * 0.5F + 0.16F;
      float var21 = (var2.bij[1] + var2.bik[1]) * 0.5F + 0.16F;
      float var22 = (var2.bij[2] + var2.bik[2]) * 0.5F + 0.17F;
      float[] var23 = var0.bfM;
      float[] var24 = var0.bgb;
      int var25 = var0.bfx - 1;
      int w = var0.bfw;
      int bfx = var0.bfx;
      int[] outColors = var0.apA;

      for (int var26 = -var25; var26 <= var25; var26++) {
         int row = (var26 + bfx) * w + bfx;
         int wx = var14 + var26;

         for (int var27 = -var25; var27 <= var25; var27++) {
            int var28 = row + var27;
            int wz = var15 + var27;
            float var33 = var12[var28] + var13[var28];
            float var34 = var23[var28];
            float var36 = bGZKtnBmfLS(wx - 401, wz + 257);
            float var37 = R1URXMWFLj(var1, wx, wz);
            if (var11) {
               float var29 = var12[var28 - w] + var13[var28 - w];
               float var30 = var12[var28 + w] + var13[var28 + w];
               float var31 = var12[var28 - 1] + var13[var28 - 1];
               float var32 = var12[var28 + 1] + var13[var28 + 1];
               float var35 = (var29 + var30 + var32 + var31) * 0.25F - var33;
               var34 *= Math.clamp(1.0F - var35 * 1.6F, 0.8F, 1.12F);
               outColors[var28] = fKr7XHp7(JHN9hHHs6ES(var33, var34, var36), var37);
            } else {
               float var29 = var12[var28 - w] + var13[var28 - w];
               float var30 = var12[var28 + w] + var13[var28 + w];
               float var31 = var12[var28 - 1] + var13[var28 - 1];
               float var32 = var12[var28 + 1] + var13[var28 + 1];
               float var35 = (var29 + var30 + var32 + var31) * 0.25F - var33;
               var34 *= Math.clamp(1.0F - var35 * 1.6F, 0.8F, 1.12F);
               float var38 = var24[var28];
               float var39 = (var29 - var30) * 2.75F;
               float var40 = (var31 - var32) * 2.75F;
               float var41 = (float)Math.sqrt(var39 * var39 + 1.0F + var40 * var40);
               var39 /= var41;
               float var42 = 1.0F / var41;
               var40 /= var41;
               float var43 = xaJXqIh0Qfgx(var1, wx, wz, var39, var42, var40, var17, var18, var19, var5, var7, var9);
               outColors[var28] = bgCow8u(
                  chCyYgg(var39, var42, var40, var33, var34, var4 * var38, var43, var36, var20, var21, var22, var2, var17, var18, var19, false),
                  var37,
                  var2.biO
               );
            }
         }
      }
   }

   public static float xaJXqIh0Qfgx(
      WeatherCoverGrid var0,
      int var1,
      int var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      double var9,
      double var11,
      double var13
   ) {
      float var15 = bGZKtnBmfLS(var1 + 977, var2 - 613);
      if (var15 > 0.1F) {
         return 0.0F;
      } else {
         double var16 = EiZKRhUDJB5A(var0, var1, var2);
         if (var16 == Double.NEGATIVE_INFINITY) {
            return 0.0F;
         } else {
            float var18 = (float)(var9 - var1);
            float var19 = (float)(var11 - var16);
            float var20 = (float)(var13 - var2);
            float var21 = (float)Math.sqrt(var18 * var18 + var19 * var19 + var20 * var20);
            if (var21 < 0.001F) {
               return 0.0F;
            } else {
               var18 /= var21;
               var19 /= var21;
               var20 /= var21;
               float var22 = var18 + var6;
               float var23 = var19 + var7;
               float var24 = var20 + var8;
               float var25 = (float)Math.sqrt(var22 * var22 + var23 * var23 + var24 * var24);
               if (var25 < 0.001F) {
                  return 0.0F;
               } else {
                  float var26 = (var3 * var22 + var4 * var23 + var5 * var24) / var25;
                  if (var26 <= 0.88F) {
                     return 0.0F;
                  } else {
                     float var27 = Math.clamp(var7 * 3.0F, 0.0F, 1.0F);
                     double p2 = var26 * var26;
                     double p4 = p2 * p2;
                     double p8 = p4 * p4;
                     double p16 = p8 * p8;
                     double p32 = p16 * p16;
                     double p64 = p32 * p32;
                     return (float)(p64 * p16 * p8 * p2) * var27 * 0.95F;
                  }
               }
            }
         }
      }
   }

   public static float TFGsmiImr(WeatherCoverGrid var0, int var1, int var2) {
      float var3 = 0.0F;

      for (int var4 = -1; var4 <= 0; var4++) {
         for (int var5 = -1; var5 <= 0; var5++) {
            var3 = Math.max(var3, var0.lII1llllIIIl111IllIlI(var1 + var4 - var0.llIIl11llIlI11lIlIl1(), var2 + var5 - var0.IlIlI111I111III11I1Il1I1l1l11I()));
         }
      }

      return var3;
   }

   public static float R1URXMWFLj(WeatherCoverGrid var0, int var1, int var2) {
      int var3 = 0;

      for (int var4 = -1; var4 <= 0; var4++) {
         for (int var5 = -1; var5 <= 0; var5++) {
            var3 = Math.max(var3, var0.lIllI1IlIlIlII1I1(var1 + var4 - var0.llIIl11llIlI11lIlIl1(), var2 + var5 - var0.IlIlI111I111III11I1Il1I1l1l11I()));
         }
      }

      float var6 = var3 / 15.0F;
      return var6 * var6;
   }

   public static int fKr7XHp7(int var0, float var1) {
      int var2 = 255 - Math.clamp((long)Math.round(var1 * 127.0F), 0, 127);
      return var0 & 16777215 | var2 << 24;
   }

   public static int bgCow8u(int var0, float var1, float var2) {
      float var3 = var1 * (1.0F - Math.clamp(var2, 0.0F, 1.0F) * 0.85F);
      if (var3 <= 0.002F) {
         return var0;
      } else {
         int var4 = Math.min(255, (var0 >> 16 & 0xFF) + Math.round(255.0F * var3 * 0.85F));
         int var5 = Math.min(255, (var0 >> 8 & 0xFF) + Math.round(255.0F * var3 * 0.6F));
         int var6 = Math.min(255, (var0 & 0xFF) + Math.round(255.0F * var3 * 0.36F));
         return var0 & 0xFF000000 | var4 << 16 | var5 << 8 | var6;
      }
   }

   public static long bjY1Giq(WeatherCoverGrid var0, int var1) {
      double var2 = bfo[var1 * 3];
      double var4 = bfo[var1 * 3 + 1];
      double var6 = bfo[var1 * 3 + 2];
      int var8 = (int)Math.floor(var2);
      int var9 = (int)Math.floor(var6);
      double var10 = var0.l1l11II1IIIllIlll(var8 - var0.llIIl11llIlI11lIlIl1(), var9 - var0.IlIlI111I111III11I1Il1I1l1l11I());
      return var10 != Double.NEGATIVE_INFINITY && !(var4 < var10 - 0.3) && !(var4 > var10 + 1.2) ? (long)var8 << 32 | var9 & 4294967295L : Long.MIN_VALUE;
   }

   public static long Ud53ZK(WeatherCoverGrid var0) {
      long var1 = 17L;

      for (int var3 = 0; var3 < bfp; var3++) {
         long var4 = bjY1Giq(var0, var3);
         if (var4 != Long.MIN_VALUE) {
            var1 = var1 * 31L + var4;
         }
      }

      return var1;
   }

   public static void Cpm6Fp0xPZ(SnowGroundRenderer.II1Il11l111II11IIl var0, WeatherCoverGrid var1) {
      float[] var2 = var0.bft;

      for (int var3 = 0; var3 < bfp; var3++) {
         long var4 = bjY1Giq(var1, var3);
         if (var4 != Long.MIN_VALUE) {
            int var6 = (int)(var4 >> 32);
            int var7 = (int)var4;

            for (int var8 = 0; var8 <= 1; var8++) {
               for (int var9 = 0; var9 <= 1; var9++) {
                  int var10 = var0.NKzLvTRsgER(var6 + var8, var7 + var9);
                  if (var10 >= 0) {
                     var2[var10] = Math.min(var2[var10], 0.015F);
                     var0.bfv[var10] = 0.0F;
                  }
               }
            }
         }
      }
   }

   public static float dxbKEI(WeatherCoverGrid var0, int var1, int var2) {
      int var3 = 0;
      double var4 = Double.NEGATIVE_INFINITY;
      int var6 = 0;
      int var7 = 0;

      for (int var8 = -1; var8 <= 0; var8++) {
         for (int var9 = -1; var9 <= 0; var9++) {
            int var10 = var1 + var8 - var0.llIIl11llIlI11lIlIl1();
            int var11 = var2 + var9 - var0.IlIlI111I111III11I1Il1I1l1l11I();
            double var12 = var0.l1l11II1IIIllIlll(var10, var11);
            if (var12 != Double.NEGATIVE_INFINITY && var0.ll11II1I1l1(var10, var11)) {
               var3++;
               if (var4 == Double.NEGATIVE_INFINITY) {
                  var4 = var12;
                  var6 = 1;
               } else if (Math.abs(var12 - var4) < 0.05) {
                  var6++;
               }

               var7 = Math.max(var7, var6);
            }
         }
      }

      return var3 == 0 ? 0.0F : 0.8F + 0.2F * (var7 / 4.0F);
   }

   public static float kzfkcMYg(WeatherCoverGrid var0, int var1, int var2, double var3, int var5, int var6, int var7, int var8) {
      float var9 = 0.0F;

      for (int var10 = 1; var10 <= 2; var10++) {
         int var11 = var10 == 1 ? var5 : var7;
         int var12 = var10 == 1 ? var6 : var8;
         if (var11 != 0 || var12 != 0) {
            double var13 = PvSZ8ur(var0, var1, var2, var11, var12);
            if (var13 != Double.NEGATIVE_INFINITY) {
               float var15 = (float)(var13 - var3);
               if (!(var15 < 0.5F)) {
                  var9 = Math.max(var9, Math.min(1.0F, var15 / 2.0F) / var10);
               }
            }
         }
      }

      return var9;
   }

   public static double PvSZ8ur(WeatherCoverGrid var0, int var1, int var2, int var3, int var4) {
      int var5 = var3 > 0 ? var1 - var3 : (var3 < 0 ? var1 - 1 - var3 : var1 - 1);
      int var6 = var3 == 0 ? var1 : var5;
      int var7 = var4 > 0 ? var2 - var4 : (var4 < 0 ? var2 - 1 - var4 : var2 - 1);
      int var8 = var4 == 0 ? var2 : var7;
      double var9 = EiZKRhUDJB5A(var0, var5, var7);
      if (var6 != var5) {
         var9 = Math.max(var9, EiZKRhUDJB5A(var0, var6, var7));
      }

      if (var8 != var7) {
         var9 = Math.max(var9, EiZKRhUDJB5A(var0, var5, var8));
         if (var6 != var5) {
            var9 = Math.max(var9, EiZKRhUDJB5A(var0, var6, var8));
         }
      }

      return var9;
   }

   public static double sOfwFEK(WeatherCoverGrid var0, int var1, int var2) {
      double var3 = Double.POSITIVE_INFINITY;

      for (int var5 = -1; var5 <= 0; var5++) {
         for (int var6 = -1; var6 <= 0; var6++) {
            int var7 = var1 + var5 - var0.llIIl11llIlI11lIlIl1();
            int var8 = var2 + var6 - var0.IlIlI111I111III11I1Il1I1l1l11I();
            double var9 = var0.l1l11II1IIIllIlll(var7, var8);
            if (var9 != Double.NEGATIVE_INFINITY && var0.ll11II1I1l1(var7, var8)) {
               var3 = Math.min(var3, var9);
            }
         }
      }

      return var3 == Double.POSITIVE_INFINITY ? Double.NEGATIVE_INFINITY : var3;
   }

   public static double EiZKRhUDJB5A(WeatherCoverGrid var0, int var1, int var2) {
      return var0.l1l11II1IIIllIlll(var1 - var0.llIIl11llIlI11lIlIl1(), var2 - var0.IlIlI111I111III11I1Il1I1l1l11I());
   }

   public static float ehtqqWun(WeatherCoverGrid var0, int var1, int var2) {
      double var3 = EiZKRhUDJB5A(var0, var1, var2);
      if (var3 == Double.NEGATIVE_INFINITY) {
         return 1.0F;
      } else {
         float var5 = 0.0F;

         for (int var6 = -1; var6 <= 1; var6++) {
            for (int var7 = -1; var7 <= 1; var7++) {
               if (var6 != 0 || var7 != 0) {
                  double var8 = EiZKRhUDJB5A(var0, var1 + var6, var2 + var7);
                  if (var8 != Double.NEGATIVE_INFINITY) {
                     float var10 = (float)(var8 - var3);
                     if (var10 >= 0.5F) {
                        var5 += Math.min(1.0F, var10 / 3.0F);
                     }
                  }
               }
            }
         }

         return 1.0F - Math.min(0.42F, var5 * 0.14F);
      }
   }

   public static void XBgcPKEHli(
      ZenithParticleBatcher var0,
      boolean var1,
      WeatherCoverGrid var2,
      int var3,
      int var4,
      double var5,
      double var7,
      int var9,
      int var10,
      int var11,
      int var12,
      float var13,
      float var14,
      float var15,
      long var16
   ) {
      if (!(var13 + var14 <= 0.008F)) {
         int var18 = var3 + var9 - var2.llIIl11llIlI11lIlIl1();
         int var19 = var4 + var10 - var2.IlIlI111I111III11I1Il1I1l1l11I();
         double var20 = var2.l1l11II1IIIllIlll(var18, var19);
         boolean var22 = var20 == Double.NEGATIVE_INFINITY
            || !var2.ll11II1I1l1(var18, var19)
            || var20 < var5 - 0.05
            || tBoCMmhM(var2, var3 + var9, var4 + var10, var5, var15, var16);
         if (var22) {
            double var23;
            double var25;
            double var27;
            double var29;
            if (var10 == -1) {
               var23 = var3;
               var25 = var4;
               var27 = var3 + 1;
               var29 = var4;
            } else if (var9 == 1) {
               var23 = var3 + 1;
               var25 = var4;
               var27 = var3 + 1;
               var29 = var4 + 1;
            } else if (var10 == 1) {
               var23 = var3 + 1;
               var25 = var4 + 1;
               var27 = var3;
               var29 = var4 + 1;
            } else {
               var23 = var3;
               var25 = var4 + 1;
               var27 = var3;
               var29 = var4;
            }

            float var31 = var1 ? 0.74F : 0.8F;
            int var32 = VPZ1jJC(W6YVJxCOJSn(var11, var31));
            int var33 = VPZ1jJC(W6YVJxCOJSn(var12, var31));
            double var34 = var7 - 0.01;
            double var36 = var9 * 0.004;
            double var38 = var10 * 0.004;
            XhNtHNRYD(
               var0,
               var1,
               var23 + var36,
               var7 + var13,
               var25 + var38,
               var27 + var36,
               var7 + var14,
               var29 + var38,
               var27 + var36,
               var34,
               var29 + var38,
               var23 + var36,
               var34,
               var25 + var38,
               var32,
               var33,
               var33,
               var32
            );
         }
      }
   }

   public static int chCyYgg(
      float var0,
      float var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      WeatherPreset var11,
      float var12,
      float var13,
      float var14,
      boolean var15
   ) {
      float var16 = (0.66F + 0.34F * Math.max(0.0F, var1)) * var4;
      float var17 = Math.max(0.0F, (var0 * var12 + var1 * var13 + var2 * var14 + 0.38F) / 1.38F);
      float var18 = 0.965F + 0.07F * var7;
      float var19 = Math.clamp(var17 * var4, 0.0F, 1.0F);
      float var20 = bfa[0] + (1.0F - bfa[0]) * var19;
      float var21 = bfa[1] + (1.0F - bfa[1]) * var19;
      float var22 = bfa[2] + (1.0F - bfa[2]) * var19;
      float var23;
      float var24;
      float var25;
      if (var15) {
         var23 = bfi[0] * var18 * var4;
         var24 = bfi[1] * var18 * var4;
         var25 = bfi[2] * var18 * var4;
      } else {
         var23 = bfi[0] * var18 * var20 * (var8 * var16 + var11.bin[0] * var17 * 0.46F);
         var24 = bfi[1] * var18 * var21 * (var9 * var16 + var11.bin[1] * var17 * 0.46F);
         var25 = bfi[2] * var18 * var22 * (var10 * var16 + var11.bin[2] * var17 * 0.46F);
      }

      if (!var15) {
         float specBase = Math.max(0.0F, var1 * 0.5F + var17 * 0.5F);
         if (specBase > 0.55F) {
            float s2 = specBase * specBase;
            float s4 = s2 * s2;
            float s8 = s4 * s4;
            float var26 = s8 * s4 * s2 * 0.16F;
            var23 += var11.bin[0] * var26;
            var24 += var11.bin[1] * var26;
            var25 += var11.bin[2] * var26;
         }
      }

      float var30 = Math.clamp(var3 / 0.16F, 0.0F, 1.0F);
      var23 *= bfj[0] + (1.0F - bfj[0]) * var30;
      var24 *= bfj[1] + (1.0F - bfj[1]) * var30;
      var25 *= bfj[2] + (1.0F - bfj[2]) * var30;
      if (var6 > 0.0F && !var15) {
         var23 += var11.bin[0] * var6;
         var24 += var11.bin[1] * var6;
         var25 += var11.bin[2] * var6;
      }

      return 0xFF000000 | El8ueLWo(var23 * 255.0F) << 16 | El8ueLWo(var24 * 255.0F) << 8 | El8ueLWo(var25 * 255.0F);
   }

   public static int JHN9hHHs6ES(float var0, float var1, float var2) {
      float var3 = 0.965F + 0.07F * var2;
      float var4 = bfi[0] * var3 * var1;
      float var5 = bfi[1] * var3 * var1;
      float var6 = bfi[2] * var3 * var1;
      float var7 = Math.clamp(var0 / 0.16F, 0.0F, 1.0F);
      var4 *= bfj[0] + (1.0F - bfj[0]) * var7;
      var5 *= bfj[1] + (1.0F - bfj[1]) * var7;
      var6 *= bfj[2] + (1.0F - bfj[2]) * var7;
      return 0xFF000000 | El8ueLWo(var4 * 255.0F) << 16 | El8ueLWo(var5 * 255.0F) << 8 | El8ueLWo(var6 * 255.0F);
   }

   public static void XhNtHNRYD(
      ZenithParticleBatcher var0,
      boolean var1,
      double var2,
      double var4,
      double var6,
      double var8,
      double var10,
      double var12,
      double var14,
      double var16,
      double var18,
      double var20,
      double var22,
      double var24,
      int var26,
      int var27,
      int var28,
      int var29
   ) {
      if (var1) {
         SnowGroundShader.l1I1IlllIlI(var2, var4, var6, var8, var10, var12, var14, var16, var18, var20, var22, var24, var26, var27, var28, var29);
      } else {
         var0.II1Il11l111II11IIl(var2, var4, var6, var8, var10, var12, var14, var16, var18, var20, var22, var24, var26, var27, var28, var29);
      }
   }

   public static int VPZ1jJC(int var0) {
      int var1 = Math.min(var0 >>> 24 & 0xFF, 254);
      return var0 & 16777215 | var1 << 24;
   }

   public static int W6YVJxCOJSn(int var0, float var1) {
      int var2 = var0 >>> 24 & 0xFF;
      int var3 = (int)((var0 >> 16 & 0xFF) * var1);
      int var4 = (int)((var0 >> 8 & 0xFF) * var1);
      int var5 = (int)((var0 & 0xFF) * var1);
      return var2 << 24 | var3 << 16 | var4 << 8 | var5;
   }

   public static float Jmzg33(float var0, float var1) {
      int var2 = (int)Math.floor(var0);
      int var3 = (int)Math.floor(var1);
      float var4 = var0 - var2;
      float var5 = var1 - var3;
      var4 = var4 * var4 * (3.0F - 2.0F * var4);
      var5 = var5 * var5 * (3.0F - 2.0F * var5);
      float var6 = bGZKtnBmfLS(var2, var3);
      float var7 = bGZKtnBmfLS(var2 + 1, var3);
      float var8 = bGZKtnBmfLS(var2, var3 + 1);
      float var9 = bGZKtnBmfLS(var2 + 1, var3 + 1);
      return (var6 * (1.0F - var4) + var7 * var4) * (1.0F - var5) + (var8 * (1.0F - var4) + var9 * var4) * var5;
   }

   public static float bGZKtnBmfLS(int var0, int var1) {
      return ZenithParticleBatcher.II1Il11l111II11IIl(488613995701L ^ var0 * -7046029254386353131L, var1, 3);
   }

   public static int El8ueLWo(float var0) {
      return Math.clamp((long)((int)(var0 + 0.5F)), 0, 255);
   }

   public static float KyrFDC9(float var0, float var1, float var2) {
      float var3 = Math.clamp((var2 - var0) / Math.max(var1 - var0, 1.0E-4F), 0.0F, 1.0F);
      return var3 * var3 * (3.0F - 2.0F * var3);
   }

   public static float QKcZpjeoLZGi(float[] var0) {
      float var1 = (float)Math.sqrt(var0[0] * var0[0] + var0[1] * var0[1] + var0[2] * var0[2]);
      return var1 < 1.0E-5F ? 1.0F : var1;
   }

   @Environment(EnvType.CLIENT)
   public static final class II1Il11l111II11IIl {
      public long bfq;
      public double bfr = Double.NaN;
      public float[] bfs = new float[0];
      public float[] bft = new float[0];
      public float[] bfu = new float[0];
      public float[] bfv = new float[0];
      public int[] apA = new int[0];
      public int bfw;
      public int bfx;
      public int bfy;
      public int bfz;
      public long bfA;
      public long bfB;
      public boolean bfC;
      public int bfD = -1;
      public int bfE = Integer.MIN_VALUE;
      public int bfF = Integer.MIN_VALUE;
      public long bfG;
      public WeatherCoverGrid bfH;
      public long bfI = Long.MIN_VALUE;
      public long bfJ;
      public float[] bfK = new float[0];
      public float[] bfL = new float[0];
      public float[] bfM = new float[0];
      public float[] bfN = new float[0];
      public float[] bfO = new float[0];
      public float[] bfP = new float[0];
      public float[] bfQ = new float[0];
      public float[] bfR = new float[0];
      public float[] bfS = new float[0];
      public float[] bfT = new float[0];
      public WeatherCoverGrid bfU;
      public long bfV = Long.MIN_VALUE;
      public long bfW;
      public int bfX = -1;
      public int bfY;
      public int bfZ;
      public float[] bga = new float[0];
      public float[] bgb = new float[0];
      public int bgc = -1;
      public int bgd;
      public int bge = -1;
      public int[] bgf = new int[0];
      public int[] bgg = new int[0];
      public float[] bgh = new float[0];
      public int bgi;
      public int bgj;

      public int NKzLvTRsgER(int var1, int var2) {
         int var3 = var1 - this.bfy;
         int var4 = var2 - this.bfz;
         return var3 >= -this.bfx && var3 <= this.bfx && var4 >= -this.bfx && var4 <= this.bfx ? this.uAbehqq(var3, var4) : -1;
      }

      public int uAbehqq(int var1, int var2) {
         return (var1 + this.bfx) * this.bfw + var2 + this.bfx;
      }

      public void auFmWVs3RriR(int var1, float var2, float var3) {
         int var4 = Float.floatToRawIntBits(var2);
         int var5 = Float.floatToRawIntBits(var3);
         if (this.bge + 1 < var1) {
            int var6 = 1;

            while (1 << var6 < var1) {
               var6++;
            }

            this.bgd = var6;
            this.bge = (1 << var6) - 1;
            int var7 = 1 << var6 * 2;
            this.bgf = new int[var7];
            this.bgg = new int[var7];
            this.bgh = new float[var7];
            Arrays.fill(this.bgf, Integer.MIN_VALUE);
         } else if (var4 != this.bgi || var5 != this.bgj) {
            Arrays.fill(this.bgf, Integer.MIN_VALUE);
         }

         this.bgi = var4;
         this.bgj = var5;
      }

      public int dRaeQOzHDEd(int var1, int var2) {
         return (var1 & this.bge) << this.bgd | var2 & this.bge;
      }
   }
}
