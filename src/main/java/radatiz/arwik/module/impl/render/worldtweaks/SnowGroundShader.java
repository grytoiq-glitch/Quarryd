package radatiz.arwik.module.impl.render.worldtweaks;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import radatiz.arwik.utils.render.zenith.ZenithCustomShader;
import radatiz.arwik.utils.render.zenith.ZenithFrustumCapture;
import radatiz.arwik.utils.render.zenith.ZenithGpuMesh;
import radatiz.arwik.utils.render.zenith.ZenithImmediateDraw;
import radatiz.arwik.utils.render.zenith.ZenithPipelineCache;
import radatiz.arwik.utils.render.zenith.ZenithRenderState;
import radatiz.arwik.utils.render.zenith.ZenithShaderEntry;
import radatiz.arwik.utils.render.zenith.ZenithUniformHandle;

@Environment(EnvType.CLIENT)
public final class SnowGroundShader {
   public static ZenithShaderEntry baZ;
   public static boolean bba = true;
   public static float[] aUv = new float[6144];
   public static int[] apA = new int[2048];
   public static int baV;
   public static final int bbb = 16;
   public static final int bbc = 10;
   public static final int bbd = 80;
   public static final SnowGroundShader.II1Il11l111II11IIl[] bbe = new SnowGroundShader.II1Il11l111II11IIl[100];
   public static double bbf;
   public static double bbg;
   public static double bbh;
   public static int bbi;
   public static int[] bbj = new int[512];
   public static int[] bbk = new int[512];
   public static final int[] bbl = new int[100];
   public static final int[] bbm = new int[100];
   public static final int[] bbn = new int[100];
   public static double bbo;
   public static double bbp;
   public static double bbq;
   public static boolean bbr;
   public static boolean bbs;
   public static final double bbt = 24.0;
   public static boolean bbu;
   public static double bbv;
   public static double bbw;
   public static double bbx;
   public static BufferAllocator allocator;
   public static final Matrix4f bby = new Matrix4f();
   public static final Matrix4f bbz = new Matrix4f();
   public static final float[] bbA = new float[16];
   public static final List<ZenithGpuMesh> bbB = new ArrayList<>(100);
   public static boolean IIIIlI1I1l11III1IIl1IlIIlIIll;
   public static boolean bbC;
   public static final double bbD = 256.0;
   public static double aGo;
   public static double aGp;
   public static double aGq;
   public static float bbE;
   public static float bbF;
   public static float bbG;
   public static float bbH = 24.0F;
   public static float bbI = 1.0F;
   public static float bbJ = 0.6F;
   public static float bbK = 0.19F;
   public static float bbL = 0.3F;
   public static float bbM = 1.0F;
   public static float[] bbN = new float[]{0.3F, 0.9F, 0.3F};
   public static float[] bbO = new float[]{1.0F, 0.98F, 0.94F};
   public static float[] bbP = new float[]{0.52F, 0.56F, 0.62F};
   public static ZenithShaderEntry cachedHandleShader;
   public static ZenithUniformHandle hOrigin;
   public static ZenithUniformHandle hSunDir;
   public static ZenithUniformHandle hSunColor;
   public static ZenithUniformHandle hSkyColor;
   public static ZenithUniformHandle hGrainScale;
   public static ZenithUniformHandle hGrainStrength;
   public static ZenithUniformHandle hCrustAmount;
   public static ZenithUniformHandle hSparkleAmount;
   public static ZenithUniformHandle hWetness;
   public static ZenithUniformHandle hSheen;
   public static ZenithUniformHandle hWrapPeriod;
   public static ZenithUniformHandle hInverseView;

   public static void l1ll1IIlllI() {
      if (baZ == null) {
         baZ = new ZenithShaderEntry(Identifier.of("zenith", "snow/data"), VertexFormats.POSITION_COLOR);
      }
   }

   public static boolean I1I1IIII1IlIl11llIIIII1I11lI1I() {
      return bba;
   }

   public static boolean IlIl1ll1Il11lI11I1Il() {
      bba = !bba;
      return bba;
   }

