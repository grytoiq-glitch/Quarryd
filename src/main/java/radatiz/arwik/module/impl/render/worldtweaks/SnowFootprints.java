package radatiz.arwik.module.impl.render.worldtweaks;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import radatiz.arwik.utils.render.zenith.ZenithParticleBatcher;

@Environment(EnvType.CLIENT)
public final class SnowFootprints {
   public static final int bco = 192;
   public static final double bcp = 0.62;
   public static final double bcq = 0.13;
   public static final double bcr = 0.012;
   public static final double bcs = 0.006;
   public static final float bct = 0.03F;
   public static final int bcu = 14;
   public static final float bcv = 3.5F;
   public static final float bcw = 0.55F;
   public static final float bcx = 0.014F;
   public static final Identifier bcy = Identifier.of("zenith", "visuals/weather/print.png");
   public static final Identifier bcz = Identifier.of("zenith", "visuals/weather/flake.png");
   public static final long bcA = 420L;
   public static final double bcB = 0.105;
   public static final double bcC = 0.165;
   public final ArrayDeque<SnowFootprints.II1Il11l111II11IIl> bcD = new ArrayDeque<>();
   public final Map<UUID, SnowFootprints.l1I1IlllIlI> bcE = new HashMap<>();

   public void II1Il11l111II11IIl(
      World var1, Iterable<? extends PlayerEntity> var2, WeatherPreset var3, long var4, WeatherCoverGrid var6, double var7, double var9
   ) {
      if (var3.bje > 0 && var1 != null) {
         for (PlayerEntity var12 : var2) {
            if (var12.isOnGround()) {
               double var13 = var12.getX();
               double var15 = var12.getZ();
               double var17 = var12.getY();
               double var19 = var13 - var7;
               double var21 = var15 - var9;
               if (!(var19 * var19 + var21 * var21 > 400.0) && !var12.isSpectator()) {
                  UUID var23 = var12.getUuid();
                  SnowFootprints.l1I1IlllIlI var24 = this.bcE.get(var23);
                  if (var24 == null) {
                     var24 = new SnowFootprints.l1I1IlllIlI();
                     var24.l1l1lIIlI1l11 = var13;
                     var24.Il11Il111I11lIl1I1I = var15;
                     this.bcE.put(var23, var24);
                  }

                  var24.llI1Il11 = var4;
                  double var25 = var13 - var24.l1l1lIIlI1l11;
                  double var27 = var15 - var24.Il11Il111I11lIl1I1I;
                  if (!(var25 * var25 + var27 * var27 < 0.3844)) {
                     var24.l1l1lIIlI1l11 = var13;
                     var24.Il11Il111I11lIl1I1I = var15;
                     var24.left = !var24.left;
                     float var29 = (float)Math.toDegrees(Math.atan2(-var25, var27));
                     double var30 = Math.toRadians(var29);
                     double var32 = Math.cos(var30);
                     double var34 = Math.sin(var30);
                     double var36 = var24.left ? -0.13 : 0.13;
                     double var38 = var13 + var32 * var36;
                     double var40 = var15 + var34 * var36;
                     if (OmdEd7p3N9vo(var1, var38, var17, var40) && oN6Fpbimt(var1, var6, var38, var17, var40)) {
                        this.SdniGvp(new SnowFootprints.II1Il11l111II11IIl(var38, var17 + 0.012, var40, var29, var24.left, var4));
                     }
                  }
               }
            }
         }

         Iterator<SnowFootprints.l1I1IlllIlI> var42 = this.bcE.values().iterator();

         while (var42.hasNext()) {
            if (var4 - var42.next().llI1Il11 > 30000L) {
               var42.remove();
            }
         }

         this.KYkGdBqJC2(var3, var4);
      }
   }

