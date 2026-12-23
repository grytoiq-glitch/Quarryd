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
import org.joml.Vector4f;
import radatiz.arwik.utils.render.zenith.ZenithFovTracker;
import radatiz.arwik.utils.render.zenith.ZenithPostUniforms;

@Environment(EnvType.CLIENT)
public final class WorldGradePass {
   public static final Identifier blU = Identifier.of("zenith", "world_grade");
   public static final ZenithPostUniforms.IllI1l1l1 blV = new ZenithPostUniforms.IllI1l1l1();

   public static void II1Il11l111II11IIl(FrameGraphBuilder var0, int var1, int var2, FramebufferSet var3, Camera var4) {
      float var5 = WorldGradeState.getSaturation();
      float[] var6 = WorldGradeState.IlI1IlI111ll11lIl1llII();
      if (var5 != 1.0F || var6[0] != 1.0F || var6[1] != 1.0F || var6[2] != 1.0F || var6[3] != 1.0F) {
         PostEffectProcessor var7 = MinecraftClient.getInstance().getShaderLoader().loadPostEffect(blU, DefaultFramebufferSet.MAIN_ONLY);
         if (var7 != null && ZenithPostUniforms.II1Il11l111II11IIl(var7)) {
            Vector4f var8 = FogStateCapture.l1l11l1l1l1IllIl1111IlI1111();
            ZenithPostUniforms.II1Il11l111II11IIl(
               var7,
               blU,
               blV.l1IIl11lI("ZenithSaturation", var5)
                  .l1IIl11lI("NearPlane", 0.05F)
                  .l1IIl11lI("FarPlane", MinecraftClient.getInstance().gameRenderer.getFarPlaneDistance())
                  .l1IIl11lI("TanHalfFov", ZenithFovTracker.lIIlIlllIII1())
                  .l1IIl11lI("Aspect", var1 / Math.max((float)var2, 1.0F))
                  .l1IIl11lI("Pitch", (float)Math.toRadians(var4.getPitch()))
                  .l1IIl11lI("FogEnvironmentalStart", FogStateCapture.ll1II1llllI1IlIl())
                  .l1IIl11lI("FogEnvironmentalEnd", FogStateCapture.lIIlIIllIlII1I())
                  .l1IIl11lI("FogRenderDistanceStart", FogStateCapture.IlIllIllIl1())
                  .l1IIl11lI("FogRenderDistanceEnd", FogStateCapture.I1llIII111l1l())
                  .l1I1IlllIlI("ZenithGrade", var6[0], var6[1], var6[2], var6[3])
                  .l1I1IlllIlI("FogColor", var8.x, var8.y, var8.z, var8.w)
            );
            var7.render(var0, var1, var2, var3);
         }
      }
   }
}
