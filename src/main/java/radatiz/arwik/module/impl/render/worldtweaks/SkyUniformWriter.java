package radatiz.arwik.module.impl.render.worldtweaks;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.utils.render.zenith.ZenithPostUniforms;

@Environment(EnvType.CLIENT)
public final class SkyUniformWriter {
   public static void II1Il11l111II11IIl(
      SkyUniformWriter.l1I1IlllIlI var0,
      WeatherPreset var1,
      float var2,
      float var3,
      float var4,
      double var5,
      double var7,
      double var9,
      float var11,
      float var12,
      float var13,
      float var14
   ) {
      var0.I1lIIII1III1lIlIl1l("Intensity", var2);
      var0.I1lIIII1III1lIlIl1l("time", var4);
      var0.l1lll11l1l("CameraPosition", (float)var5, (float)var7, (float)var9);
      var0.I1lIIII1III1lIlIl1l("SkyPitch", var11);
      var0.I1lIIII1III1lIlIl1l("SkyYaw", var12);
      var0.I1lIIII1III1lIlIl1l("TanHalfFov", var13);
      var0.I1lIIII1III1lIlIl1l("Aspect", var14);
      NdIWdfvkWCaE(var0, "SkyZenith", var1.bij);
      NdIWdfvkWCaE(var0, "SkyHorizon", var1.bik);
      NdIWdfvkWCaE(var0, "SkyNadir", var1.bil);
      NdIWdfvkWCaE(var0, "SunDir", var1.bim);
      NdIWdfvkWCaE(var0, "SunColor", var1.bin);
      var0.I1lIIII1III1lIlIl1l("SunSize", var1.biq);
      var0.I1lIIII1III1lIlIl1l("SunGlare", var1.bir);
      var0.I1lIIII1III1lIlIl1l("CloudCover", var1.bis);
      var0.I1lIIII1III1lIlIl1l("CloudDark", var1.bit);
      var0.I1lIIII1III1lIlIl1l("CloudSpeed", var1.biu);
      var0.I1lIIII1III1lIlIl1l("CloudScale", var1.biv);
      NdIWdfvkWCaE(var0, "CloudLit", var1.biw);
      NdIWdfvkWCaE(var0, "CloudShadow", var1.bix);
      var0.I1lIIII1III1lIlIl1l("StarAmount", var1.biy);
      var0.I1lIIII1III1lIlIl1l("BandAmount", var1.biz);
      var0.I1lIIII1III1lIlIl1l("AuroraAmount", var1.biA);
      var0.I1lIIII1III1lIlIl1l("MeteorAmount", var1.biB);
      var0.I1lIIII1III1lIlIl1l("HazeAmount", var1.biC);
      NdIWdfvkWCaE(var0, "HazeColor", var1.biE);
      NdIWdfvkWCaE(var0, "GlowDir", var1.bio);
      var0.I1lIIII1III1lIlIl1l("GlowFocus", var1.bip);
      var0.I1lIIII1III1lIlIl1l("FrostAmount", var1.bjc ? Math.clamp(var1.biW, 0.0F, 1.0F) * Math.clamp(var2, 0.0F, 1.0F) * 0.55F : 0.0F);
      var0.I1lIIII1III1lIlIl1l("Flash", var3);
      NdIWdfvkWCaE(var0, "FlashColor", var1.biF);
      var0.I1lIIII1III1lIlIl1l("CirrusAmount", var1.biD * Math.clamp(var2, 0.0F, 1.0F));
      var0.I1lIIII1III1lIlIl1l("RainbowAmount", WorldWeather.INSTANCE.getRainbowAmount() * Math.clamp(var2, 0.0F, 1.0F));
   }

   public static void II1Il11l111II11IIl(SkyUniformWriter.l1I1IlllIlI var0, WeatherPreset var1, int var2, float var3) {
      if (!(var3 <= 0.001F)) {
         float var4 = Math.clamp(var3, 0.0F, 1.0F);
         float[] var5 = new float[]{zQPJFvlBsA((var2 >> 16 & 0xFF) / 255.0F), zQPJFvlBsA((var2 >> 8 & 0xFF) / 255.0F), zQPJFvlBsA((var2 & 0xFF) / 255.0F)};
         NdIWdfvkWCaE(var0, "SkyHorizon", c7hNAuyfk(var1.bik, var5, var4));
         NdIWdfvkWCaE(var0, "SkyZenith", c7hNAuyfk(var1.bij, var5, var4 * 0.55F));
         NdIWdfvkWCaE(var0, "SkyNadir", c7hNAuyfk(var1.bil, var5, var4));
         NdIWdfvkWCaE(var0, "HazeColor", var5);
         var0.I1lIIII1III1lIlIl1l("HazeAmount", Math.max(var1.biC, var4 * 1.1F));
      }
   }

   public static float zQPJFvlBsA(float var0) {
      return (float)Math.pow(var0, 2.2);
   }

   public static float[] c7hNAuyfk(float[] var0, float[] var1, float var2) {
      return new float[]{var0[0] + (var1[0] - var0[0]) * var2, var0[1] + (var1[1] - var0[1]) * var2, var0[2] + (var1[2] - var0[2]) * var2};
   }

   public static void NdIWdfvkWCaE(SkyUniformWriter.l1I1IlllIlI var0, String var1, float[] var2) {
      var0.l1lll11l1l(var1, var2[0], var2[1], var2[2]);
   }

   @Environment(EnvType.CLIENT)
   public record II1Il11l111II11IIl(ZenithPostUniforms.IllI1l1l1 values) implements SkyUniformWriter.l1I1IlllIlI {

      @Override
      public void I1lIIII1III1lIlIl1l(String var1, float var2) {
         this.values.l1IIl11lI(var1, var2);
      }

      @Override
      public void l1lll11l1l(String var1, float var2, float var3, float var4) {
         this.values.IllI1l1l1(var1, var2, var3, var4);
      }
   }

   @Environment(EnvType.CLIENT)
   public interface l1I1IlllIlI {
      void I1lIIII1III1lIlIl1l(String var1, float var2);

      void l1lll11l1l(String var1, float var2, float var3, float var4);
   }
}