   public static boolean OmdEd7p3N9vo(World var0, double var1, double var3, double var5) {
      BlockPos var7 = BlockPos.ofFloored(var1, var3 - 0.1, var5);
      if (!var0.isChunkLoaded(var7.getX() >> 4, var7.getZ() >> 4)) {
         return false;
      } else {
         BlockState var8 = var0.getBlockState(var7);
         return !var8.isAir() && var8.isFullCube(var0, var7) && var8.getFluidState().isEmpty();
      }
   }

   public static boolean oN6Fpbimt(World var0, WeatherCoverGrid var1, double var2, double var4, double var6) {
      return var1 != null ? var1.IIlI11IIIIl111lIl(var2, var4, var6) : var0.isSkyVisible(BlockPos.ofFloored(var2, var4 + 0.2, var6));
   }

   public void SdniGvp(SnowFootprints.II1Il11l111II11IIl var1) {
      if (this.bcD.size() >= 192) {
         this.bcD.pollFirst();
      }

      this.bcD.addLast(var1);
   }

   public void KYkGdBqJC2(WeatherPreset var1, long var2) {
      Iterator<SnowFootprints.II1Il11l111II11IIl> var4 = this.bcD.iterator();

      while (var4.hasNext() && var2 - var4.next().spawn() > var1.bje) {
         var4.remove();
      }
   }

   public void clear() {
      this.bcD.clear();
      this.bcE.clear();
   }

   public void II1Il11l111II11IIl(ZenithParticleBatcher var1, WeatherPreset var2, float var3, long var4, double var6, double var8, double var10) {
      if (var2.bje > 0 && !this.bcD.isEmpty()) {
         var1.l11lIlIIll1III1(bcy);
         boolean var12 = false;

         for (SnowFootprints.II1Il11l111II11IIl var14 : this.bcD) {
            float var15 = (float)(var4 - var14.spawn()) / var2.bje;
            if (!(var15 >= 1.0F)) {
               double var16 = var14.x() - var6;
               double var18 = var14.z() - var10;
               double var20 = Math.sqrt(var16 * var16 + var18 * var18);
               if (!(var20 > 14.0)
                  && !(Math.abs(var14.y() - var8) > 12.0)
                  && (!(var20 > 3.0) || !(var16 * var1.I1l11lIlI1lll1lI1l11() + var18 * var1.I1l1lIl1111() < -0.25 * var20))) {
                  float var22 = (float)Math.min(1.0, (14.0 - var20) / 3.5);
                  double var23 = 0.0;
                  if (var2.bjc) {
                     float var25 = SnowGroundRenderer.IIlIlllIIllIl1IlIl1I11I1II(var14.x(), var14.z());
                     if (var25 <= 0.03F) {
                        continue;
                     }

                     var23 = var25 + 0.006;
                  }

                  ovivd9LJV(
                     var1, var2, var14.x(), var14.y() + var23, var14.z(), var14.yaw() + (var14.left() ? -8.0F : 8.0F), var3 * sd1cFsXN(var15) * var22, var15
                  );
                  var12 |= var2.bjc && var4 - var14.spawn() < 420L;
               }
            }
         }

         if (var12) {
            var1.l11lIlIIll1III1(bcz);

            for (SnowFootprints.II1Il11l111II11IIl var27 : this.bcD) {
               long var28 = var4 - var27.spawn();
               if (var28 < 420L) {
                  float var17 = SnowGroundRenderer.IIlIlllIIllIl1IlIl1I11I1II(var27.x(), var27.z());
                  if (var17 > 0.03F) {
                     SwJstsbnwfg(var1, var27, (float)var28 / 420.0F, var3, var17);
                  }
               }
            }
         }
      }
   }

