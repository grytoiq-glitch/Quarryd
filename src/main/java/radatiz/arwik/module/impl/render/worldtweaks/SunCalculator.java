package radatiz.arwik.module.impl.render.worldtweaks;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class SunCalculator {
   public static final float bgZ = (float) (Math.PI * 2);
   public static final float bha = 0.55F;
   public static final float bhb = 0.06F;
   public static final float bhc = -0.38F;
   public static final float bhd = -0.06F;
   public final float bhe;
   public final float bhf;
   public final float bhg;
   public final float bhh;
   public final float bhi;
   public final float bhj;
   public final float[] bhk;
   public final float[] bhl;
   public final float bhm;
   public final float bhn;
   public final float bho;
   public final float bhp;
   public final float bhq;
   public final float bhr;
   public final boolean bhs;
   public final float bht;
   public final float bhu;
   public final float bhv;
   public final float bhw;
   public final float bhx;
   public static final float bhy = (float)Math.toDegrees(Math.asin(Math.cos(0.55F)));
   public static final SunCalculator.II1Il11l111II11IIl[] bhz = new SunCalculator.II1Il11l111II11IIl[]{
      new SunCalculator.II1Il11l111II11IIl(0.0F, 0.15F, 1.0F, 0.8F, 0.86F, 1.14F, 0.6F, 0.68F, 0.92F, 0.38F, 0.92F, 0.5F, 0.82F, 0.68F, 1.12F),
      new SunCalculator.II1Il11l111II11IIl(3.0F, 0.14F, 1.0F, 0.79F, 0.85F, 1.15F, 0.58F, 0.66F, 0.92F, 0.36F, 0.95F, 0.52F, 0.8F, 0.66F, 1.12F),
      new SunCalculator.II1Il11l111II11IIl(4.4F, 0.2F, 1.0F, 0.82F, 0.86F, 1.12F, 0.66F, 0.7F, 0.9F, 0.42F, 0.78F, 0.42F, 0.88F, 0.7F, 1.14F),
      new SunCalculator.II1Il11l111II11IIl(5.4F, 0.34F, 0.9F, 1.0F, 0.9F, 1.02F, 0.78F, 0.78F, 0.9F, 0.6F, 0.34F, 0.14F, 1.2F, 0.78F, 1.16F),
      new SunCalculator.II1Il11l111II11IIl(6.2F, 0.58F, 0.82F, 1.16F, 0.94F, 0.88F, 1.26F, 0.66F, 0.42F, 1.5F, 0.08F, 0.03F, 1.42F, 0.85F, 1.18F),
      new SunCalculator.II1Il11l111II11IIl(7.4F, 0.82F, 0.9F, 1.1F, 1.0F, 0.9F, 1.18F, 0.84F, 0.58F, 1.35F, 0.01F, 0.0F, 1.32F, 0.93F, 1.1F),
      new SunCalculator.II1Il11l111II11IIl(9.6F, 0.93F, 0.97F, 1.04F, 1.0F, 0.95F, 1.08F, 0.92F, 0.74F, 1.14F, 0.0F, 0.0F, 1.14F, 1.0F, 1.03F),
      new SunCalculator.II1Il11l111II11IIl(12.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.97F, 0.86F, 1.0F, 0.0F, 0.0F, 1.0F, 1.05F, 1.0F),
      new SunCalculator.II1Il11l111II11IIl(14.4F, 0.98F, 1.0F, 1.02F, 1.0F, 0.98F, 1.02F, 0.95F, 0.82F, 1.05F, 0.0F, 0.0F, 1.06F, 1.04F, 1.0F),
      new SunCalculator.II1Il11l111II11IIl(16.4F, 0.9F, 0.96F, 1.07F, 0.99F, 0.92F, 1.14F, 0.87F, 0.64F, 1.22F, 0.0F, 0.0F, 1.2F, 0.98F, 1.05F),
      new SunCalculator.II1Il11l111II11IIl(17.4F, 0.8F, 0.86F, 1.18F, 0.96F, 0.86F, 1.3F, 0.74F, 0.46F, 1.55F, 0.02F, 0.01F, 1.4F, 0.92F, 1.14F),
      new SunCalculator.II1Il11l111II11IIl(18.2F, 0.55F, 0.82F, 1.16F, 0.9F, 0.92F, 0.84F, 0.78F, 0.88F, 0.7F, 0.16F, 0.06F, 1.36F, 0.84F, 1.18F),
      new SunCalculator.II1Il11l111II11IIl(19.4F, 0.34F, 0.9F, 0.98F, 0.88F, 1.04F, 0.72F, 0.74F, 0.92F, 0.58F, 0.46F, 0.22F, 1.12F, 0.78F, 1.16F),
      new SunCalculator.II1Il11l111II11IIl(20.6F, 0.22F, 0.98F, 0.86F, 0.87F, 1.1F, 0.66F, 0.7F, 0.92F, 0.48F, 0.72F, 0.38F, 0.94F, 0.72F, 1.14F),
      new SunCalculator.II1Il11l111II11IIl(22.0F, 0.17F, 1.0F, 0.82F, 0.87F, 1.12F, 0.64F, 0.7F, 0.92F, 0.44F, 0.84F, 0.44F, 0.88F, 0.7F, 1.12F)
   };

   public SunCalculator(float var1, SunCalculator.II1Il11l111II11IIl var2, float[] var3, float[] var4, float var5, float var6, boolean var7) {
      this.bhe = var1;
      this.bhf = var2.skyScale();
      this.bhg = var2.zenithScale();
      this.bhh = var2.tintR();
      this.bhi = var2.tintG();
      this.bhj = var2.tintB();
      this.bhk = var3;
      this.bhl = var4;
      this.bhm = var5;
      this.bhn = var2.sunR();
      this.bho = var2.sunG();
      this.bhp = var2.sunB();
      this.bhq = var2.glare();
      this.bhr = var6;
      this.bhs = var7;
      this.bht = var2.star();
      this.bhu = var2.band();
      this.bhv = var2.haze();
      this.bhw = var2.exposure();
      this.bhx = var2.reflect();
   }

   public static SunCalculator II1lllIl11I1(float var0) {
      return IllIIlIlllIIIIl1lIIl(var0, bhy);
   }

   public static SunCalculator IllIIlIlllIIIIl1lIIl(float var0, float var1) {
      float var2 = (float)Math.toRadians(90.0 - Math.clamp(var1, 5.0F, 85.0F));
      return MHzXZENS(var0, var2, true);
   }

   public static SunCalculator MHzXZENS(float var0, float var1, boolean var2) {
      float var3 = zeVZUoK(var0);
      SunCalculator.II1Il11l111II11IIl var4 = LxhJG8wDBDG(var3);
      float var5 = (var3 - 6.0F) / 24.0F * (float) (Math.PI * 2);
      float var6 = (float)Math.sin(var5);
      float var7 = (float)Math.cos(var5);
      float var8 = (float)Math.cos(var1);
      float var9 = (float)Math.sin(var1);
      float[] var10 = new float[]{var7, var6 * var8, var6 * var9};
      boolean var11 = var10[1] < 0.0F;
      float[] var12 = var11 ? new float[]{-var10[0], -var10[1], -var10[2]} : (float[])var10.clone();
      float var13 = Math.clamp(var12[1] / 0.06F, 0.0F, 1.0F);
      var13 = var13 * var13 * (3.0F - 2.0F * var13);
      float var14 = Math.clamp((var10[1] - -0.38F) / 0.32F, 0.0F, 1.0F);
      var14 = var14 * var14 * (3.0F - 2.0F * var14);
      return new SunCalculator(var3, var4, var12, var10, var14, var13, var11);
   }

   public static float zeVZUoK(float var0) {
      float var1 = var0 % 24.0F;
      return var1 < 0.0F ? var1 + 24.0F : var1;
   }

   public static SunCalculator.II1Il11l111II11IIl LxhJG8wDBDG(float var0) {
      int var1 = 0;

      while (var1 < bhz.length && bhz[var1].hour() <= var0) {
         var1++;
      }

      SunCalculator.II1Il11l111II11IIl var2 = bhz[var1 % bhz.length];
      SunCalculator.II1Il11l111II11IIl var3 = bhz[(var1 - 1 + bhz.length) % bhz.length];
      float var4 = lFWFmGj(var3.hour(), var2.hour());
      float var5 = var4 <= 0.0F ? 0.0F : Math.clamp(lFWFmGj(var3.hour(), var0) / var4, 0.0F, 1.0F);
      var5 = var5 * var5 * (3.0F - 2.0F * var5);
      return new SunCalculator.II1Il11l111II11IIl(
         var0,
         QBmBAf(var3.skyScale(), var2.skyScale(), var5),
         QBmBAf(var3.zenithScale(), var2.zenithScale(), var5),
         QBmBAf(var3.tintR(), var2.tintR(), var5),
         QBmBAf(var3.tintG(), var2.tintG(), var5),
         QBmBAf(var3.tintB(), var2.tintB(), var5),
         QBmBAf(var3.sunR(), var2.sunR(), var5),
         QBmBAf(var3.sunG(), var2.sunG(), var5),
         QBmBAf(var3.sunB(), var2.sunB(), var5),
         QBmBAf(var3.glare(), var2.glare(), var5),
         QBmBAf(var3.star(), var2.star(), var5),
         QBmBAf(var3.band(), var2.band(), var5),
         QBmBAf(var3.haze(), var2.haze(), var5),
         QBmBAf(var3.exposure(), var2.exposure(), var5),
         QBmBAf(var3.reflect(), var2.reflect(), var5)
      );
   }

   public static float lFWFmGj(float var0, float var1) {
      float var2 = var1 - var0;
      return var2 <= 0.0F ? var2 + 24.0F : var2;
   }

   public static float QBmBAf(float var0, float var1, float var2) {
      return var0 + (var1 - var0) * var2;
   }

   @Environment(EnvType.CLIENT)
   public record II1Il11l111II11IIl(
      float hour,
      float skyScale,
      float zenithScale,
      float tintR,
      float tintG,
      float tintB,
      float sunR,
      float sunG,
      float sunB,
      float glare,
      float star,
      float band,
      float haze,
      float exposure,
      float reflect
   ) {
   }
}
