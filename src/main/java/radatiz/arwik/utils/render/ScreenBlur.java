package radatiz.arwik.utils.render;

import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import radatiz.arwik.theme.ThemeColor;

@Environment(EnvType.CLIENT)
public class ScreenBlur {
   public static final KawaseBlurPipeline pipeline = new KawaseBlurPipeline();
   public static GpuTextureView blurredView = null;
   public static int cachedWidth = 0;
   public static int cachedHeight = 0;
   public static boolean usedThisFrame = false;
   public static boolean usedLastFrame = true;

   public static void markUsed() {
      usedThisFrame = true;
   }

   public static void frame() {
      boolean wanted = usedThisFrame || usedLastFrame;
      usedLastFrame = usedThisFrame;
      usedThisFrame = false;
      if (!wanted) {
         blurredView = null;
      } else {
         int strength = ThemeColor.getBlur();
         UwgyOVAFOvqq(3, 2.0F);
      }
   }

   public static void capture() {
      usedLastFrame = true;
      int strength = ThemeColor.getBlur();
      UwgyOVAFOvqq(3, 2.0F);
   }

   public static void capture(int size) {
      usedLastFrame = true;
      UwgyOVAFOvqq(size, size);
   }

   public static void UwgyOVAFOvqq(int iterations, float offset) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc != null) {
         Framebuffer fb = mc.getFramebuffer();
         if (fb != null) {
            DrawBatcher.flushPending();

            try {
               GpuTexture colorAttachment = fb.getColorAttachment();
               GpuTextureView colorAttachmentView = fb.getColorAttachmentView();
               if (colorAttachment == null || colorAttachmentView == null) {
                  blurredView = null;
                  return;
               }

               int w = fb.textureWidth;
               int h = fb.textureHeight;
               if (w <= 0 || h <= 0) {
                  blurredView = null;
                  return;
               }

               blurredView = pipeline.blur(colorAttachment, colorAttachmentView, w, h, iterations, offset);
               if (blurredView != null) {
                  cachedWidth = w;
                  cachedHeight = h;
               }
            } catch (Exception var8) {
               blurredView = null;
            }
         }
      }
   }

   public static boolean isReady() {
      return blurredView != null;
   }

   public static GpuTextureView getBlurredView() {
      return blurredView;
   }

   public static int getCachedWidth() {
      return cachedWidth;
   }

   public static int getCachedHeight() {
      return cachedHeight;
   }

   public static void invalidate() {
      blurredView = null;
   }

   public static void close() {
      blurredView = null;
      pipeline.close();
   }
}
