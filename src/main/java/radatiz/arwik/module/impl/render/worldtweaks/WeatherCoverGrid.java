package radatiz.arwik.module.impl.render.worldtweaks;

import java.nio.ByteBuffer;
import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CampfireBlock;
import net.minecraft.fluid.FluidState;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.util.shape.VoxelShapes.BoxConsumer;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.Heightmap.Type;
import net.minecraft.world.chunk.WorldChunk;

@Environment(EnvType.CLIENT)
public final class WeatherCoverGrid {
   public static final double bll = Double.NEGATIVE_INFINITY;
   public static final int blm = 12;
   public static final int bln = 30000000;
   public static final double blo = 1.0E-4;
   public static final double blp = 0.05;
   public static final float blq = 10.0F;
   public static final float blr = 13.0F;
   public static final double bls = -128.0;
   public static final double blt = 64.0;
   public int blu;
   public int blv;
   public final int blw;
   public final int blx;
   public final double[] bly;
   public final double[] blz;
   public final double[] blA;
   public final boolean[] blB;
   public final boolean[] blC;
   public final boolean[] blD;
   public final float[] blE;
   public final byte[] blF;
   public static long blG;
   public long lI1l1I111l1l1II11l11IllIlII;
   public WorldChunk blH;
   public int JJ = Integer.MIN_VALUE;
   public int JK = Integer.MIN_VALUE;
   public boolean cachedChunkLoaded;
   public final Mutable reusablePos = new Mutable();
   public static final ThreadLocal<WeatherCoverGrid.BoxScanner> BOX_SCANNER = ThreadLocal.withInitial(WeatherCoverGrid.BoxScanner::new);
   public long blI;
   public double blJ;
   public int[] blK;
   public static final int blL = 8;
   public int blM;

   public WeatherCoverGrid(int var1, int var2, int var3) {
      this.lI1l1I111l1l1II11l11IllIlII = ++blG;
      this.blI = Long.MIN_VALUE;
      this.blJ = Double.NEGATIVE_INFINITY;
      this.blK = new int[0];
      this.blu = var1;
      this.blv = var2;
      this.blw = var3;
      this.blx = var3 * 2 + 1;
      this.bly = new double[this.blx * this.blx];
      this.blz = new double[this.blx * this.blx];
      this.blA = new double[this.blx * this.blx];
      this.blB = new boolean[this.blx * this.blx];
      this.blC = new boolean[this.blx * this.blx];
      this.blD = new boolean[this.blx * this.blx];
      this.blE = new float[this.blx * this.blx];
      this.blF = new byte[this.blx * this.blx];
   }

   public static WeatherCoverGrid II1Il11l111II11IIl(World var0, int var1, int var2, int var3) {
      WeatherCoverGrid var4 = new WeatherCoverGrid(var1, var2, var3);
      var4.II1Il11l111II11IIl(var0, var1, var2);
      return var4;
   }

   public void II1Il11l111II11IIl(World var1, int var2, int var3) {
      boolean var4 = this.blu != var2 || this.blv != var3;
      this.blu = var2;
      this.blv = var3;
      this.gOqMe8();
      Mutable var5 = this.reusablePos;

      for (int var6 = -this.blw; var6 <= this.blw; var6++) {
         for (int var7 = -this.blw; var7 <= this.blw; var7++) {
            var4 |= this.XxRgjNsQMIuF(var1, var5, var2 + var6, var3 + var7, this.kPWf5t(var6, var7));
         }
      }

      this.gOqMe8();
      if (var4) {
         this.lI1l1I111l1l1II11l11IllIlII = ++blG;
      }
   }

   public void l1IIl11lI(World var1) {
      int var2 = this.blM;
      this.blM = (var2 + 1) % 8;
      boolean var3 = false;
      this.gOqMe8();
      Mutable var4 = this.reusablePos;
      int var5 = this.blu - this.blw;
      int var6 = this.blv - this.blw;

      for (int var7 = Math.floorMod(var2 - var5, 8); var7 < this.blx; var7 += 8) {
         for (int var8 = 0; var8 < this.blx; var8++) {
            var3 |= this.XxRgjNsQMIuF(var1, var4, var5 + var7, var6 + var8, var7 * this.blx + var8);
         }
      }

      this.gOqMe8();
      if (var3) {
         this.lI1l1I111l1l1II11l11IllIlII = ++blG;
      }
   }

