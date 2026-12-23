package radatiz.arwik.module.impl.render.worldtweaks;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.gl.PostEffectProcessor.FramebufferSet;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.DefaultFramebufferSet;
import net.minecraft.client.render.FrameGraphBuilder;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector4f;
import radatiz.arwik.utils.render.zenith.ZenithColor;
import radatiz.arwik.utils.render.zenith.ZenithFovTracker;
import radatiz.arwik.utils.render.zenith.ZenithPostUniforms;

@Environment(EnvType.CLIENT)
public final class WeatherGlossPass {
   public static final Identifier bhZ = Identifier.of("zenith", "weather_gloss");
   public static final float bia = 0.05F;
   public static final ZenithPostUniforms.IllI1l1l1 bib = new ZenithPostUniforms.IllI1l1l1();
   public static final SkyUniformWriter.II1Il11l111II11IIl bic = new SkyUniformWriter.II1Il11l111II11IIl(bib);
   public static boolean bid;

   public static boolean l1I1IlllIlI(Camera var0) {
      return bid && var0.getSubmersionType() == CameraSubmersionType.NONE;
   }

   public static boolean l1I1IlllIlI(FrameGraphBuilder var0, int var1, int var2, FramebufferSet var3, Camera var4) {
      bid = false;
      WorldWeather var5 = WorldWeather.INSTANCE;
      if (!var5.isGlossPassActive()) {
         return false;
      } else if (var4.getSubmersionType() != CameraSubmersionType.NONE) {
         return false;
      } else {
         WeatherPreset var6 = var5.getCurrentState();
         float var7 = var5.getGlossFade();
         float var8 = var7 * var6.biW;
         if (var8 <= 0.005F) {
            return false;
         } else {
            MinecraftClient var9 = MinecraftClient.getInstance();
            TerrainDepthTexture.lIIl1lI11ll111();
            WeatherCoverTexture.lIIl1lI11ll111();
            WeatherCoverTexture.l1I1IlllIlI(var5.getActiveCover());
            PostEffectProcessor var10 = var9.getShaderLoader().loadPostEffect(bhZ, DefaultFramebufferSet.MAIN_ONLY);
            if (var10 != null && ZenithPostUniforms.II1Il11l111II11IIl(var10)) {
               float var11 = var1 / Math.max((float)var2, 1.0F);
               float var12 = ZenithFovTracker.lIIlIlllIII1();
               float var13 = (float)Math.toRadians(var4.getPitch());
               float var14 = (float)(Math.PI - Math.toRadians(var4.getYaw()));
               float var15 = var9.gameRenderer.getFarPlaneDistance();
               float var16 = var5.getEffectiveFogEnd(var15);
               float var17 = var6.bjc ? Math.min(var15, Math.max(var16 * 1.6F, 192.0F)) : Math.clamp(var16 * 1.1F, 24.0F, Math.min(96.0F, var15));
               Vec3d var18 = var4.getCameraPos();
               ZenithPostUniforms.IllI1l1l1 var19 = bib;
               float var20 = var5.getFlashIntensity();
               SkyUniformWriter.II1Il11l111II11IIl(
                  bic, var6, var5.getWeatherIntensity(), var20, var5.getElapsedSeconds(), var18.x, var18.y, var18.z, var13, var14, var12, var11
               );
               atLGFOrXOVE(var19, "NearPlane", 0.05F);
               atLGFOrXOVE(var19, "FarPlane", var15);
               atLGFOrXOVE(var19, "WetAmount", var8);
               atLGFOrXOVE(var19, "DarkAmount", ZenithColor.lllIlIlI1lI1111l(var6.biX));
               QAqyRzt(var19, "WetTint", var6.biY);
               atLGFOrXOVE(var19, "ReflectAmount", var6.biZ);
               atLGFOrXOVE(var19, "PuddleAmount", var6.bjb);
               atLGFOrXOVE(var19, "GlintAmount", var6.bja);
               atLGFOrXOVE(var19, "Frost", var6.bjc ? 1.0F : 0.0F);
               atLGFOrXOVE(var19, "TerrainValid", WeatherTerrainDepth.II1Il1l1lIIIIlIIl1ll1II1111I1() ? 1.0F : 0.0F);
               atLGFOrXOVE(var19, "MistAmount", var6.bjf * var5.getWeatherIntensity());
               QAqyRzt(var19, "MistTint", var6.bjg);
               atLGFOrXOVE(var19, "MistBase", var5.getMistBase(var18.y));
               atLGFOrXOVE(var19, "MistHeight", 3.2F);
               pfyUcN(var19, "MistWind", var6.biS, var6.biT);
               float var21 = 0.0F;
               if (var6.bjc) {
                  var21 = SnowGroundShader.I1I1IIII1IlIl11llIIIII1I11lI1I() ? SnowGroundRenderer.lIIllllI1l1lII1lI1l1l1() : 1000000.0F;
               }

               atLGFOrXOVE(var19, "CoverRadius", var21);
               double var22 = Math.floor(var18.x);
               double var24 = Math.floor(var18.z);
               var19.l1I1IlllIlI(
                  "CoverInfo",
                  (float)(WeatherCoverTexture.originX() - var22),
                  (float)(WeatherCoverTexture.originZ() - var24),
                  WeatherCoverTexture.lllIlIl111l11I(),
                  WeatherCoverTexture.IIIllIlIIIll11lll() ? 1.0F : 0.0F
               );
               var19.l1I1IlllIlI("CoverCam", (float)(var18.x - var22), (float)(var18.z - var24), 0.0F, 0.0F);
               atLGFOrXOVE(var19, "FadeEnd", var17);
               atLGFOrXOVE(var19, "RainAmount", var6.biP == 1 ? var6.biQ : 0.0F);
               float[] var26 = WorldGradeState.IlI1IlI111ll11lIl1llII();
               Vector4f var27 = FogStateCapture.l1l11l1l1l1IllIl1111IlI1111();
               atLGFOrXOVE(var19, "ZenithSaturation", WorldGradeState.getSaturation());
               atLGFOrXOVE(var19, "FogEnvironmentalStart", FogStateCapture.ll1II1llllI1IlIl());
               atLGFOrXOVE(var19, "FogEnvironmentalEnd", FogStateCapture.lIIlIIllIlII1I());
               atLGFOrXOVE(var19, "FogRenderDistanceStart", FogStateCapture.IlIllIllIl1());
               atLGFOrXOVE(var19, "FogRenderDistanceEnd", FogStateCapture.I1llIII111l1l());
               var19.l1I1IlllIlI("ZenithGrade", var26[0], var26[1], var26[2], var26[3]);
               var19.l1I1IlllIlI("FogColor", var27.x, var27.y, var27.z, var27.w);
               ZenithPostUniforms.II1Il11l111II11IIl(var10, bhZ, var19);
               var10.render(var0, var1, var2, var3);
               bid = true;
               return true;
            } else {
               return false;
            }
         }
      }
   }

   public static void pfyUcN(ZenithPostUniforms.IllI1l1l1 var0, String var1, float var2, float var3) {
      var0.IllI1l1l1(var1, var2, var3);
   }

   public static void atLGFOrXOVE(ZenithPostUniforms.IllI1l1l1 var0, String var1, float var2) {
      var0.l1IIl11lI(var1, var2);
   }

   public static void eEwmnomEUx(ZenithPostUniforms.IllI1l1l1 var0, String var1, float var2, float var3, float var4) {
      var0.IllI1l1l1(var1, var2, var3, var4);
   }

   public static void QAqyRzt(ZenithPostUniforms.IllI1l1l1 var0, String var1, int var2) {
      eEwmnomEUx(var0, var1, ZenithColor.llIll1lI1llIIIlIII1I(var2), ZenithColor.l1II1IIlII1I11lIll1lll(var2), ZenithColor.I1l1II1IIl111IIlI1ll1l111II(var2));
   }
}
