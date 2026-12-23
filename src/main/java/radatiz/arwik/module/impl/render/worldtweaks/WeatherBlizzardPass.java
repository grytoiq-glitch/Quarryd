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
import radatiz.arwik.utils.render.zenith.ZenithColor;
import radatiz.arwik.utils.render.zenith.ZenithFovTracker;
import radatiz.arwik.utils.render.zenith.ZenithPostUniforms;

@Environment(EnvType.CLIENT)
public final class WeatherBlizzardPass {
   public static final Identifier bgz = Identifier.of("zenith", "weather_blizzard");
   public static final ZenithPostUniforms.IllI1l1l1 bgA = new ZenithPostUniforms.IllI1l1l1();
   public static final float bgB = 0.05F;
   public static final double bgC = 2048.0;
   public static final double bgD = 28.0;
   public static final float bgE = 1.35F;
   public static final float bgF = 0.02F;
   public static final float bgG = 70.0F;
   public static final double bgH = 0.92;
   public static final double bgI = 0.8;
   public static final double bgJ = 0.35;
   public static double bgK;
   public static double bgL;
   public static double bgM;
   public static double bgN;
   public static double bgO;
   public static double bgP;
   public static double bgQ = Double.NaN;

   public static void II1Il11l111II11IIl(FrameGraphBuilder var0, int var1, int var2, FramebufferSet var3, Camera var4) {
      WorldWeather var5 = WorldWeather.INSTANCE;
      float var6 = var5.getBlizzardAmount();
      double var7 = var5.getElapsedSecondsDouble();
      if (var6 <= 0.005F) {
         bgQ = Double.NaN;
      } else if (var4.getSubmersionType() == CameraSubmersionType.NONE) {
         MinecraftClient var9 = MinecraftClient.getInstance();
         WeatherCoverTexture.lIIl1lI11ll111();
         WeatherCoverTexture.l1I1IlllIlI(var5.getActiveCover());
         PostEffectProcessor var10 = var9.getShaderLoader().loadPostEffect(bgz, DefaultFramebufferSet.MAIN_ONLY);
         if (var10 != null && ZenithPostUniforms.II1Il11l111II11IIl(var10)) {
            WeatherPreset var11 = var5.getCurrentState();
            double var12 = var11.biS;
            double var14 = var11.biT;
            double var16 = Math.hypot(var12, var14);
            double var18 = var16 > 1.0E-4 ? var12 / var16 : 1.0;
            double var20 = var16 > 1.0E-4 ? var14 / var16 : 0.0;
            double var22 = WeatherPrecipitationRenderer.II1IIIII1ll1IIIl1lI1l1IIlI1I(var7);
            double var24 = var16 * 28.0 * var22;
            double var26 = Double.isNaN(bgQ) ? 0.0 : Math.clamp(var7 - bgQ, 0.0, 0.25);
            bgQ = var7;
            bgK = fN8ORmst(bgK + var24 * var26);
            bgL = fN8ORmst(bgL + var24 * 0.92 * var26);
            bgM = fN8ORmst(bgM + var24 * 0.8 * var26);
            bgN = fN8ORmst(bgN + 1.35F * var26);
            bgO = fN8ORmst(bgO + 0.35 * var26);
            bgP = fN8ORmst(bgP + 0.175 * var26);
            Vec3d var28 = var4.getCameraPos();
            double var29 = var28.x * var18 + var28.z * var20;
            double var31 = var28.z * var18 - var28.x * var20;
            float var33 = var1 / Math.max((float)var2, 1.0F);
            float var34 = ZenithFovTracker.lIIlIlllIII1();
            float var35 = (float)Math.toRadians(var4.getPitch());
            float var36 = (float)(Math.PI - Math.toRadians(var4.getYaw()));
            float var37 = var5.getFlashIntensity();
            float var38 = ZenithColor.llIll1lI1llIIIlIII1I(var11.biH) * (1.0F + var37 * 0.9F * var11.biF[0]);
            float var39 = ZenithColor.l1II1IIlII1I11lIll1lll(var11.biH) * (1.0F + var37 * 0.9F * var11.biF[1]);
            float var40 = ZenithColor.I1l1II1IIl111IIlI1ll1l111II(var11.biH) * (1.0F + var37 * 0.9F * var11.biF[2]);
            float var41 = FzdcruwAEL7(-0.06F, 0.1F, var11.bim[1]);
            float var42 = Math.clamp(var11.bir, 0.0F, 1.0F) * (1.0F - var11.bis * 0.8F) * var41 * (1.0F - 0.88F * Math.clamp(var11.bjh, 0.0F, 1.0F)) * 0.6F;
            float var43 = var38 * 0.93F + var11.bin[0] * var42 * 0.12F;
            float var44 = var39 * 0.93F + var11.bin[1] * var42 * 0.12F;
            float var45 = var40 * 0.93F + var11.bin[2] * var42 * 0.12F;
            double var46 = Math.floor(var28.x);
            double var48 = Math.floor(var28.z);
            float var50 = (float)Math.clamp((var22 - 0.26) / 0.92, 0.0, 1.0);
            float var51 = Math.clamp(var11.biQ / Math.max(WeatherPreset.bjm.biQ, 0.001F), 0.0F, 2.5F);
            ZenithPostUniforms.IllI1l1l1 var52 = bgA;
            var52.l1IIl11lI("NearPlane", 0.05F)
               .l1IIl11lI("FarPlane", var9.gameRenderer.getFarPlaneDistance())
               .l1IIl11lI("TanHalfFov", var34)
               .l1IIl11lI("Aspect", var33)
               .l1IIl11lI("SkyPitch", var35)
               .l1IIl11lI("SkyYaw", var36)
               .l1IIl11lI("Amount", var6)
               .l1IIl11lI("Time", (float)(var7 % 3600.0))
               .l1I1IlllIlI("CameraPosition", 0.0F, (float)var28.y, 0.0F, 0.0F)
               .l1I1IlllIlI(
                  "CoverInfo",
                  (float)(WeatherCoverTexture.originX() - var46),
                  (float)(WeatherCoverTexture.originZ() - var48),
                  WeatherCoverTexture.lllIlIl111l11I(),
                  WeatherCoverTexture.IIIllIlIIIll11lll() ? 1.0F : 0.0F
               )
               .l1I1IlllIlI("CoverCam", (float)(var28.x - var46), (float)(var28.z - var48), 0.0F, 0.0F)
               .l1I1IlllIlI("FlowAxis", (float)var18, (float)var20, (float)var24, var50)
               .l1I1IlllIlI("FlakeOrigin", (float)fN8ORmst(var29 - bgK), (float)fN8ORmst(var28.y + bgN), (float)fN8ORmst(var31), 0.0F)
               .l1I1IlllIlI("VeilOrigin", (float)fN8ORmst(var29 - bgL), (float)fN8ORmst(var28.y - bgO), (float)fN8ORmst(var31 + bgP), 0.0F)
               .l1I1IlllIlI("DriftOrigin", (float)fN8ORmst(var29 - bgM), (float)fN8ORmst(var28.y), (float)fN8ORmst(var31), 0.0F)
               .l1I1IlllIlI("LightColor", var38, var39, var40, 0.0F)
               .l1I1IlllIlI("FlakeColor", var43, var44, var45, 0.0F)
               .l1I1IlllIlI("SunDir", var11.bim[0], var11.bim[1], var11.bim[2], var42)
               .l1I1IlllIlI("SunColor", var11.bin[0], var11.bin[1], var11.bin[2], 0.0F)
               .l1IIl11lI("Visibility", 70.0F)
               .l1IIl11lI("GroundBase", var5.getMistBase(var28.y))
               .l1IIl11lI("FallSpeed", 1.35F)
               .l1IIl11lI("Shutter", 0.02F)
               .l1IIl11lI("FlakeDensity", var51);
            ZenithPostUniforms.II1Il11l111II11IIl(var10, bgz, var52);
            var10.render(var0, var1, var2, var3);
         }
      }
   }

   public static double fN8ORmst(double var0) {
      return var0 - Math.floor(var0 / 2048.0) * 2048.0;
   }

   public static float FzdcruwAEL7(float var0, float var1, float var2) {
      float var3 = Math.clamp((var2 - var0) / (var1 - var0), 0.0F, 1.0F);
      return var3 * var3 * (3.0F - 2.0F * var3);
   }
}