   public void l1I1IlllIlI(World var1, int var2, int var3) {
      int var4 = var2 - this.blu;
      int var5 = var3 - this.blv;
      if (var4 != 0 || var5 != 0) {
         if (Math.abs(var4) < this.blx && Math.abs(var5) < this.blx) {
            this.blu = var2;
            this.blv = var3;
            int var6 = Math.max(0, -var4);
            int var7 = Math.min(this.blx - 1, this.blx - 1 - var4);
            int var8 = Math.max(0, -var5);
            int var9 = Math.min(this.blx - 1, this.blx - 1 - var5);
            int var10 = var9 - var8 + 1;
            int var11 = var8 + var5;
            if (var4 >= 0) {
               for (int var12 = var6; var12 <= var7; var12++) {
                  this.jkRYoURcsVmk(var12 + var4, var11, var12, var8, var10);
               }
            } else {
               for (int var16 = var7; var16 >= var6; var16--) {
                  this.jkRYoURcsVmk(var16 + var4, var11, var16, var8, var10);
               }
            }

            this.gOqMe8();
            Mutable var17 = this.reusablePos;

            for (int var13 = 0; var13 < this.blx; var13++) {
               boolean var14 = var13 >= var6 && var13 <= var7;

               for (int var15 = 0; var15 < this.blx; var15++) {
                  if (!var14 || var15 < var8 || var15 > var9) {
                     this.XxRgjNsQMIuF(var1, var17, var2 + var13 - this.blw, var3 + var15 - this.blw, var13 * this.blx + var15);
                  }
               }
            }

            this.gOqMe8();
         } else {
            this.II1Il11l111II11IIl(var1, var2, var3);
         }
      }
   }

   public void IllI1l1l1(World var1, int var2, int var3) {
      int var4 = var2 - this.blu;
      int var5 = var3 - this.blv;
      if (var4 >= -this.blw && var4 <= this.blw && var5 >= -this.blw && var5 <= this.blw) {
         this.gOqMe8();
         boolean var6 = this.XxRgjNsQMIuF(var1, this.reusablePos, var2, var3, this.kPWf5t(var4, var5));
         this.gOqMe8();
         if (var6) {
            this.lI1l1I111l1l1II11l11IllIlII = ++blG;
         }
      }
   }

   public void gOqMe8() {
      this.blH = null;
      this.JJ = Integer.MIN_VALUE;
      this.JK = Integer.MIN_VALUE;
      this.cachedChunkLoaded = false;
   }

   public void jkRYoURcsVmk(int var1, int var2, int var3, int var4, int var5) {
      int var6 = var1 * this.blx + var2;
      int var7 = var3 * this.blx + var4;
      System.arraycopy(this.bly, var6, this.bly, var7, var5);
      System.arraycopy(this.blz, var6, this.blz, var7, var5);
      System.arraycopy(this.blA, var6, this.blA, var7, var5);
      System.arraycopy(this.blB, var6, this.blB, var7, var5);
      System.arraycopy(this.blC, var6, this.blC, var7, var5);
      System.arraycopy(this.blD, var6, this.blD, var7, var5);
      System.arraycopy(this.blE, var6, this.blE, var7, var5);
      System.arraycopy(this.blF, var6, this.blF, var7, var5);
   }

   public boolean XxRgjNsQMIuF(World var1, Mutable var2, int var3, int var4, int var5) {
      double var6 = this.bly[var5];
      double var8 = this.blz[var5];
      double var10 = this.blA[var5];
      boolean var12 = this.blB[var5];
      boolean var13 = this.blC[var5];
      boolean var14 = this.blD[var5];
      float var15 = this.blE[var5];
      byte var16 = this.blF[var5];
      this.IBc8AQ0goJ5(var1, var2, var3, var4, var5);
      return this.bly[var5] != var6
         || this.blz[var5] != var8
         || this.blA[var5] != var10
         || this.blB[var5] != var12
         || this.blC[var5] != var13
         || this.blD[var5] != var14
         || this.blE[var5] != var15
         || this.blF[var5] != var16;
   }

