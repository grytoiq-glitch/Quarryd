package radatiz.arwik.module.impl.render.worldtweaks;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.Heightmap.Type;

@Environment(EnvType.CLIENT)
public final class SnowDisturbanceTracker {
   public static final long bgk = 15000L;
   public static final int bgl = 12;
   public static final long bgm = 900L;
   public static final int bgn = 96;
   public static final int bgo = 4096;
   public static final Long2ObjectOpenHashMap<SnowDisturbanceTracker.l1I1IlllIlI> bgp = new Long2ObjectOpenHashMap();
   public static final List<SnowDisturbanceTracker.II1Il11l111II11IIl> bgq = new ArrayList<>();
   public static final LongArrayList bgr = new LongArrayList();
   public static final int bgs = 2048;
   public static boolean l1IIIIIlllIlIlI1111l1llIl1II;
   public static long lI1l1I111l1l1II11l11IllIlII;

   public static void II1Il11l111II11IIl(World var0, BlockPos var1, BlockState var2, BlockState var3) {
      if (var2 != var3 && WorldWeather.INSTANCE.shouldRenderWorldPass()) {
         int var4 = var1.getX();
         int var5 = var1.getZ();
         if (var0.isChunkLoaded(var4 >> 4, var5 >> 4)) {
            qW42MpzWF(var4, var5);
            boolean var6 = !var2.isAir();
            boolean var7 = !var3.isAir();
            if (var6 != var7) {
               int var8 = var0.getTopY(Type.MOTION_BLOCKING, var4, var5);
               long var9 = System.currentTimeMillis();
               if (var7) {
                  if (var8 != var1.getY() + 1) {
                     return;
                  }

                  double var11 = WeatherCoverGrid.II1Il11l111II11IIl(var3, var0, var1);
                  SnowDisturbanceTracker.l1I1IlllIlI var13 = ngZ8L0w(var4, var5);
                  var13.aCw = var9;
                  var13.bgy = var11 > 0.0 ? var1.getY() + var11 : var8;
                  lI1l1I111l1l1II11l11IllIlII++;
               } else {
                  if (var8 > var1.getY()) {
                     return;
                  }

                  float var16 = SnowGroundRenderer.IIlIlllIIllIl1IlIl1I11I1II(var4 + 0.5, var5 + 0.5);
                  if (var16 <= 0.02F) {
                     bgp.remove(zhtllemOxqm(var4, var5));
                     return;
                  }

                  bgp.remove(zhtllemOxqm(var4, var5));
                  if (bgq.size() >= 96) {
                     bgq.remove(0);
                  }

                  double var12 = WeatherCoverGrid.II1Il11l111II11IIl(var2, var0, var1);
                  double var14 = var12 > 0.0 ? var1.getY() + var12 : var1.getY() + 1;
                  bgq.add(new SnowDisturbanceTracker.II1Il11l111II11IIl(var4, var5, var14 + var16, var8, var9));
                  lI1l1I111l1l1II11l11IllIlII++;
               }
            }
         }
      }
   }

   public static void qW42MpzWF(int var0, int var1) {
      if (!l1IIIIIlllIlIlI1111l1llIl1II) {
         if (bgr.size() >= 2048) {
            l1IIIIIlllIlIlI1111l1llIl1II = true;
            bgr.clear();
         } else {
            bgr.add(zhtllemOxqm(var0, var1));
         }
      }
   }

   public static void IlllIIIl11Il11IIIlI1I11I1II1(long var0) {
      if (!bgq.isEmpty()) {
         bgq.removeIf(var2 -> var0 - var2.at() > 900L);
      }

      if (!bgp.isEmpty()) {
         bgp.values().removeIf(var2 -> {
            if (var0 - var2.aCw < 15000L) {
               return false;
            } else {
               lI1l1I111l1l1II11l11IllIlII++;
               return true;
            }
         });
      }
   }

   public static void II1Il11l111II11IIl(World var0, WeatherCoverGrid var1) {
      if (l1IIIIIlllIlIlI1111l1llIl1II) {
         l1IIIIIlllIlIlI1111l1llIl1II = false;
         bgr.clear();
         var1.II1Il11l111II11IIl(var0, var1.llIIl11llIlI11lIlIl1(), var1.IlIlI111I111III11I1Il1I1l1l11I());
      } else if (!bgr.isEmpty()) {
         for (int var2 = 0; var2 < bgr.size(); var2++) {
            long var3 = bgr.getLong(var2);
            var1.IllI1l1l1(var0, (int)(var3 >> 32), (int)var3);
         }

         bgr.clear();
      }
   }

   public static List<SnowDisturbanceTracker.II1Il11l111II11IIl> I1lI1l1llll1lllI1IlII1lI1() {
      return bgq;
   }

   public static long IlIl1I1IIllI11lIlIl(long var0) {
      long var2 = lI1l1I111l1l1II11l11IllIlII;
      ObjectIterator var4 = bgp.values().iterator();

      while (var4.hasNext()) {
         SnowDisturbanceTracker.l1I1IlllIlI var5 = (SnowDisturbanceTracker.l1I1IlllIlI)var4.next();
         var2 = var2 * 31L + CjND3uVMhUX(var5, var0);
      }

      return var2;
   }

   public static float II1Il11l111II11IIl(int var0, int var1, double var2, long var4) {
      if (bgp.isEmpty()) {
         return 1.0F;
      } else {
         SnowDisturbanceTracker.l1I1IlllIlI var6 = (SnowDisturbanceTracker.l1I1IlllIlI)bgp.get(zhtllemOxqm(var0, var1));
         if (var6 == null) {
            return 1.0F;
         } else {
            return Math.abs(var6.bgy - var2) > 0.05 ? 1.0F : Math.clamp(CjND3uVMhUX(var6, var4) / 12.0F, 0.0F, 1.0F);
         }
      }
   }

   public static boolean IIl11ll1IlI() {
      return !bgp.isEmpty();
   }

   public static void l1lI1l1111II111I11l() {
      bgp.clear();
      bgq.clear();
      bgr.clear();
      l1IIIIIlllIlIlI1111l1llIl1II = false;
      lI1l1I111l1l1II11l11IllIlII++;
   }

   public static int CjND3uVMhUX(SnowDisturbanceTracker.l1I1IlllIlI var0, long var1) {
      long var3 = var1 - var0.aCw;
      if (var3 <= 0L) {
         return 0;
      } else if (var3 >= 15000L) {
         return 12;
      } else {
         float var5 = (float)var3 / 15000.0F;
         return (int)(var5 * var5 * 12.0F);
      }
   }

   public static SnowDisturbanceTracker.l1I1IlllIlI ngZ8L0w(int var0, int var1) {
      long var2 = zhtllemOxqm(var0, var1);
      SnowDisturbanceTracker.l1I1IlllIlI var4 = (SnowDisturbanceTracker.l1I1IlllIlI)bgp.get(var2);
      if (var4 != null) {
         return var4;
      } else {
         if (bgp.size() >= 4096) {
            bgp.clear();
         }

         var4 = new SnowDisturbanceTracker.l1I1IlllIlI();
         bgp.put(var2, var4);
         return var4;
      }
   }

   public static long zhtllemOxqm(int var0, int var1) {
      return (long)var0 << 32 | var1 & 4294967295L;
   }

   @Environment(EnvType.CLIENT)
   public record II1Il11l111II11IIl(double x, double z, double from, double to, long at) {
   }

   @Environment(EnvType.CLIENT)
   public static final class l1I1IlllIlI {
      public long aCw;
      public double bgy;
   }
}