   public static void SwJstsbnwfg(ZenithParticleBatcher var0, SnowFootprints.II1Il11l111II11IIl var1, float var2, float var3, float var4) {
      float var5 = (1.0F - var2) * (1.0F - var2);
      int var6 = hRtKl8c5FG6(-591105, (int)(150.0F * var5 * Math.clamp(var3, 0.0F, 1.0F)));
      if (var6 >>> 24 != 0) {
         long var7 = Double.doubleToLongBits(var1.x()) ^ Long.rotateLeft(var1.spawn(), 17);

         for (int var9 = 0; var9 < 5; var9++) {
            float var10 = 0.05F + 0.16F * ZenithParticleBatcher.II1Il11l111II11IIl(var7, var9, 0);
            double var11 = ZenithParticleBatcher.II1Il11l111II11IIl(var7, var9, 1) * Math.PI * 2.0;
            double var13 = var1.x() + Math.cos(var11) * var10 * (0.4 + var2);
            double var15 = var1.z() + Math.sin(var11) * var10 * (0.4 + var2);
            double var17 = 0.2 * (0.5 + 0.5 * ZenithParticleBatcher.II1Il11l111II11IIl(var7, var9, 2));
            double var19 = var1.y() + var4 + var17 * (var2 * 2.2 - var2 * var2 * 2.4);
            float var21 = 0.035F + 0.03F * ZenithParticleBatcher.II1Il11l111II11IIl(var7, var9, 3);
            var0.II1Il11l111II11IIl(var13, var19, var15, 0.0, 1.0, 0.0, var21, var21, 0.5F, 0.5F, 1.0F, 1.0F, var6);
         }
      }
   }

   public static void ovivd9LJV(ZenithParticleBatcher var0, WeatherPreset var1, double var2, double var4, double var6, float var8, float var9, float var10) {
      if (!(var9 <= 0.01F)) {
         double var11 = Math.toRadians(var8);
         double var13 = -Math.sin(var11);
         double var15 = Math.cos(var11);
         int var17 = hRtKl8c5FG6(var1.bjd, (int)((var1.bjd >>> 24 & 0xFF) * Math.clamp(var9, 0.0F, 1.0F)));
         if (var1.bjc) {
            float var18 = Math.clamp(1.0F - var10 * 1.8F, 0.0F, 1.0F) * var9;
            if (var18 > 0.02F) {
               d6bXKBWwcxG(var0, var2, var4, var6, var13, var15, 1.22, hRtKl8c5FG6(-722689, (int)(70.0F * var18)));
            }

            d6bXKBWwcxG(var0, var2, var4 + 0.001, var6, var13, var15, 1.0 - 0.35 * var10, var17);
         } else {
            d6bXKBWwcxG(var0, var2, var4, var6, var13, var15, 1.0, var17);
         }
      }
   }

   public static void d6bXKBWwcxG(ZenithParticleBatcher var0, double var1, double var3, double var5, double var7, double var9, double var11, int var13) {
      var0.II1Il11l111II11IIl(var1, var3, var5, var7, var9, 0.105 * var11, 0.165 * var11, 0.0F, 0.0F, 1.0F, 1.0F, var13);
   }

   public static float sd1cFsXN(float var0) {
      float var1 = eYTxFx(Math.clamp(var0 / 0.014F, 0.0F, 1.0F));
      if (var0 <= 0.55F) {
         return var1;
      } else {
         float var2 = (var0 - 0.55F) / 0.45F;
         return var1 * (1.0F - eYTxFx(Math.clamp(var2, 0.0F, 1.0F)));
      }
   }

   public static float eYTxFx(float var0) {
      return var0 * var0 * (3.0F - 2.0F * var0);
   }

   public static int hRtKl8c5FG6(int var0, int var1) {
      return Math.clamp((long)var1, 0, 255) << 24 | var0 & 16777215;
   }

   @Environment(EnvType.CLIENT)
   public record II1Il11l111II11IIl(double x, double y, double z, float yaw, boolean left, long spawn) {
   }

   @Environment(EnvType.CLIENT)
   public static final class l1I1IlllIlI {
      public double l1l1lIIlI1l11;
      public double Il11Il111I11lIl1I1I;
      public boolean left;
      public long llI1Il11;
   }
}