   public void IBc8AQ0goJ5(World var1, Mutable var2, int var3, int var4, int var5) {
      this.blB[var5] = false;
      this.blC[var5] = false;
      this.blD[var5] = false;
      this.blE[var5] = 0.0F;
      this.blF[var5] = 0;
      this.blA[var5] = Double.NEGATIVE_INFINITY;
      int var6 = var3 >> 4;
      int var7 = var4 >> 4;
      boolean var24 = var3 >= -30000000 && var4 >= -30000000 && var3 < 30000000 && var4 < 30000000;
      if (this.JJ != var6 || this.JK != var7) {
         this.JJ = var6;
         this.JK = var7;
         this.cachedChunkLoaded = var1.isChunkLoaded(var6, var7);
         this.blH = this.cachedChunkLoaded && var24 ? var1.getChunk(var6, var7) : null;
      } else if (var24 && this.cachedChunkLoaded && this.blH == null) {
         this.blH = var1.getChunk(var6, var7);
      }

      if (!this.cachedChunkLoaded) {
         this.bly[var5] = Double.NEGATIVE_INFINITY;
         this.blz[var5] = Double.NEGATIVE_INFINITY;
      } else {
         WorldChunk var8 = var24 ? this.blH : null;
         int var9 = var8 != null ? var8.sampleHeightmap(Type.MOTION_BLOCKING, var3 & 15, var4 & 15) + 1 : var1.getTopY(Type.MOTION_BLOCKING, var3, var4);
         int var10 = var1.getBottomY();
         if (var9 <= var10) {
            this.bly[var5] = Double.NEGATIVE_INFINITY;
            this.blz[var5] = Double.NEGATIVE_INFINITY;
         } else {
            this.blz[var5] = var9;
            var2.set(var3, var9 - 1, var4);
            BlockState var11 = DufxqIKpQ(var1, var8, var2);
            this.blD[var5] = var11.isIn(BlockTags.LEAVES);
            this.blA[var5] = vZJHwkeW(var1, var2, var11, var9 - 1);
            var2.set(var3, var9, var4);
            BlockState var12 = DufxqIKpQ(var1, var8, var2);
            if (!var12.isAir() && var12.getFluidState().isEmpty()) {
               double var13 = II1Il11l111II11IIl(var12, var1, var2);
               if (var13 > 0.0) {
                  this.bly[var5] = var9 + var13;
                  this.blB[var5] = !hBwufYIKvaj(var12);
                  this.OzDSNGf(var1, var2, var5, true);
                  return;
               }
            }

            this.bly[var5] = Double.NEGATIVE_INFINITY;
            int var23 = Math.max(var10, var9 - 12);
            boolean var14 = false;
            boolean var15 = false;

            for (int var16 = var9 - 1; var16 >= var23; var16--) {
               var2.set(var3, var16, var4);
               BlockState var17 = DufxqIKpQ(var1, var8, var2);
               if (!var17.getFluidState().isEmpty()) {
                  this.bly[var5] = var16 + 1;
                  this.OzDSNGf(var1, var2.set(var3, var16 + 1, var4), var5, false);
                  return;
               }

               if (var17.isIn(BlockTags.LEAVES)) {
                  this.bly[var5] = var16 + 1;
                  this.blB[var5] = true;
                  this.blC[var5] = true;
                  this.OzDSNGf(var1, var2.set(var3, var16 + 1, var4), var5, true);
                  return;
               }

               double var18 = II1Il11l111II11IIl(var17, var1, var2);
               if (var18 > 0.0) {
                  double var20 = var16 + var18;
                  this.bly[var5] = var20;
                  var2.set(var3, (int)Math.floor(var20 + 0.001), var4);
                  BlockState var22 = DufxqIKpQ(var1, var8, var2);
                  this.blB[var5] = !hBwufYIKvaj(var17) && !hBwufYIKvaj(var22) && (!var14 || !var15);
                  this.OzDSNGf(var1, var2, var5, true);
                  return;
               }

               if (var17.blocksMovement()) {
                  var14 = true;
               } else if (var14) {
                  var15 = true;
               }
            }
         }
      }
   }

   public static BlockState DufxqIKpQ(World var0, WorldChunk var1, BlockPos var2) {
      return var1 != null ? var1.getBlockState(var2) : var0.getBlockState(var2);
   }

   public static double II1Il11l111II11IIl(BlockState var0, BlockView var1, BlockPos var2) {
      if (var0.isAir()) {
         return -1.0;
      } else if (var0.isSolidBlock(var1, var2)) {
         return 1.0;
      } else {
         VoxelShape var3 = var0.getOutlineShape(var1, var2);
         if (var3.isEmpty()) {
            return -1.0;
         } else if (var3 == VoxelShapes.fullCube()) {
            return 1.0;
         } else {
            WeatherCoverGrid.BoxScanner var4 = BOX_SCANNER.get();
            var4.maxY = -1.0;
            var3.forEachBox(var4);
            double var5 = var4.maxY;
            return var5 >= 0.05 ? Math.min(var5, 1.0) : -1.0;
         }
      }
   }

