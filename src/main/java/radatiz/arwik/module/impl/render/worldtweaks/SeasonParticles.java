package radatiz.arwik.module.impl.render.worldtweaks;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import radatiz.arwik.utils.render.zenith.ZenithColor;
import radatiz.arwik.utils.render.zenith.ZenithParticleBatcher;

@Environment(EnvType.CLIENT)
public final class SeasonParticles {
   public static final Identifier aZZ = Identifier.of("zenith", "visuals/weather/leaves.png");
   public static final Identifier baa = Identifier.of("zenith", "visuals/weather/flake.png");
   public static final float bab = 0.5F;
   public static final int bac = 3;
   public static final int bad = 22;
   public static final int bae = 22;
   public static final int baf = 2;
   public static final long bag = 25406011921L;
   public static WeatherCoverGrid bah;
   public static long bai = Long.MIN_VALUE;
   public static int baj = Integer.MIN_VALUE;
   public static int bak = Integer.MIN_VALUE;
   public static int bal;
   public static int bam;
   public static float[] ban = new float[0];
   public static byte[] bao = new byte[0];
   public static boolean cachedHasFall;
   public static boolean cachedHasGround;
   public static float[] rowMinBuf = new float[0];
   public static float[] cellNonLeafBuf = new float[0];

   public static void II1Il11l111II11IIl(
      ZenithParticleBatcher var0, WeatherCoverGrid var1, WeatherPreset var2, Season var3, float var4, double var5, double var7, double var9, double var11
   ) {
      WorldSeasons var13 = WorldSeasons.INSTANCE;
      if (var3 != null && !(var4 <= 0.01F) && var1 != null) {
         float var14 = var13.getDensity();
         float var15 = uBuIsV(var2.biO);
         boolean groundEnabled = var3 == Season.AUTUMN && var13.isGroundEnabled();
         boolean fallEnabled = (var3 == Season.AUTUMN || var3 == Season.SPRING) && var13.isFallEnabled();
         if (groundEnabled || fallEnabled) {
            VzepQpA(var1, var7, var11, fallEnabled, groundEnabled);
         }

         var0.ll1I1IlIl1ll1lI111I1lIl1I(0.0F);
         var0.l11lIlIIll1III1(aZZ);
         if (var3 == Season.AUTUMN) {
            if (groundEnabled) {
               neBYz6(var0, var1, var3, var4, var15, var7, var9, var11, var14);
            }

            if (fallEnabled) {
               FEjSAi(var0, var1, var2, var3, var4, var15, var5, var7, var9, var11, var14, false);
            }
         } else if (var3 == Season.SPRING && fallEnabled) {
            FEjSAi(var0, var1, var2, var3, var4, var15, var5, var7, var9, var11, var14 * 0.8F, true);
         }

         var0.l11lIlIIll1III1(baa);
         boolean var16 = var2.biO > 0.45F;
         if (var13.isPollenEnabled() && var16 && var2.biP == 0 && (var3 == Season.SPRING || var3 == Season.SUMMER)) {
            CdgoCRWiZ6h(var0, var2, var3, var4 * USWvWTJztUy5(0.45F, 0.75F, var2.biO), var5, var7, var9, var11, var14);
         }

         if (var13.isFirefliesEnabled() && var3 == Season.SUMMER && var2.biP == 0) {
            float var17 = 1.0F - USWvWTJztUy5(0.22F, 0.42F, var2.biO);
            if (var17 > 0.01F) {
               iNFKtv(var0, var1, var4 * var17, var5, var7, var9, var11, var14);
            }
         }

         var0.ll1I1IlIl1ll1lI111I1lIl1I(0.0F);
      }
   }