   public static String lII1Il1l1I11II1() {
      if (baZ == null) {
         return "программа не создана";
      } else if (baZ.aZh != null) {
         return baZ.aZh;
      } else {
         try {
            if (!ZenithPipelineCache.I1I1lI111lII1(baZ.IIll1III11Il())) {
               return "исходники шейдера не прочитаны";
            } else {
               return baZ.llIllIlIIIlIl1I1l1l("Origin") ? "ок" : "юниформ Origin не найден";
            }
         } catch (RuntimeException var1) {
            return "программа не загрузилась: " + var1;
         }
      }
   }

   public static boolean lIlIl1111lI1I11llIl1() {
      if (!bbC) {
         IIIIlI1I1l11III1IIl1IlIIlIIll = TARjDJq4f();
         bbC = true;
      }

      return IIIIlI1I1l11III1IIl1IlIIlIIll;
   }

   public static boolean TARjDJq4f() {
      if (baZ != null && baZ.aZh == null) {
         try {
            return ZenithPipelineCache.I1I1lI111lII1(baZ.IIll1III11Il()) && baZ.llIllIlIIIlIl1I1l1l("Origin");
         } catch (RuntimeException var1) {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void II1Il11l111II11IIl(Vec3d var0, WeatherPreset var1, float var2) {
      aGo = var0.x;
      aGp = var0.y;
      aGq = var0.z;
      baV = 0;
      bbr = false;
      bbC = false;
      float var3 = (float)Math.sqrt(var1.bim[0] * var1.bim[0] + var1.bim[1] * var1.bim[1] + var1.bim[2] * var1.bim[2]);
      if (var3 < 1.0E-5F) {
         var3 = 1.0F;
      }

      bbN[0] = var1.bim[0] / var3;
      bbN[1] = var1.bim[1] / var3;
      bbN[2] = var1.bim[2] / var3;
      System.arraycopy(var1.bin, 0, bbO, 0, 3);
      float var4 = (var1.bij[0] + var1.bik[0]) * 0.5F + 0.16F;
      float var5 = (var1.bij[1] + var1.bik[1]) * 0.5F + 0.16F;
      float var6 = (var1.bij[2] + var1.bik[2]) * 0.5F + 0.17F;
      float var7 = var4 * 0.2126F + var5 * 0.7152F + var6 * 0.0722F;
      var4 = var7 * 0.97F + (var4 - var7) * 0.3F;
      var5 = var7 * 0.99F + (var5 - var7) * 0.3F;
      var6 = var7 * 1.04F + (var6 - var7) * 0.3F;
      float var8 = Math.clamp(var1.bjh, 0.0F, 1.0F);
      if (var8 > 0.0F) {
         float var9 = (var1.biH >> 16 & 0xFF) / 255.0F;
         float var10 = (var1.biH >> 8 & 0xFF) / 255.0F;
         float var11 = (var1.biH & 0xFF) / 255.0F;
         var4 += (var9 - var4) * var8;
         var5 += (var10 - var5) * var8;
         var6 += (var11 - var6) * var8;
      }

      bbP[0] = var4;
      bbP[1] = var5;
      bbP[2] = var6;
      bbL = var2;
   }

   public static void III1IIIlIl11l111ll1l() {
      JpgCoK();
      baV = 0;
      bbr = true;
      bbs = false;
   }

   public static void JpgCoK() {
      double var0 = Math.floor(aGo);
      double var2 = Math.floor(aGp);
      double var4 = Math.floor(aGq);
      if (!bbu || Math.abs(var0 - bbv) > 24.0 || Math.abs(var2 - bbw) > 24.0 || Math.abs(var4 - bbx) > 24.0) {
         bbv = var0;
         bbw = var2;
         bbx = var4;
         bbu = true;
      }

      bbo = bbv;
      bbp = bbw;
      bbq = bbx;
   }

   public static void l1I1IlllIlI(
      double var0,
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
      int var24,
      int var25,
      int var26,
      int var27
   ) {
      if (!bbr) {
         JpgCoK();
         bbr = true;
      }

      AuxiwfMfIQP(baV + 1);
      int var28 = baV * 12;
      aUv[var28] = (float)(var0 - bbo);
      aUv[var28 + 1] = (float)(var2 - bbp);
      aUv[var28 + 2] = (float)(var4 - bbq);
      aUv[var28 + 3] = (float)(var6 - bbo);
      aUv[var28 + 4] = (float)(var8 - bbp);
      aUv[var28 + 5] = (float)(var10 - bbq);
      aUv[var28 + 6] = (float)(var12 - bbo);
      aUv[var28 + 7] = (float)(var14 - bbp);
      aUv[var28 + 8] = (float)(var16 - bbq);
      aUv[var28 + 9] = (float)(var18 - bbo);
      aUv[var28 + 10] = (float)(var20 - bbp);
      aUv[var28 + 11] = (float)(var22 - bbq);
      int var29 = baV * 4;
      apA[var29] = var24;
      apA[var29 + 1] = var25;
      apA[var29 + 2] = var26;
      apA[var29 + 3] = var27;
      bbj[baV] = Tztfn2Ua(aUv[var28], aUv[var28 + 2]);
      baV++;
   }

   public static int Tztfn2Ua(float var0, float var1) {
      int var2 = Math.clamp((long)((int)Math.floor((var0 + 80.0F) / 16.0F)), 0, 9);
      int var3 = Math.clamp((long)((int)Math.floor((var1 + 80.0F) / 16.0F)), 0, 9);
      return var3 * 10 + var2;
   }

   public static boolean isEmpty() {
      return baV == 0;
   }

   public static void l1lll11l1l(MatrixStack var0) {
      if (bbr) {
         IJLoJRMQpkV();
      }

      if (bbi != 0 && lIlIl1111lI1I11llIl1()) {
         ZenithShaderEntry var12 = baZ.l111l11l1lll1I111llI1l1Il1lll();
         if (var12 == null) {
            baV = 0;
         } else {
            bbE = (float)i2VnOk(aGo);
            bbF = (float)i2VnOk(aGp);
            bbG = (float)i2VnOk(aGq);
            HPkQAXCpd2(var12);
            if (hOrigin != null) {
               hOrigin.Illlll11I11I1IllI1l1II1I111(bbE, bbF, bbG);
            }

            if (hSunDir != null) {
               hSunDir.Illlll11I11I1IllI1l1II1I111(bbN[0], bbN[1], bbN[2]);
            }

            if (hSunColor != null) {
               hSunColor.Illlll11I11I1IllI1l1II1I111(bbO[0], bbO[1], bbO[2]);
            }

            if (hSkyColor != null) {
               hSkyColor.Illlll11I11I1IllI1l1II1I111(bbP[0], bbP[1], bbP[2]);
            }

            if (hGrainScale != null) {
               hGrainScale.Illll1l1l1Il(bbH);
            }

            if (hGrainStrength != null) {
               hGrainStrength.Illll1l1l1Il(bbI);
            }

            if (hCrustAmount != null) {
               hCrustAmount.Illll1l1l1Il(bbJ);
            }

            if (hSparkleAmount != null) {
               hSparkleAmount.Illll1l1l1Il(bbK);
            }

            if (hWetness != null) {
               hWetness.Illll1l1l1Il(bbL);
            }

            if (hSheen != null) {
               hSheen.Illll1l1l1Il(bbM);
            }

            if (hWrapPeriod != null) {
               hWrapPeriod.Illll1l1l1Il((float)(256.0 * bbH));
            }

            ZenithRenderState.I1lll11lI1ll1IIllIIl1111();
            ZenithRenderState.I1lIIllI1l11I1();
            ZenithRenderState.lII1lI1Il1l11II1III1Il1I();
            ZenithRenderState.l1IIllII1ll();
            ZenithRenderState.IlllI1l1llII1II1II1llllII1I1l(true);
            float var2 = (float)(bbf - aGo);
            float var3 = (float)(bbg - aGp);
            float var4 = (float)(bbh - aGq);
            Matrix4f var5 = bby.set(var0.peek().getPositionMatrix()).translate(var2, var3, var4);
            if (hInverseView != null) {
               bbz.translation(var2, var3, var4).get(bbA);
               hInverseView.IIl1Il1lI1lIl111lIll1lllI11ll(bbA);
            }

            Frustum var6 = ZenithFrustumCapture.IIII1l1I11l1Il1IlII();
            List<ZenithGpuMesh> var7 = bbB;
            var7.clear();

            for (SnowGroundShader.II1Il11l111II11IIl var11 : bbe) {
               if (var11 != null
                  && var11.baV != 0
                  && var11.bbQ != null
                  && !var11.bbQ.isEmpty()
                  && (var6 == null || var6.isVisible(var11.tUiUESerH(bbf, bbg, bbh)))) {
                  var7.add(var11.bbQ);
               }
            }

            if (!var7.isEmpty()) {
               RenderPipeline var13 = baZ.II1Il11l111II11IIl(VertexFormats.POSITION_COLOR, DrawMode.QUADS, ZenithRenderState.l1I1IIIllII1IlII1lII());
               if (var13 != null) {
                  ZenithGpuMesh.II1Il11l111II11IIl(var7, var13, var5, null, baZ.IlIlII1ll1lII1I());
               }

               var7.clear();
            }

            ZenithImmediateDraw.II1Il11l111II11IIl((ZenithCustomShader)null);
            ZenithRenderState.ll1II1IlII1();
            ZenithRenderState.l11I11II1lIl1IIllI1I1l111();
            baV = 0;
         }
      } else {
         baV = 0;
      }
   }

   public static void IJLoJRMQpkV() {
      bbr = false;
      bbs = true;
      if (baV == 0) {
         Zm7n8ARPQ();
      } else {
         for (SnowGroundShader.II1Il11l111II11IIl var3 : bbe) {
            if (var3 != null) {
               var3.baV = 0;
            }
         }

         int[] var4 = bbn;
         Arrays.fill(var4, 0);

         for (int var5 = 0; var5 < baV; var5++) {
            var4[bbj[var5]]++;
         }

         if (bbk.length < baV) {
            bbk = new int[Math.max(baV, bbk.length * 2)];
         }

         int var6 = 0;

         for (int var7 = 0; var7 < var4.length; var7++) {
            bbl[var7] = var6;
            var6 += var4[var7];
         }

         System.arraycopy(bbl, 0, bbm, 0, var4.length);
         int var8 = 0;

         while (var8 < baV) {
            bbk[bbm[bbj[var8]]++] = var8++;
         }

         for (int var9 = 0; var9 < var4.length; var9++) {
            if (var4[var9] > 0) {
               YjnbilvfX(var9, bbl[var9], var4[var9]);
            }
         }

         bbf = bbo;
         bbg = bbp;
         bbh = bbq;
         bbi = baV;
      }
   }

   public static void YjnbilvfX(int var0, int var1, int var2) {
      SnowGroundShader.II1Il11l111II11IIl var3 = bbe[var0];
      if (var3 == null) {
         var3 = new SnowGroundShader.II1Il11l111II11IIl();
         bbe[var0] = var3;
      }

      if (var3.bbQ == null) {
         var3.bbQ = new ZenithGpuMesh("zenith snow tile " + var0);
      }

      if (var3.VEMlquEup7(bbk, var1, var2) && !var3.bbQ.isEmpty()) {
         var3.baV = var2;
      } else {
         var3.bbR = 0;
         var3.xBfLGWa4();
         if (allocator == null) {
            allocator = new BufferAllocator(262144);
         }

         allocator.reset();
         BufferBuilder var4 = new BufferBuilder(allocator, DrawMode.QUADS, VertexFormats.POSITION_COLOR);

         for (int var5 = var1; var5 < var1 + var2; var5++) {
            int var6 = bbk[var5];
            int var7 = var6 * 12;
            int var8 = var6 * 4;

            for (int var9 = 0; var9 < 4; var9++) {
               float var10 = aUv[var7 + var9 * 3];
               float var11 = aUv[var7 + var9 * 3 + 1];
               float var12 = aUv[var7 + var9 * 3 + 2];
               var3.ZtulzoQbr2(var10, var11, var12);
               var4.vertex(var10, var11, var12).color(apA[var8 + var9]);
            }
         }

         BuiltBuffer var13 = var4.endNullable();
         if (var13 != null) {
            var3.bbQ.l1I1IlllIlI(var13);
            var3.baV = var2;
            var3.lySazQ(bbk, var1, var2);
         }
      }
   }

   public static void Zm7n8ARPQ() {
      bbi = 0;

      for (SnowGroundShader.II1Il11l111II11IIl var3 : bbe) {
         if (var3 != null) {
            var3.baV = 0;
         }
      }
   }

   public static void I1l11IlIl1Ill11111I() {
      bbi = 0;
      bbr = false;
      baV = 0;
      bbs = false;
   }

   public static boolean Illl11IIIllI1111l1lII() {
      return bbs;
   }

   public static double i2VnOk(double var0) {
      return var0 - Math.floor(var0 / 256.0) * 256.0;
   }

   public static void l1Illl1lllllll1l1l1l1IlI11l1(float var0) {
      bbM = Math.clamp(var0, 0.0F, 2.5F);
   }

   public static void I1lll11Il1l1lIllIll(float var0, float var1, float var2, float var3) {
      bbH = Math.max(1.0F, (float)Math.round(var0));
      bbI = var1;
      bbJ = var2;
      bbK = var3;
   }

   public static void HPkQAXCpd2(ZenithShaderEntry shader) {
      if (cachedHandleShader != shader) {
         cachedHandleShader = shader;
         hOrigin = shader.l1l11Il1l11IlllIIllI("Origin");
         hSunDir = shader.l1l11Il1l11IlllIIllI("SunDir");
         hSunColor = shader.l1l11Il1l11IlllIIllI("SunColor");
         hSkyColor = shader.l1l11Il1l11IlllIIllI("SkyColor");
         hGrainScale = shader.l1l11Il1l11IlllIIllI("GrainScale");
         hGrainStrength = shader.l1l11Il1l11IlllIIllI("GrainStrength");
         hCrustAmount = shader.l1l11Il1l11IlllIIllI("CrustAmount");
         hSparkleAmount = shader.l1l11Il1l11IlllIIllI("SparkleAmount");
         hWetness = shader.l1l11Il1l11IlllIIllI("Wetness");
         hSheen = shader.l1l11Il1l11IlllIIllI("Sheen");
         hWrapPeriod = shader.l1l11Il1l11IlllIIllI("WrapPeriod");
         hInverseView = shader.l1l11Il1l11IlllIIllI("InverseView");
      }
   }

   public static void AuxiwfMfIQP(int var0) {
      if (var0 * 12 > aUv.length) {
         float[] var1 = new float[Math.max(aUv.length * 2, var0 * 12)];
         int[] var2 = new int[Math.max(apA.length * 2, var0 * 4)];
         int[] var3 = new int[Math.max(bbj.length * 2, var0)];
         System.arraycopy(aUv, 0, var1, 0, baV * 12);
         System.arraycopy(apA, 0, var2, 0, baV * 4);
         System.arraycopy(bbj, 0, var3, 0, baV);
         aUv = var1;
         apA = var2;
         bbj = var3;
      }
   }

   @Environment(EnvType.CLIENT)
   public static final class II1Il11l111II11IIl {
      public ZenithGpuMesh bbQ;
      public int baV;
      public float IlIII1lIll1lIlIIIllllll;
      public float llIll11I1111ll11lIl1lll11I;
      public float IllI1III1IllllII11l11lI1llI1lI;
      public float lIlIIl111lII1IlIl1llIIIlIl1;
      public float llII1lI1I1l1l1lll;
      public float II1Illll1IlIlIlI1IlI1I;
      public int bbR;
      public int[] bbS = new int[0];
      public int[] bbT = new int[0];
      public Box cachedWorldBox;
      public double cachedOriginX = Double.NaN;
      public double cachedOriginY = Double.NaN;
      public double cachedOriginZ = Double.NaN;

      public Box tUiUESerH(double ox, double oy, double oz) {
         if (this.cachedWorldBox == null || ox != this.cachedOriginX || oy != this.cachedOriginY || oz != this.cachedOriginZ) {
            this.cachedOriginX = ox;
            this.cachedOriginY = oy;
            this.cachedOriginZ = oz;
            this.cachedWorldBox = new Box(
               ox + this.IlIII1lIll1lIlIIIllllll,
               oy + this.llIll11I1111ll11lIl1lll11I,
               oz + this.IllI1III1IllllII11l11lI1llI1lI,
               ox + this.lIlIIl111lII1IlIl1llIIIlIl1,
               oy + this.llII1lI1I1l1l1lll,
               oz + this.II1Illll1IlIlIlI1IlI1I
            );
         }

         return this.cachedWorldBox;
      }

      public boolean VEMlquEup7(int[] var1, int var2, int var3) {
         if (this.bbR != var3) {
            return false;
         } else {
            int[] var4 = this.bbS;
            int[] var5 = this.bbT;

            for (int var6 = 0; var6 < var3; var6++) {
               int var7 = var1[var2 + var6];
               int var8 = var7 * 12;
               int var9 = var7 * 4;
               int var10 = var6 * 12;
               int var11 = var6 * 4;

               for (int var12 = 0; var12 < 12; var12++) {
                  if (Float.floatToRawIntBits(SnowGroundShader.aUv[var8 + var12]) != var4[var10 + var12]) {
                     return false;
                  }
               }

               for (int var13 = 0; var13 < 4; var13++) {
                  if (SnowGroundShader.apA[var9 + var13] != var5[var11 + var13]) {
                     return false;
                  }
               }
            }

            return true;
         }
      }

      public void lySazQ(int[] var1, int var2, int var3) {
         if (this.bbS.length < var3 * 12) {
            this.bbS = new int[Math.max(var3 * 12, this.bbS.length * 2)];
            this.bbT = new int[Math.max(var3 * 4, this.bbT.length * 2)];
         }

         for (int var4 = 0; var4 < var3; var4++) {
            int var5 = var1[var2 + var4];
            int var6 = var5 * 12;
            int var7 = var5 * 4;

            for (int var8 = 0; var8 < 12; var8++) {
               this.bbS[var4 * 12 + var8] = Float.floatToRawIntBits(SnowGroundShader.aUv[var6 + var8]);
            }

            System.arraycopy(SnowGroundShader.apA, var7, this.bbT, var4 * 4, 4);
         }

         this.bbR = var3;
      }

      public void xBfLGWa4() {
         this.cachedWorldBox = null;
         this.IlIII1lIll1lIlIIIllllll = Float.MAX_VALUE;
         this.llIll11I1111ll11lIl1lll11I = Float.MAX_VALUE;
         this.IllI1III1IllllII11l11lI1llI1lI = Float.MAX_VALUE;
         this.lIlIIl111lII1IlIl1llIIIlIl1 = -Float.MAX_VALUE;
         this.llII1lI1I1l1l1lll = -Float.MAX_VALUE;
         this.II1Illll1IlIlIlI1IlI1I = -Float.MAX_VALUE;
      }

      public void ZtulzoQbr2(float var1, float var2, float var3) {
         if (var1 < this.IlIII1lIll1lIlIIIllllll) {
            this.IlIII1lIll1lIlIIIllllll = var1;
         }

         if (var2 < this.llIll11I1111ll11lIl1lll11I) {
            this.llIll11I1111ll11lIl1lll11I = var2;
         }

         if (var3 < this.IllI1III1IllllII11l11lI1llI1lI) {
            this.IllI1III1IllllII11l11lI1llI1lI = var3;
         }

         if (var1 > this.lIlIIl111lII1IlIl1llIIIlIl1) {
            this.lIlIIl111lII1IlIl1llIIIlIl1 = var1;
         }

         if (var2 > this.llII1lI1I1l1l1lll) {
            this.llII1lI1I1l1l1lll = var2;
         }

         if (var3 > this.II1Illll1IlIlIlI1IlI1I) {
            this.II1Illll1IlIlIlI1IlI1I = var3;
         }
      }
   }
}