   public static boolean hBwufYIKvaj(BlockState var0) {
      return var0.isIn(BlockTags.PRESSURE_PLATES)
         || var0.isIn(BlockTags.RAILS)
         || var0.isIn(BlockTags.BUTTONS)
         || var0.isOf(Blocks.TRIPWIRE)
         || var0.isOf(Blocks.TRIPWIRE_HOOK)
         || var0.isOf(Blocks.REDSTONE_WIRE)
         || var0.isOf(Blocks.REPEATER)
         || var0.isOf(Blocks.COMPARATOR)
         || var0.isOf(Blocks.LEVER);
   }

   public void OzDSNGf(World var1, BlockPos var2, int var3, boolean var4) {
      int var5 = var1.getLightLevel(LightType.BLOCK, var2);
      this.blF[var3] = (byte)var5;
      this.blE[var3] = var4 ? VrvNRrGQT(var5) : 0.0F;
   }

   public static float VrvNRrGQT(int var0) {
      if (var0 <= 10.0F) {
         return 0.0F;
      } else {
         float var1 = Math.min(1.0F, (var0 - 10.0F) / 3.0F);
         return var1 * var1 * (3.0F - 2.0F * var1);
      }
   }

   public static double vZJHwkeW(World var0, BlockPos var1, BlockState var2, int var3) {
      FluidState var4 = var2.getFluidState();
      if (!var4.isEmpty()) {
         return var4.isIn(FluidTags.WATER) ? var3 + var4.getHeight(var0, var1) : Double.NEGATIVE_INFINITY;
      } else if (!var2.isIn(BlockTags.LEAVES) && !var2.isOf(Blocks.MAGMA_BLOCK) && !CampfireBlock.isLitCampfire(var2)) {
         double var5 = II1Il11l111II11IIl(var2, var0, var1);
         return var5 > 0.0 ? var3 + var5 : Double.NEGATIVE_INFINITY;
      } else {
         return Double.NEGATIVE_INFINITY;
      }
   }

   public static double JVQvoYW9UrT(int var0, int var1) {
      double var2 = 0.0;
      if (var1 <= -2) {
         var2++;
      }

      if (var1 <= -4 && Math.abs(var0) <= 3) {
         var2++;
      }

      if (var0 >= 3 && var1 >= 1) {
         var2++;
      }

      return var2;
   }

   public int llIIl11llIlI11lIlIl1() {
      return this.blu;
   }

   public int IlIlI111I111III11I1Il1I1l1l11I() {
      return this.blv;
   }

   public int I1IlIlII1lI1lI11lIl1IIIII() {
      return this.blw;
   }

   public long lI111l1l1I1l1() {
      return this.lI1l1I111l1l1II11l11IllIlII;
   }

   public double l1l11II1IIIllIlll(int var1, int var2) {
      return var1 >= -this.blw && var1 <= this.blw && var2 >= -this.blw && var2 <= this.blw ? this.bly[this.kPWf5t(var1, var2)] : Double.NEGATIVE_INFINITY;
   }

   public boolean lllIl11lIl1l1l1l1(int var1, int var2) {
      return var1 >= -this.blw && var1 <= this.blw && var2 >= -this.blw && var2 <= this.blw ? this.blC[this.kPWf5t(var1, var2)] : false;
   }

   public boolean ll11II1I1l1(int var1, int var2) {
      return var1 >= -this.blw && var1 <= this.blw && var2 >= -this.blw && var2 <= this.blw ? this.blB[this.kPWf5t(var1, var2)] : false;
   }

   public int lIllI1IlIlIlII1I1(int var1, int var2) {
      return var1 >= -this.blw && var1 <= this.blw && var2 >= -this.blw && var2 <= this.blw ? this.blF[this.kPWf5t(var1, var2)] : 0;
   }

   public float ll1IlIIl1l1lI11lI111l(int var1, int var2) {
      return this.lIllI1IlIlIlII1I1(var1 - this.blu, var2 - this.blv) / 15.0F;
   }

   public float lII1llllIIIl111IllIlI(int var1, int var2) {
      return var1 >= -this.blw && var1 <= this.blw && var2 >= -this.blw && var2 <= this.blw ? this.blE[this.kPWf5t(var1, var2)] : 0.0F;
   }

   public double I1lll11Il1l1lIllIll(double var1, double var3) {
      return this.l1l11II1IIIllIlll((int)Math.floor(var1) - this.blu, (int)Math.floor(var3) - this.blv);
   }

   public double II1Il11I11lIlII1I1l11lIlIIl1l(double var1, double var3) {
      return this.lIlII1lIlIllI1lIIl1IIIIll1l((int)Math.floor(var1), (int)Math.floor(var3));
   }