   public static void VzepQpA(WeatherCoverGrid var0, double var1, double var3, boolean needFall, boolean needGround) {
      int var5 = (int)Math.floor(var1);
      int var6 = (int)Math.floor(var3);
      long ver = var0.lI111l1l1I1l1();
      boolean gridMovedOrChanged = var0 != bah || ver != bai || var5 != baj || var6 != bak;
      if (gridMovedOrChanged || needFall && !cachedHasFall || needGround && !cachedHasGround) {
         if (gridMovedOrChanged) {
            bah = var0;
            bai = ver;
            baj = var5;
            bak = var6;
            cachedHasFall = false;
            cachedHasGround = false;
         }

         int var7 = Math.min(Math.max(22, 22) + 2 + 1, var0.I1IlIlII1lI1lI11lIl1IIIII());
         bal = var7;
         bam = var7 * 2 + 1;
         int var8 = bam * bam;
         if (ban.length < var8) {
            ban = new float[var8];
            bao = new byte[var8];
         }

         boolean buildFall = needFall && !cachedHasFall;
         boolean buildGround = needGround && !cachedHasGround;
         int gridOriginX = var0.llIIl11llIlI11lIlIl1();
         int gridOriginZ = var0.IlIlI111I111III11I1Il1I1l1l11I();
         int gridRad = var0.I1IlIlII1lI1lI11lIl1IIIII();
         int gridStride = var0.stride();
         double[] gridHeights = var0.rawHeights();
         boolean[] gridCanopy = var0.rawCanopy();
         if (buildFall) {
            int ext = var7 + 3;
            int extSide = ext * 2 + 1;
            int extLen = extSide * extSide;
            if (cellNonLeafBuf.length < extLen) {
               cellNonLeafBuf = new float[extLen];
               rowMinBuf = new float[bam * extSide];
            }

            for (int ex = -ext; ex <= ext; ex++) {
               int gx = var5 + ex - gridOriginX;
               int dstRow = (ex + ext) * extSide + ext;
               if (gx >= -gridRad && gx <= gridRad) {
                  int srcRow = (gx + gridRad) * gridStride + gridRad;

                  for (int ez = -ext; ez <= ext; ez++) {
                     int gz = var6 + ez - gridOriginZ;
                     if (gz >= -gridRad && gz <= gridRad) {
                        int gIdx = srcRow + gz;
                        double h = gridHeights[gIdx];
                        cellNonLeafBuf[dstRow + ez] = h != Double.NEGATIVE_INFINITY && !gridCanopy[gIdx] ? (float)h : Float.NaN;
                     } else {
                        cellNonLeafBuf[dstRow + ez] = Float.NaN;
                     }
                  }
               } else {
                  Arrays.fill(cellNonLeafBuf, dstRow - ext, dstRow - ext + extSide, Float.NaN);
               }
            }

            for (int exx = -ext; exx <= ext; exx++) {
               int srcRow = (exx + ext) * extSide + ext;
               int outRow = (exx + ext) * bam + var7;

               for (int z = -var7; z <= var7; z++) {
                  float m = Float.NaN;

                  for (int dz = -3; dz <= 3; dz++) {
                     float v = cellNonLeafBuf[srcRow + z + dz];
                     if (!Float.isNaN(v) && (Float.isNaN(m) || v < m)) {
                        m = v;
                     }
                  }

                  rowMinBuf[outRow + z] = m;
               }
            }
         }

         if (buildGround) {
            Arrays.fill(bao, 0, var8, (byte)127);
         }

         for (int var9 = -var7; var9 <= var7; var9++) {
            int gx = var5 + var9 - gridOriginX;
            if (gx >= -gridRad && gx <= gridRad) {
               int gRow = (gx + gridRad) * gridStride + gridRad;
               int pRow = (var9 + var7) * bam + var7;

               for (int var10 = -var7; var10 <= var7; var10++) {
                  int var11 = pRow + var10;
                  if (buildFall) {
                     ban[var11] = Float.NaN;
                  }

                  int gz = var6 + var10 - gridOriginZ;
                  if (gz >= -gridRad && gz <= gridRad) {
                     int gIdx = gRow + gz;
                     if (gridHeights[gIdx] != Double.NEGATIVE_INFINITY && gridCanopy[gIdx]) {
                        if (buildFall) {
                           float var12 = Float.NaN;
                           int baseRow = (var9 + var7 + 3) * bam + var7 + var10;

                           for (int dx = -3; dx <= 3; dx++) {
                              float v = rowMinBuf[baseRow + dx * bam];
                              if (!Float.isNaN(v) && (Float.isNaN(var12) || v < var12)) {
                                 var12 = v;
                              }
                           }

                           ban[var11] = var12;
                        }

                        if (buildGround) {
                           for (int var19 = -2; var19 <= 2; var19++) {
                              int var21 = var9 + var19;
                              if (var21 >= -var7 && var21 <= var7) {
                                 int absX = Math.abs(var19);
                                 int targetRow = (var21 + var7) * bam + var7;

                                 for (int var20 = -2; var20 <= 2; var20++) {
                                    int var22 = var10 + var20;
                                    if (var22 >= -var7 && var22 <= var7) {
                                       int var23 = targetRow + var22;
                                       byte var18 = (byte)Math.max(absX, Math.abs(var20));
                                       if (var18 < bao[var23]) {
                                          bao[var23] = var18;
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            } else if (buildFall) {
               int row = (var9 + var7) * bam;
               Arrays.fill(ban, row, row + bam, Float.NaN);
            }
         }

         if (buildFall) {
            cachedHasFall = true;
         }

         if (buildGround) {
            cachedHasGround = true;
         }
      }
   }

   public static int aN56oFiWaW6h(int var0, int var1) {
      return (var0 + bal) * bam + var1 + bal;
   }

   public static boolean uahSOAYEEfU(WeatherCoverGrid var0, int var1, int var2) {
      int var3 = var1 - var0.llIIl11llIlI11lIlIl1();
      int var4 = var2 - var0.IlIlI111I111III11I1Il1I1l1l11I();
      return var0.l1l11II1IIIllIlll(var3, var4) != Double.NEGATIVE_INFINITY && var0.lllIl11lIl1l1l1l1(var3, var4);
   }

   public static void neBYz6(
      ZenithParticleBatcher var0, WeatherCoverGrid var1, Season var2, float var3, float var4, double var5, double var7, double var9, float var11
   ) {
      int var12 = Math.min(22, bal);
      int var13 = var12 * var12;
      double fwdX = var0.I1l11lIlI1lll1lI1l11();
      double fwdZ = var0.I1l1lIl1111();
      int gridOriginX = var1.llIIl11llIlI11lIlIl1();
      int gridOriginZ = var1.IlIlI111I111III11I1Il1I1l1l11I();
      int gridRad = var1.I1IlIlII1lI1lI11lIl1IIIII();
      int gridStride = var1.stride();
      double[] gridHeights = var1.rawHeights();
      double[] gridSkyHeights = var1.rawSkyHeights();
      boolean[] gridCanopy = var1.rawCanopy();
      boolean[] gridOpen = var1.rawOpen();

      for (int var14 = -var12; var14 <= var12; var14++) {
         int var14Sq = var14 * var14;
         int var18 = baj + var14;
         int var20 = var18 - gridOriginX;
         if (var20 >= -gridRad && var20 <= gridRad) {
            int gRow = (var20 + gridRad) * gridStride + gridRad;
            int pRow = (var14 + bal) * bam + bal;
            double relX = var18 + 0.5 - var5;

            for (int var15 = -var12; var15 <= var12; var15++) {
               int var16 = var14Sq + var15 * var15;
               if (var16 <= var13) {
                  byte var17 = bao[pRow + var15];
                  if (var17 <= 2) {
                     int var19 = bak + var15;
                     int var21 = var19 - gridOriginZ;
                     if (var21 >= -gridRad && var21 <= gridRad) {
                        int gIdx = gRow + var21;
                        double var22 = gridHeights[gIdx];
                        if (var22 != Double.NEGATIVE_INFINITY
                           && !gridCanopy[gIdx]
                           && gridOpen[gIdx]
                           && !(Math.abs(var22 - var7) > 24.0)
                           && !(gridSkyHeights[gIdx] > var22 + 0.5)) {
                           if (var16 > 9) {
                              double relZ = var19 + 0.5 - var9;
                              double dot = relX * fwdX + relZ * fwdZ;
                              if (dot < 0.0 && dot * dot > 0.0625 * (relX * relX + relZ * relZ)) {
                                 continue;
                              }
                           }

                           float var24 = (float)Math.sqrt(var16);
                           float var25 = 1.0F - USWvWTJztUy5(var12 - 5.0F, var12, var24);
                           if (!(var25 <= 0.02F)) {
                              long var26 = Aw3Un96o(var18, var19);
                              float var28 = var17 == 0 ? 1.0F : (var17 == 1 ? 0.65F : 0.3F);
                              float var29 = (2.0F + 4.0F * SeasonColors.lIIl11l111lIIl1ll(var26, 9)) * var28 * var11;
                              var29 /= 1.0F + var24 / 14.0F;
                              int var30 = (int)var29;
                              if (SeasonColors.lIIl11l111lIIl1ll(var26, 10) < var29 - var30) {
                                 var30++;
                              }

                              for (int var31 = 0; var31 < Math.min(var30, 10); var31++) {
                                 long var32 = var26 * 31L + var31;
                                 double var34 = var18 + SeasonColors.lIIl11l111lIIl1ll(var32, 0);
                                 double var36 = var19 + SeasonColors.lIIl11l111lIIl1ll(var32, 1);
                                 float var38 = SeasonColors.lIIl11l111lIIl1ll(var32, 2) * 6.2831F;
                                 float var39 = 0.1F + 0.07F * SeasonColors.lIIl11l111lIIl1ll(var32, 3);
                                 int var40 = (int)(SeasonColors.lIIl11l111lIIl1ll(var32, 4) * 3.0F) % 3;
                                 int var41 = UUuLGmZzBmjh(
                                    SeasonColors.II1Il11l111II11IIl(var2, var34, var36, var32),
                                    var4 * (0.78F + 0.22F * SeasonColors.lIIl11l111lIIl1ll(var32, 5))
                                 );
                                 var41 = ZenithColor.IIl1IlII1III1IIl1IIl(var41 | 0xFF000000, var3 * var25 * 0.96F);
                                 double var42 = var22 + 0.012 + var31 * 0.0015;
                                 float var44 = var40 % 2 * 0.5F;
                                 float var45 = var40 / 2 * 0.5F;
                                 var0.II1Il11l111II11IIl(
                                    var34, var42, var36, Math.cos(var38), Math.sin(var38), var39, var39, var44, var45, var44 + 0.5F, var45 + 0.5F, var41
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
   }

   public static void FEjSAi(
      ZenithParticleBatcher var0,
      WeatherCoverGrid var1,
      WeatherPreset var2,
      Season var3,
      float var4,
      float var5,
      double var6,
      double var8,
      double var10,
      double var12,
      float var14,
      boolean var15
   ) {
      int var16 = Math.min(22, bal);
      int var17 = var16 * var16;
      float var18 = var2.biS * 3.2F;
      float var19 = var2.biT * 3.2F;
      float var20 = var15 ? 6.0F : 20.0F;
      double fwdX = var0.I1l11lIlI1lll1lI1l11();
      double fwdZ = var0.I1l1lIl1111();
      int gridOriginX = var1.llIIl11llIlI11lIlIl1();
      int gridOriginZ = var1.IlIlI111I111III11I1Il1I1l1l11I();
      int gridRad = var1.I1IlIlII1lI1lI11lIl1IIIII();
      int gridStride = var1.stride();
      double[] gridHeights = var1.rawHeights();

      for (int var21 = -var16; var21 <= var16; var21++) {
         int var21Sq = var21 * var21;
         int var26 = baj + var21;
         int gx = var26 - gridOriginX;
         if (gx >= -gridRad && gx <= gridRad) {
            int gRow = (gx + gridRad) * gridStride + gridRad;
            int pRow = (var21 + bal) * bam + bal;
            double relX = var26 + 0.5 - var8;

            for (int var22 = -var16; var22 <= var16; var22++) {
               int var23 = var21Sq + var22 * var22;
               if (var23 <= var17) {
                  float var25 = ban[pRow + var22];
                  if (!Float.isNaN(var25)) {
                     int var27 = bak + var22;
                     int gz = var27 - gridOriginZ;
                     if (gz >= -gridRad && gz <= gridRad) {
                        double var28 = gridHeights[gRow + gz];
                        if (var28 != Double.NEGATIVE_INFINITY && !(Math.abs(var28 - var10) > 32.0)) {
                           if (var23 > 9) {
                              double relZ = var27 + 0.5 - var12;
                              double dot = relX * fwdX + relZ * fwdZ;
                              if (dot < 0.0 && dot * dot > 0.0625 * (relX * relX + relZ * relZ)) {
                                 continue;
                              }
                           }

                           long var30 = Aw3Un96o(var26, var27) ^ (var15 ? 40503L : 0L);
                           if (!var15 || !(SeasonColors.IIlIlll11I1III1IIlIl111111ll(var26 / 11.0 + 5.0, var27 / 11.0 - 3.0) < 0.48F)) {
                              float var32 = (float)Math.sqrt(var23);
                              float var33 = 1.0F - USWvWTJztUy5(var16 - 5.0F, var16, var32);
                              if (!(var33 <= 0.02F)) {
                                 float var34 = (var15 ? 0.9F : 0.7F) * var14;
                                 int var35 = (int)var34;
                                 if (SeasonColors.lIIl11l111lIIl1ll(var30, 11) < var34 - var35) {
                                    var35++;
                                 }

                                 for (int var36 = 0; var36 < var35; var36++) {
                                    vMHqXD5(
                                       var0, var1, var3, var30 * 37L + var36, var26, var27, var28, var25, var6, var18, var19, var20, var4 * var33, var5, var15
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
      }
   }

   public static void vMHqXD5(
      ZenithParticleBatcher var0,
      WeatherCoverGrid var1,
      Season var2,
      long var3,
      int var5,
      int var6,
      double var7,
      float var9,
      double var10,
      float var12,
      float var13,
      float var14,
      float var15,
      float var16,
      boolean var17
   ) {
      double var18 = var7 - 0.4 - SeasonColors.lIIl11l111lIIl1ll(var3, 0) * 1.8;
      double var20 = var18 - var9;
      if (!(var20 < 0.5)) {
         float var22 = (var17 ? 0.38F : 0.55F) + 0.35F * SeasonColors.lIIl11l111lIIl1ll(var3, 1);
         double var23 = var20 / var22;
         double var25 = 8.0 + 26.0 * SeasonColors.lIIl11l111lIIl1ll(var3, 2);
         double var27 = var23 + var14 + var25;
         double var29 = hXHQYYes(var10 + SeasonColors.lIIl11l111lIIl1ll(var3, 3) * var27, var27);
         if (!(var29 > var23 + var14)) {
            double var31 = var5 + 0.15 + 0.7 * SeasonColors.lIIl11l111lIIl1ll(var3, 4);
            double var33 = var6 + 0.15 + 0.7 * SeasonColors.lIIl11l111lIIl1ll(var3, 5);
            float var35 = SeasonColors.lIIl11l111lIIl1ll(var3, 6) * 6.2831F;
            float var36 = (var17 ? 0.45F : 0.32F) + 0.25F * SeasonColors.lIIl11l111lIIl1ll(var3, 7);
            double var37 = Math.min(var29, var23);
            double var39 = Math.sin(var37 * 1.9 + var35) * var36;
            double var41 = var31 + var12 * var37 * 0.35 + var39 * Math.cos(var35);
            double var43 = var33 + var13 * var37 * 0.35 + var39 * Math.sin(var35);
            int var45 = var17 ? 3 : (int)(SeasonColors.lIIl11l111lIIl1ll(var3, 8) * 3.0F) % 3;
            float var46 = var45 % 2 * 0.5F;
            float var47 = var45 / 2 * 0.5F;
            float var48 = var17 ? 0.045F + 0.03F * SeasonColors.lIIl11l111lIIl1ll(var3, 9) : 0.09F + 0.06F * SeasonColors.lIIl11l111lIIl1ll(var3, 9);
            int var49 = SeasonColors.II1Il11l111II11IIl(var2, var31, var33, var3) | 0xFF000000;
            if (var29 < var23) {
               double var63 = var18 - var22 * var29 + Math.cos(var37 * 3.8 + var35) * 0.06;
               float var64 = (float)Math.min(1.0, var29 / 0.6);
               double var53 = var37 * (1.6 + 2.2 * SeasonColors.lIIl11l111lIIl1ll(var3, 10)) + var35;
               float var65 = 0.25F + 0.75F * (float)Math.abs(Math.cos(var53 * 0.7));
               double var66 = Math.cos(var53);
               double var58 = 0.55 + 0.45 * Math.sin(var53 * 1.3);
               double var60 = Math.sin(var53);
               int var62 = ZenithColor.IIl1IlII1III1IIl1IIl(UUuLGmZzBmjh(var49, var16 * (0.82F + 0.18F * var65)), var15 * var64);
               var0.II1Il11l111II11IIl(var41, var63, var43, var66, var58, var60, var48, var48 * var65, var46, var47, var46 + 0.5F, var47 + 0.5F, var62);
            } else {
               int var50 = (int)Math.floor(var41) - var1.llIIl11llIlI11lIlIl1();
               int var51 = (int)Math.floor(var43) - var1.IlIlI111I111III11I1Il1I1l1l11I();
               double var52 = var1.l1l11II1IIIllIlll(var50, var51);
               if (var52 == Double.NEGATIVE_INFINITY || var1.lllIl11lIl1l1l1l1(var50, var51) || Math.abs(var52 - var9) > 3.0) {
                  var52 = var9;
               }

               float var54 = (float)((var29 - var23) / var14);
               float var55 = 1.0F - USWvWTJztUy5(0.7F, 1.0F, var54);
               float var56 = var35 * 2.3F;
               int var57 = ZenithColor.IIl1IlII1III1IIl1IIl(UUuLGmZzBmjh(var49, var16 * 0.85F), var15 * var55);
               var0.II1Il11l111II11IIl(
                  var41, var52 + 0.016, var43, Math.cos(var56), Math.sin(var56), var48, var48, var46, var47, var46 + 0.5F, var47 + 0.5F, var57
               );
            }
         }
      }
   }

   public static void CdgoCRWiZ6h(
      ZenithParticleBatcher var0, WeatherPreset var1, Season var2, float var3, double var4, double var6, double var8, double var10, float var12
   ) {
      if (!(var3 <= 0.01F)) {
         float var13 = 2.6F;
         byte var14 = 6;
         boolean var15 = var2 == Season.SUMMER;
         double var16 = var1.biS * 2.4 * var4 + var4 * 0.05;
         double var18 = var1.biT * 2.4 * var4;
         double var20 = var6 - var16;
         double var22 = var10 - var18;
         int var24 = (int)Math.floor(var20 / 2.6F);
         int var25 = (int)Math.floor((var8 - 1.0) / 2.6F);
         int var26 = (int)Math.floor(var22 / 2.6F);
         float var27 = Math.min(0.95F, (var15 ? 0.32F : 0.42F) * var12);

         for (int var28 = -6; var28 <= 6; var28++) {
            for (int var29 = -1; var29 <= 2; var29++) {
               for (int var30 = -6; var30 <= 6; var30++) {
                  long var31 = Aw3Un96o(var24 + var28, var26 + var30) * 131L + (var25 + var29);
                  if (!(SeasonColors.lIIl11l111lIIl1ll(var31, 0) > var27)) {
                     double var33 = (var24 + var28 + SeasonColors.lIIl11l111lIIl1ll(var31, 1)) * 2.6F + var16;
                     double var35 = (var25 + var29 + SeasonColors.lIIl11l111lIIl1ll(var31, 2)) * 2.6F
                        + Math.sin(var4 * 0.6 + SeasonColors.lIIl11l111lIIl1ll(var31, 3) * 6.28) * 0.35;
                     double var37 = (var26 + var30 + SeasonColors.lIIl11l111lIIl1ll(var31, 4)) * 2.6F + var18;
                     float var39 = SeasonColors.lIIl11l111lIIl1ll(var31, 6) * 6.2831F;
                     var33 += Math.sin(var4 * 0.9 + var39) * 0.25;
                     var37 += Math.cos(var4 * 0.7 + var39 * 1.3) * 0.25;
                     double var40 = var33 - var6;
                     double var42 = var37 - var10;
                     double var44 = Math.sqrt(var40 * var40 + var42 * var42);
                     float var46 = 1.0F - USWvWTJztUy5(10.139999F, 15.599999F, (float)var44);
                     float var47 = USWvWTJztUy5(0.6F, 1.6F, (float)Math.sqrt(var44 * var44 + (var35 - var8) * (var35 - var8)));
                     if (!(var46 * var47 <= 0.02F)) {
                        float var48 = var15
                           ? 0.035F + 0.03F * SeasonColors.lIIl11l111lIIl1ll(var31, 5)
                           : 0.012F + 0.012F * SeasonColors.lIIl11l111lIIl1ll(var31, 5);
                        int var49 = var15 ? -1 : -3408;
                        int var50 = ZenithColor.IIl1IlII1III1IIl1IIl(var49, var3 * var46 * var47 * (var15 ? 0.75F : 0.65F));
                        var0.II1Il11l111II11IIl(var33, var35, var37, 0.0, 1.0, 0.0, var48, var48, 0.5F, 0.5F, 1.0F, 1.0F, var50);
                     }
                  }
               }
            }
         }
      }
   }

   public static void iNFKtv(ZenithParticleBatcher var0, WeatherCoverGrid var1, float var2, double var3, double var5, double var7, double var9, float var11) {
      byte var12 = 16;
      int var13 = (int)Math.floor(var5);
      int var14 = (int)Math.floor(var9);
      var0.ll1I1IlIl1ll1lI111I1lIl1I(1.0F);
      float var15 = Math.min(0.6F, 0.07F * var11);

      for (int var16 = -16; var16 <= 16; var16++) {
         for (int var17 = -16; var17 <= 16; var17++) {
            if (var16 * var16 + var17 * var17 <= 256) {
               int var18 = var13 + var16;
               int var19 = var14 + var17;
               long var20 = Aw3Un96o(var18, var19) ^ 61937L;
               if (!(SeasonColors.lIIl11l111lIIl1ll(var20, 0) > var15)) {
                  int var22 = var18 - var1.llIIl11llIlI11lIlIl1();
                  int var23 = var19 - var1.IlIlI111I111III11I1Il1I1l1l11I();
                  double var24 = var1.l1l11II1IIIllIlll(var22, var23);
                  if (var24 != Double.NEGATIVE_INFINITY
                     && !var1.lllIl11lIl1l1l1l1(var22, var23)
                     && var1.ll11II1I1l1(var22, var23)
                     && !(Math.abs(var24 - var7) > 12.0)
                     && !(var1.lIlII1lIlIllI1lIIl1IIIIll1l(var18, var19) > var24 + 3.0)) {
                     float var26 = SeasonColors.lIIl11l111lIIl1ll(var20, 1) * 6.2831F;
                     double var27 = var18 + 0.5 + Math.sin(var3 * 0.31 + var26) * 0.9;
                     double var29 = var19 + 0.5 + Math.cos(var3 * 0.27 + var26 * 1.7) * 0.9;
                     double var31 = var24 + 0.4 + SeasonColors.lIIl11l111lIIl1ll(var20, 2) * 1.5 + Math.sin(var3 * 0.6 + var26) * 0.25;
                     double var33 = 2.5 + 4.0 * SeasonColors.lIIl11l111lIIl1ll(var20, 3);
                     double var35 = hXHQYYes(var3 + SeasonColors.lIIl11l111lIIl1ll(var20, 4) * var33, var33);
                     float var37 = (float)Math.exp(-Math.pow((var35 - 0.5) / 0.32, 2.0));
                     if (!(var37 < 0.02F)) {
                        var0.II1Il11l111II11IIl(var27, var31, var29, 0.1F, -3735726, var2 * var37);
                     }
                  }
               }
            }
         }
      }

      var0.ll1I1IlIl1ll1lI111I1lIl1I(0.0F);
   }

   public static float uBuIsV(float var0) {
      return Math.max(0.12F, (float)Math.sqrt(Math.clamp(var0, 0.0F, 1.0F)));
   }

   public static int UUuLGmZzBmjh(int var0, float var1) {
      int var2 = Math.clamp((long)Math.round((var0 >> 16 & 0xFF) * var1), 0, 255);
      int var3 = Math.clamp((long)Math.round((var0 >> 8 & 0xFF) * var1), 0, 255);
      int var4 = Math.clamp((long)Math.round((var0 & 0xFF) * var1), 0, 255);
      return var0 & 0xFF000000 | var2 << 16 | var3 << 8 | var4;
   }

   public static boolean VN8EMc9O6(ZenithParticleBatcher var0, double var1, double var3, float var5) {
      return var5 > 3.0F && var1 * var0.I1l11lIlI1lll1lI1l11() + var3 * var0.I1l1lIl1111() < -0.25 * var5;
   }

   public static long Aw3Un96o(int var0, int var1) {
      return 25406011921L ^ var0 * -7046029254386353131L ^ var1 * -4417276706812531889L;
   }

   public static double hXHQYYes(double var0, double var2) {
      double var4 = var0 - Math.floor(var0 / var2) * var2;
      return var4 < 0.0 ? var4 + var2 : var4;
   }

   public static float USWvWTJztUy5(float var0, float var1, float var2) {
      float var3 = Math.clamp((var2 - var0) / Math.max(var1 - var0, 1.0E-4F), 0.0F, 1.0F);
      return var3 * var3 * (3.0F - 2.0F * var3);
   }
}
