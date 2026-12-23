package radatiz.arwik.module.impl.render.worldtweaks;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.gl.PostEffectProcessor.FramebufferSet;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.DefaultFramebufferSet;
import net.minecraft.client.render.FrameGraphBuilder;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import radatiz.arwik.utils.render.zenith.ZenithFovTracker;
import radatiz.arwik.utils.render.zenith.ZenithPostUniforms;

@Environment(EnvType.CLIENT)
public final class WeatherSkyPass {
   public static final Identifier blh = Identifier.of("zenith", "weather_sky");
   public static final ZenithPostUniforms.IllI1l1l1 bli = new ZenithPostUniforms.IllI1l1l1();
   public static final SkyUniformWriter.II1Il11l111II11IIl blj = new SkyUniformWriter.II1Il11l111II11IIl(bli);

   public static boolean l1I1IlllIlI(FrameGraphBuilder var0, int var1, int var2, FramebufferSet var3, Camera var4) {
      WorldWeather var5 = WorldWeather.INSTANCE;
      if (!var5.isSkyPassActive()) {
         return false;
      } else {
         PostEffectProcessor var6 = MinecraftClient.getInstance().getShaderLoader().loadPostEffect(blh, DefaultFramebufferSet.MAIN_ONLY);
         if (var6 != null && ZenithPostUniforms.II1Il11l111II11IIl(var6)) {
            float var7 = var1 / Math.max((float)var2, 1.0F);
            float var8 = ZenithFovTracker.lIIlIlllIII1();
            float var9 = (float)Math.toRadians(var4.getPitch());
            float var10 = (float)(Math.PI - Math.toRadians(var4.getYaw()));
            Vec3d var11 = var4.getCameraPos();
            ZenithPostUniforms.IllI1l1l1 var12 = bli;
            WeatherPreset var13 = var5.getCurrentState();
            SkyUniformWriter.II1Il11l111II11IIl(
               blj, var13, var5.getWeatherIntensity(), var5.getFlashIntensity(), var5.getElapsedSeconds(), var11.x, var11.y, var11.z, var9, var10, var8, var7
            );
            WorldVisuals var14 = WorldVisuals.INSTANCE;
            SkyUniformWriter.II1Il11l111II11IIl(blj, var13, var14.getFogColor(), var14.getFogStrength());
            ZenithPostUniforms.II1Il11l111II11IIl(var6, blh, var12);
            var6.render(var0, var1, var2, var3);
            return true;
         } else {
            return false;
         }
      }
   }
}
