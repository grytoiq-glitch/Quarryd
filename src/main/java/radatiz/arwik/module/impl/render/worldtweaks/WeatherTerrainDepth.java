package radatiz.arwik.module.impl.render.worldtweaks;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.texture.GlTexture;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL43C;
import org.lwjgl.opengl.GLCapabilities;
import org.slf4j.LoggerFactory;
import radatiz.arwik.utils.render.zenith.ZenithFramebufferOps;

@Environment(EnvType.CLIENT)
public final class WeatherTerrainDepth {
   public static final int bhP = 8;
   public static final boolean bhQ = "image".equalsIgnoreCase(System.getProperty("zenith.weather.depthCopy"));
   public static boolean bhR;
   public static int bhS = -1;
   public static int bhT = -1;
   public static SimpleFramebuffer bhU;
   public static boolean bhV;

   public static void IllIlIl1l111III1l1111ll11I1ll() {
      bhV = false;
      Framebuffer var0 = MinecraftClient.getInstance().getFramebuffer();
      if (var0 != null && var0.useDepthAttachment) {
         int var1 = var0.textureWidth;
         int var2 = var0.textureHeight;
         if (var1 > 0 && var2 > 0) {
            if (bhU == null) {
               bhU = ZenithFramebufferOps.II1Il11l111II11IIl("zenith weather depth", var1, var2, true);
            } else if (bhU.textureWidth != var1 || bhU.textureHeight != var2) {
               bhU.resize(var1, var2);
            }

            GpuTexture var3 = var0.getDepthAttachment();
            GpuTexture var4 = bhU.getDepthAttachment();
            if (var3 != null && var4 != null) {
               if (!bhQ || !Ip3kbvc(var3, var4, var1, var2)) {
                  RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(var3, var4, 0, 0, 0, 0, 0, var1, var2);
               }

               bhV = true;
            }
         }
      }
   }

   public static boolean Ip3kbvc(GpuTexture var0, GpuTexture var1, int var2, int var3) {
      if (bhR) {
         return false;
      } else if (var0 instanceof GlTexture var4
         && var1 instanceof GlTexture var5
         && !var0.isClosed()
         && !var1.isClosed()
         && var0.getFormat() == var1.getFormat()
         && var0.getWidth(0) == var2
         && var0.getHeight(0) == var3
         && var1.getWidth(0) == var2
         && var1.getHeight(0) == var3) {
         int var6 = var4.getGlId();
         int var7 = var5.getGlId();
         boolean var8 = var6 != bhS || var7 != bhT;
         if (var8) {
            GLCapabilities var9 = GL.getCapabilities();
            if (!var9.OpenGL43 && !var9.GL_ARB_copy_image) {
               bhR = true;
               return false;
            }

            GlStateManager.clearGlErrors();
         }

         GL43C.glCopyImageSubData(var6, 3553, 0, 0, 0, 0, var7, 3553, 0, 0, 0, 0, var2, var3, 1);
         if (var8) {
            int var10 = GlStateManager._getError();
            if (var10 != 0) {
               bhR = true;
               LoggerFactory.getLogger("Zenith/Weather").warn("glCopyImageSubData for terrain depth failed with GL error {}, using the default copy", var10);
               return false;
            }

            bhS = var6;
            bhT = var7;
            LoggerFactory.getLogger("Zenith/Weather").info("Terrain depth is copied with glCopyImageSubData ({}x{})", var2, var3);
         }

         return true;
      } else {
         return false;
      }
   }

   public static void l1lIlI11l11llI() {
   }

   @Nullable
   public static GpuTextureView IIlIlIl1Il111() {
      return bhV && bhU != null ? bhU.getDepthAttachmentView() : null;
   }

   public static boolean II1Il1l1lIIIIlIIl1ll1II1111I1() {
      return bhV && bhU != null;
   }
}