   public double lIlII1lIlIllI1lIIl1IIIIll1l(int var1, int var2) {
      int var3 = var1 - this.blu;
      int var4 = var2 - this.blv;
      return var3 >= -this.blw && var3 <= this.blw && var4 >= -this.blw && var4 <= this.blw ? this.blz[this.kPWf5t(var3, var4)] : Double.NEGATIVE_INFINITY;
   }

   public double IlII1111lllIlllIlllII(int var1, int var2) {
      int var3 = var1 - this.blu;
      int var4 = var2 - this.blv;
      return var3 >= -this.blw && var3 <= this.blw && var4 >= -this.blw && var4 <= this.blw ? this.blA[this.kPWf5t(var3, var4)] : Double.NEGATIVE_INFINITY;
   }

   public boolean IIlI11IIIIl111lIl(double var1, double var3, double var5) {
      double var7 = this.II1Il11I11lIlII1I1l11lIlIIl1l(var1, var5);
      return var7 == Double.NEGATIVE_INFINITY || var3 >= var7 - 0.95;
   }

   public double l11lllllIIIIIII1II1llI1II(int var1, int var2, int var3) {
      long var4 = this.lI1l1I111l1l1II11l11IllIlII * 1000003L + this.blu * 31L + this.blv * 961L + var1;
      if (var4 == this.blI) {
         return this.blJ;
      } else {
         this.blI = var4;
         int var6 = Math.max(1, var3 - var2 + 2);
         if (this.blK.length < var6) {
            this.blK = new int[var6];
         } else {
            Arrays.fill(this.blK, 0, var6, 0);
         }

         int var7 = Math.min(var1, this.blw);
         int var8 = var7 * var7;
         int var9 = 0;

         for (int var10 = -var7; var10 <= var7; var10++) {
            for (int var11 = -var7; var11 <= var7; var11++) {
               if (var10 * var10 + var11 * var11 <= var8) {
                  int var12 = this.kPWf5t(var10, var11);
                  double var13 = this.bly[var12];
                  if (var13 != Double.NEGATIVE_INFINITY && !this.blC[var12]) {
                     int var15 = Math.clamp((long)((int)Math.floor(var13) - var2), 0, var6 - 1);
                     this.blK[var15]++;
                     var9++;
                  }
               }
            }
         }

         if (var9 < 16) {
            this.blJ = Double.NEGATIVE_INFINITY;
            return this.blJ;
         } else {
            int var16 = Math.max(1, var9 * 3 / 10);
            int var17 = 0;

            for (int var18 = 0; var18 < var6; var18++) {
               var17 += this.blK[var18];
               if (var17 >= var16) {
                  this.blJ = var2 + var18;
                  return this.blJ;
               }
            }

            this.blJ = Double.NEGATIVE_INFINITY;
            return this.blJ;
         }
      }
   }

   public void lIIl11l111lIIl1ll(ByteBuffer var1) {
      for (int var2 = -this.blw; var2 <= this.blw; var2++) {
         for (int var3 = -this.blw; var3 <= this.blw; var3++) {
            int var4 = this.kPWf5t(var3, var2);
            double var5 = this.blz[var4];
            int var7 = var5 == Double.NEGATIVE_INFINITY ? 0 : (int)Math.max(1L, Math.min(65535L, Math.round((var5 - -128.0) * 64.0)));
            var1.put((byte)(var7 >>> 8));
            var1.put((byte)var7);
            var1.put((byte)(this.blD[var4] ? 255 : 0));
            var1.put((byte)-1);
         }
      }
   }

   public int kPWf5t(int var1, int var2) {
      return (var1 + this.blw) * this.blx + var2 + this.blw;
   }

   public int stride() {
      return this.blx;
   }

   public double[] rawHeights() {
      return this.bly;
   }

   public double[] rawSkyHeights() {
      return this.blz;
   }

   public boolean[] rawOpen() {
      return this.blB;
   }

   public boolean[] rawCanopy() {
      return this.blC;
   }

   public float[] rawEmissive() {
      return this.blE;
   }

   public byte[] rawLight() {
      return this.blF;
   }

   @Environment(EnvType.CLIENT)
   public static final class BoxScanner implements BoxConsumer {
      public double maxY = -1.0;

      public void consume(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
         if (minX <= 1.0E-4 && minZ <= 1.0E-4 && maxX >= 0.9999 && maxZ >= 0.9999 && maxY > this.maxY) {
            this.maxY = maxY;
         }
      }
   }
}
