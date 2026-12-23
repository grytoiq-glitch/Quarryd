package radatiz.arwik.utils.render.zenith;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public final class ZenithRenderState {
   public static final ZenithRenderState.II1Il11l111II11IIl[] aUN = new ZenithRenderState.II1Il11l111II11IIl[0];
   public static volatile ZenithRenderState.II1Il11l111II11IIl[] aUO = aUN;
   public static ZenithRenderState.II1Il11l111II11IIl aUP;
   public static final int aUQ = 256;
   public static final boolean aUR = SourceFactor.values().length <= 16 && DestFactor.values().length <= 16 && DepthTestFunction.values().length <= 8;
   public static boolean aUS;
   public static SourceFactor aUT = SourceFactor.SRC_ALPHA;
   public static DestFactor aUU = DestFactor.ONE_MINUS_SRC_ALPHA;
   public static SourceFactor aUV = SourceFactor.ONE;
   public static DestFactor aUW = DestFactor.ZERO;
   public static boolean aUXX = true;
   public static DepthTestFunction aUY = DepthTestFunction.LEQUAL_DEPTH_TEST;
   public static boolean aUZ = true;
   public static boolean aVa;
   public static float aVb = 1.0F;
   public static float aVc = 1.0F;
   public static float aVd = 1.0F;
   public static float alpha = 1.0F;
   public static final GpuTextureView[] aVe = new GpuTextureView[8];
   public static final FilterMode[] aVf = new FilterMode[8];
   @Nullable
   public static String aVg;
   public static float aVh = 1.0F;
   public static boolean aVi = true;
   public static boolean aVj = true;

   public static ZenithRenderState.IllI1l1l1 gjJWgVi(
      boolean var0, SourceFactor var1, DestFactor var2, SourceFactor var3, DestFactor var4, boolean var5, DepthTestFunction var6, boolean var7
   ) {
      if (aUR && var1 != null && var2 != null && var3 != null && var4 != null && var6 != null) {
         int var8 = (var0 ? 1 : 0)
            | var1.ordinal() << 1
            | var2.ordinal() << 5
            | var3.ordinal() << 9
            | var4.ordinal() << 13
            | (var5 ? 131072 : 0)
            | var6.ordinal() << 18
            | (var7 ? 2097152 : 0);
         ZenithRenderState.II1Il11l111II11IIl var9 = aUP;
         if (var9 != null && var9.bits == var8) {
            return var9.state;
         } else {
            ZenithRenderState.II1Il11l111II11IIl[] var10 = aUO;

            for (ZenithRenderState.II1Il11l111II11IIl var14 : var10) {
               if (var14.bits == var8) {
                  aUP = var14;
                  return var14.state;
               }
            }

            ZenithRenderState.IllI1l1l1 var20 = new ZenithRenderState.IllI1l1l1(var0, var1, var2, var3, var4, var5, var6, var7);
            if (var10.length >= 256) {
               return var20;
            } else {
               synchronized (ZenithRenderState.class) {
                  ZenithRenderState.II1Il11l111II11IIl[] var22 = aUO;

                  for (ZenithRenderState.II1Il11l111II11IIl var17 : var22) {
                     if (var17.bits == var8) {
                        return var17.state;
                     }
                  }

                  ZenithRenderState.II1Il11l111II11IIl[] var24 = Arrays.copyOf(var22, var22.length + 1);
                  var24[var22.length] = new ZenithRenderState.II1Il11l111II11IIl(var8, var20);
                  aUO = var24;
                  aUP = var24[var22.length];
                  return var20;
               }
            }
         }
      } else {
         return new ZenithRenderState.IllI1l1l1(var0, var1, var2, var3, var4, var5, var6, var7);
      }
   }

   public static void I1lll11lI1ll1IIllIIl1111() {
      aUS = true;
   }

   public static void l11I11II1lIl1IIllI1I1l111() {
      aUS = false;
   }

   public static void I1lIIllI1l11I1() {
      II1Il11l111II11IIl(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
   }

   public static void II1Il11l111II11IIl(SourceFactor var0, DestFactor var1) {
      II1Il11l111II11IIl(var0, var1, var0, var1);
   }

   public static void II1Il11l111II11IIl(SourceFactor var0, DestFactor var1, SourceFactor var2, DestFactor var3) {
      aUT = var0;
      aUU = var1;
      aUV = var2;
      aUW = var3;
   }

   public static void ll1II1IlII1() {
      aUXX = true;
   }

   public static void lII1lI1Il1l11II1III1Il1I() {
      aUXX = false;
   }

   public static void l1IIllII1ll() {
      aUY = DepthTestFunction.LEQUAL_DEPTH_TEST;
      aVa = true;
   }

   public static void I111I1lIIIIl1I111l1l1llIl1() {
      aUY = DepthTestFunction.NO_DEPTH_TEST;
      aVa = false;
   }

   public static void II1Il11l111II11IIl(DepthTestFunction var0) {
      aUY = var0;
      aVa = var0 != DepthTestFunction.NO_DEPTH_TEST;
   }

   public static boolean l1I1Il1ll1l11() {
      return aVa;
   }

   public static void llIl11l1111lI11IlIl() {
      aVa = false;
   }

   public static void IlllI1l1llII1II1II1llllII1I1l(boolean var0) {
      aUZ = var0;
   }

   public static void IIlIlllIIllIl1IlIl1I11I1II(float var0, float var1, float var2, float var3) {
      aVb = var0;
      aVc = var1;
      aVd = var2;
      alpha = var3;
   }

   public static void lIllIllllIlI1I1l1lIl1I1ll() {
      IIlIlllIIllIl1IlIl1I11I1II(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public static float[] IllIIlI1lIIlI1I() {
      return new float[]{aVb, aVc, aVd, alpha};
   }

   public static float lI11ll1l1111l1II() {
      return aVb;
   }

   public static float Illl1l1IlIlIIlI1I1I1lllI1ll111() {
      return aVc;
   }

   public static float Ill1lI11l1l1IIlIII1ll1II1I() {
      return aVd;
   }

   public static float l11lI1IIIII11l1II1I1l1l1I1() {
      return alpha;
   }

   public static boolean lI1llIlI1IIIlIlI1lII1lII111() {
      return aVb == 1.0F && aVc == 1.0F && aVd == 1.0F && alpha == 1.0F;
   }

   public static void II1Il11l111II11IIl(int var0, @Nullable GpuTextureView var1) {
      II1Il11l111II11IIl(var0, var1, FilterMode.NEAREST);
   }

   public static void II1Il11l111II11IIl(int var0, @Nullable GpuTextureView var1, FilterMode var2) {
      if (var0 >= 0 && var0 < aVe.length) {
         aVe[var0] = var1;
         aVf[var0] = var2;
      }
   }

   public static void l1I1IlllIlI(int var0, @Nullable GpuTextureView var1) {
      II1Il11l111II11IIl(var0, var1, FilterMode.LINEAR);
   }

   public static void II1Il11l111II11IIl(int var0, @Nullable Identifier var1) {
      II1Il11l111II11IIl(var0, ZenithTextureFilters.l11II1IIl1IIlIll1IIl(var1), ZenithTextureFilters.IIl1IlII1III1IIl1IIl(var1));
   }

   public static void II1Il11l111II11IIl(int var0, @Nullable AbstractTexture var1) {
      II1Il11l111II11IIl(var0, ZenithTextureFilters.l1I1IlllIlI(var1));
   }

   public static void l1111IlIlIII1ll1I(int var0, int var1) {
      II1Il11l111II11IIl(var0, (GpuTextureView)null);
   }

   public static void llIllll1I1I11IIII1II11Il(int var0) {
      II1Il11l111II11IIl(var0, (GpuTextureView)null);
   }

   @Nullable
   public static GpuTextureView Ill11lI1lIlllIl(int var0) {
      return var0 >= 0 && var0 < aVe.length ? aVe[var0] : null;
   }

   public static FilterMode IIl11IIII1(int var0) {
      FilterMode var1 = var0 >= 0 && var0 < aVf.length ? aVf[var0] : null;
      return var1 != null ? var1 : FilterMode.NEAREST;
   }

   public static GpuSampler II1lIIlIII1(int var0) {
      FilterMode var1 = IIl11IIII1(var0);
      AddressMode var2 = ZenithTextureFilters.II1Il11l111II11IIl(Ill11lI1lIlllIl(var0));
      return RenderSystem.getSamplerCache().get(var2, var2, var1, var1, false);
   }

   public static void lIlllI1IIl11IllI11llllIIlI1IIl() {
      Arrays.fill(aVe, null);
      Arrays.fill(aVf, null);
   }

   public static void setShader(String var0) {
      aVg = var0;
   }

   @Nullable
   public static String IIlll1lI1111llll() {
      return aVg;
   }

   public static void lI1IlI11I1lIII1l11llIllI11l1I() {
      aVg = null;
   }

   public static void I1I1lI111lII1(int var0, int var1, int var2, int var3) {
      RenderSystem.enableScissorForRenderTypeDraws(var0, var1, var2, var3);
   }

   public static void I11II1l11l1lIIll1() {
      RenderSystem.disableScissorForRenderTypeDraws();
   }

   public static void I1l11l1lI1l1I(float var0) {
      aVh = var0;
   }

   public static float lII111lllIl1Il1I1IIlllI() {
      return aVh;
   }

   public static void II1Il11l111II11IIl(boolean var0, boolean var1, boolean var2, boolean var3) {
      aVi = var0 || var1 || var2;
      aVj = var3;
   }

   public static boolean ll1IIll1lIl1lll1IlI11111() {
      return aVi;
   }

   public static boolean I1IIl11Il1II1l1IlIlI1I1ll1IIII() {
      return aVj;
   }

   public static ZenithRenderState.IllI1l1l1 l1I1IIIllII1IlII1lII() {
      return gjJWgVi(aUS, aUT, aUU, aUV, aUW, aUXX, aUY, aUZ);
   }

   public static void IllI1l1l1(ZenithRenderState.IllI1l1l1 var0) {
      aUS = var0.blend();
      aUT = var0.srcColor();
      aUU = var0.dstColor();
      aUV = var0.srcAlpha();
      aUW = var0.dstAlpha();
      aUXX = var0.cull();
      aUY = var0.depthTest();
      aUZ = var0.depthWrite();
   }

   public static ZenithRenderState.l1I1IlllIlI IIII111IlI() {
      return new ZenithRenderState.l1I1IlllIlI(l1I1IIIllII1IlII1lII(), aVa, IllIIlI1lIIlI1I(), (GpuTextureView[])aVe.clone(), (FilterMode[])aVf.clone());
   }

   public static void II1Il11l111II11IIl(ZenithRenderState.l1I1IlllIlI var0) {
      IllI1l1l1(var0.state());
      aVa = var0.depthRequested();
      IIlIlllIIllIl1IlIl1I11I1II(var0.color()[0], var0.color()[1], var0.color()[2], var0.color()[3]);
      System.arraycopy(var0.textures(), 0, aVe, 0, aVe.length);
      System.arraycopy(var0.filters(), 0, aVf, 0, aVf.length);
   }

   public static void reset() {
      aVa = false;
      aUS = false;
      aUXX = true;
      aUY = DepthTestFunction.LEQUAL_DEPTH_TEST;
      aUZ = true;
      I1lIIllI1l11I1();
      lIllIllllIlI1I1l1lIl1I1ll();
      lIlllI1IIl11IllI11llllIIlI1IIl();
   }

   @Environment(EnvType.CLIENT)
   public record II1Il11l111II11IIl(int bits, ZenithRenderState.IllI1l1l1 state) {
   }

   @Environment(EnvType.CLIENT)
   public record IllI1l1l1(
      boolean blend,
      SourceFactor srcColor,
      DestFactor dstColor,
      SourceFactor srcAlpha,
      DestFactor dstAlpha,
      boolean cull,
      DepthTestFunction depthTest,
      boolean depthWrite
   ) {

      public BlendFunction lI111Illl111lll1l1I() {
         return this.blend ? new BlendFunction(this.srcColor, this.dstColor, this.srcAlpha, this.dstAlpha) : null;
      }

      public ZenithRenderState.IllI1l1l1 I11I11lI1111ll111() {
         return ZenithRenderState.gjJWgVi(this.blend, this.srcColor, this.dstColor, this.srcAlpha, this.dstAlpha, false, DepthTestFunction.NO_DEPTH_TEST, false);
      }

      public ZenithRenderState.IllI1l1l1 l11lIl1lllIlI1lII1lI() {
         return ZenithRenderState.gjJWgVi(this.blend, this.srcColor, this.dstColor, this.srcAlpha, this.dstAlpha, false, this.depthTest, this.depthWrite);
      }
   }

   @Environment(EnvType.CLIENT)
   public record l1I1IlllIlI(ZenithRenderState.IllI1l1l1 state, boolean depthRequested, float[] color, GpuTextureView[] textures, FilterMode[] filters) {
   }
}
