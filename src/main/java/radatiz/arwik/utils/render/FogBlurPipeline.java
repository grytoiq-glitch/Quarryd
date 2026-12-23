package radatiz.arwik.utils.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public final class FogBlurPipeline {
   public static final int UNIFORM_SIZE = 256;
   public static final float NEAR = 0.05F;
   public static final RenderPipeline PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
         .withLocation(Identifier.of("client", "pipeline/fog_blur"))
         .withVertexShader(Identifier.of("client", "core/fog_blur"))
         .withFragmentShader(Identifier.of("client", "core/fog_blur"))
         .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
         .withUniform("FogData", UniformType.UNIFORM_BUFFER)
         .withSampler("DepthTex")
         .withSampler("MinecraftTex")
         .withSampler("BlurTex")
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withCull(false)
         .build()
   );
   public static GpuBuffer dummyVertexBuffer;
   public static GpuBuffer uniformBuffer;
   public static ByteBuffer uniformData;
   public static GpuTexture colorCopy;
   public static GpuTextureView colorCopyView;
   public static SimpleFramebuffer depthCopy;
   public static KawaseBlurPipeline kawaseBlur;
   public static int lastWidth = -1;
   public static int lastHeight = -1;

   public static boolean draw(float distance, float saturation, boolean clientColor, int color1, int color2, int color3, int color4) {
      if (!c2YHliyAUEb()) {
         return false;
      } else {
         MinecraftClient mc = MinecraftClient.getInstance();
         if (mc != null && mc.getFramebuffer() != null && mc.getFramebuffer().getColorAttachment() != null) {
            Framebuffer fb = mc.getFramebuffer();
            int fbW = fb.textureWidth;
            int fbH = fb.textureHeight;
            NkMDMKSbsqO(fbW, fbH);
            if (colorCopy != null && depthCopy != null && fb.getDepthAttachment() != null && depthCopy.getDepthAttachment() != null) {
               CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
               encoder.copyTextureToTexture(fb.getColorAttachment(), colorCopy, 0, 0, 0, 0, 0, fbW, fbH);
               encoder.copyTextureToTexture(fb.getDepthAttachment(), depthCopy.getDepthAttachment(), 0, 0, 0, 0, 0, fbW, fbH);
               GpuTextureView depthView = depthCopy.getDepthAttachmentView();
               if (depthView == null) {
                  return false;
               } else {
                  GpuTextureView blurredView = kawaseBlur.blur(colorCopy, colorCopyView, fbW, fbH, 3, 2.5F);
                  if (blurredView == null) {
                     blurredView = colorCopyView;
                  }

                  float far = ((Integer)mc.options.getViewDistance().getValue()).intValue() * 16.0F;
                  KLFyAhCb0(0.05F, far, distance, saturation, clientColor, color1, color2, color3, color4);
                  GpuBufferSlice slice = uniformBuffer.slice(0L, 256L);
                  encoder.writeToBuffer(slice, uniformData);

                  try {
                     RenderPass pass = encoder.createRenderPass(() -> "client:fog_blur", fb.getColorAttachmentView(), OptionalInt.empty());

                     boolean var17;
                     try {
                        pass.setPipeline(PIPELINE);
                        pass.setVertexBuffer(0, dummyVertexBuffer);
                        pass.bindTexture("DepthTex", depthView, RenderSystem.getSamplerCache().get(FilterMode.NEAREST));
                        pass.bindTexture("MinecraftTex", colorCopyView, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
                        pass.bindTexture("BlurTex", blurredView, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
                        pass.setUniform("FogData", slice);
                        pass.draw(0, 6);
                        var17 = true;
                     } catch (Throwable var20) {
                        if (pass != null) {
                           try {
                              pass.close();
                           } catch (Throwable var19) {
                              var20.addSuppressed(var19);
                           }
                        }

                        throw var20;
                     }

                     if (pass != null) {
                        pass.close();
                     }

                     return var17;
                  } catch (Exception var21) {
                     return false;
                  }
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   public static boolean c2YHliyAUEb() {
      if (dummyVertexBuffer != null && uniformBuffer != null && uniformData != null) {
         if (kawaseBlur == null) {
            kawaseBlur = new KawaseBlurPipeline();
         }

         return true;
      } else {
         try {
            ByteBuffer dummy = MemoryUtil.memAlloc(4);
            dummy.putInt(0).flip();
            dummyVertexBuffer = RenderSystem.getDevice().createBuffer(() -> "client:fog_blur_dummy_vertex", 32, dummy);
            MemoryUtil.memFree(dummy);
            uniformBuffer = RenderSystem.getDevice().createBuffer(() -> "client:fog_blur_uniform", 136, 256L);
            uniformData = MemoryUtil.memAlloc(256);
            kawaseBlur = new KawaseBlurPipeline();
            return true;
         } catch (Exception var1) {
            return false;
         }
      }
   }

   public static void NkMDMKSbsqO(int width, int height) {
      if (colorCopy == null || width != lastWidth || height != lastHeight) {
         if (colorCopyView != null) {
            colorCopyView.close();
            colorCopyView = null;
         }

         if (colorCopy != null) {
            colorCopy.close();
            colorCopy = null;
         }

         depthCopy = null;
         colorCopy = RenderSystem.getDevice().createTexture(() -> "client:fog_blur_color", 5, TextureFormat.RGBA8, width, height, 1, 1);
         colorCopyView = RenderSystem.getDevice().createTextureView(colorCopy);
         depthCopy = new SimpleFramebuffer("client_fog_blur_depth", width, height, true);
         lastWidth = width;
         lastHeight = height;
      }
   }

   public static void KLFyAhCb0(float near, float far, float distance, float saturation, boolean clientColor, int color1, int color2, int color3, int color4) {
      uniformData.clear();
      uniformData.putFloat(near).putFloat(far).putFloat(distance).putFloat(saturation);
      uniformData.putFloat(clientColor ? 1.0F : 0.0F).putFloat(0.0F).putFloat(0.0F).putFloat(0.0F);
      GnMvf4pD(uniformData, color1);
      GnMvf4pD(uniformData, color2);
      GnMvf4pD(uniformData, color3);
      GnMvf4pD(uniformData, color4);

      while (uniformData.position() < 256) {
         uniformData.put((byte)0);
      }

      uniformData.flip();
   }

   public static void GnMvf4pD(ByteBuffer buf, int argb) {
      buf.putFloat((argb >> 16 & 0xFF) / 255.0F);
      buf.putFloat((argb >> 8 & 0xFF) / 255.0F);
      buf.putFloat((argb & 0xFF) / 255.0F);
      buf.putFloat((argb >>> 24 & 0xFF) / 255.0F);
   }
}
