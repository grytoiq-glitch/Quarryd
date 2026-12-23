package radatiz.arwik.module.impl.render.worldtweaks;

import com.mojang.blaze3d.textures.GpuTextureView;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public final class TerrainDepthTexture extends AbstractTexture {
   public static final Identifier bhW = Identifier.of("zenith", "weather_terrain_depth");
   public static final Identifier bhX = bhW.withPath(var0 -> "textures/effect/" + var0 + ".png");
   public static final TerrainDepthTexture bhY = new TerrainDepthTexture();
   public static boolean II1Illl11l1I1lIlIIIIllI1IIllI;

   public static void lIIl1lI11ll111() {
      if (!II1Illl11l1I1lIlIIIIllI1IIllI) {
         MinecraftClient var0 = MinecraftClient.getInstance();
         if (var0 != null && var0.getTextureManager() != null) {
            var0.getTextureManager().registerTexture(bhX, bhY);
            II1Illl11l1I1lIlIIIIllI1IIllI = true;
         }
      }
   }

   public GpuTextureView getGlTextureView() {
      GpuTextureView var1 = WeatherTerrainDepth.IIlIlIl1Il111();
      return var1 != null ? var1 : MinecraftClient.getInstance().getFramebuffer().getDepthAttachmentView();
   }

   public void close() {
   }
}
