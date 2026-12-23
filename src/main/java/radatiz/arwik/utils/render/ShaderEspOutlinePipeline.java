package radatiz.arwik.utils.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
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
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class ShaderEspOutlinePipeline {
   public static final int MAX_MIPS = 5;
   public static final int UBO_SIZE = 112;
   public static final Identifier VSH = Identifier.of("client", "core/shader_esp_glow");
   public static final RenderPipeline DOWN_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
         .withLocation(Identifier.of("client", "pipeline/shader_esp_down"))
         .withVertexShader(VSH)
         .withFragmentShader(Identifier.of("client", "core/shader_esp_down"))
         .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
         .withUniform("EspKawaseData", UniformType.UNIFORM_BUFFER)
         .withSampler("Sampler0")
         .withBlend(BlendFunction.LIGHTNING)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withCull(false)
         .build()
   );
   public static final RenderPipeline UP_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
         .withLocation(Identifier.of("client", "pipeline/shader_esp_up"))
         .withVertexShader(VSH)
         .withFragmentShader(Identifier.of("client", "core/shader_esp_up"))
         .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
         .withUniform("EspKawaseData", UniformType.UNIFORM_BUFFER)
         .withSampler("Sampler0")
         .withBlend(BlendFunction.LIGHTNING)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withCull(false)
         .build()
   );
   public static final RenderPipeline COMBINE_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
         .withLocation(Identifier.of("client", "pipeline/shader_esp_combine"))
         .withVertexShader(VSH)
         .withFragmentShader(Identifier.of("client", "core/shader_esp_combine"))
         .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
         .withUniform("EspData", UniformType.UNIFORM_BUFFER)
         .withSampler("maskTexture")
         .withSampler("glowTexture")
         .withBlend(BlendFunction.LIGHTNING)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withCull(false)
         .build()
   );
   public static final Vector4f COLOR_MODULATOR = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
   public static final Vector3f MODEL_OFFSET = new Vector3f(0.0F, 0.0F, 0.0F);
   public static final Matrix4f TEXTURE_MATRIX = new Matrix4f();
   public final GpuTexture[] mipTextures = new GpuTexture[5];
   public final GpuTextureView[] mipViews = new GpuTextureView[5];
   public final int[] mipWidths = new int[5];
   public final int[] mipHeights = new int[5];
   public GpuBuffer kawaseBuffer;
   public GpuBuffer espBuffer;
   public GpuBuffer dummyVertexBuffer;
   public ByteBuffer kawaseData;
   public ByteBuffer espData;
   public boolean initialized = false;
   public int lastWidth = 0;
   public int lastHeight = 0;

   public void IFeUSGNC() {
      if (!this.initialized) {
         this.kawaseData = MemoryUtil.memAlloc(16);
         this.espData = MemoryUtil.memAlloc(112);
         ByteBuffer dummy = MemoryUtil.memAlloc(4);
         dummy.putInt(0);
         dummy.flip();
         this.dummyVertexBuffer = RenderSystem.getDevice().createBuffer(() -> "minecraft:shader_esp_dummy_vertex", 32, dummy);
         MemoryUtil.memFree(dummy);
         this.kawaseBuffer = RenderSystem.getDevice().createBuffer(() -> "minecraft:shader_esp_kawase_ubo", 136, 16L);
         this.espBuffer = RenderSystem.getDevice().createBuffer(() -> "minecraft:shader_esp_ubo", 136, 112L);
         this.initialized = true;
      }
   }

   public void N5LGVCWqY(int width, int height) {
      if (width != this.lastWidth || height != this.lastHeight || this.mipTextures[0] == null) {
         this.fNC4C0XcOWFC();
         int w = width;
         int h = height;

         for (int i = 0; i < 5; i++) {
            w = Math.max(1, w / 2);
            h = Math.max(1, h / 2);
            this.mipWidths[i] = w;
            this.mipHeights[i] = h;
            int idx = i;
            this.mipTextures[i] = RenderSystem.getDevice().createTexture(() -> "minecraft:shader_esp_mip_" + idx, 12, TextureFormat.RGBA8, w, h, 1, 1);
            this.mipViews[i] = RenderSystem.getDevice().createTextureView(this.mipTextures[i]);
         }

         this.lastWidth = width;
         this.lastHeight = height;
      }
   }

   public void fNC4C0XcOWFC() {
      for (int i = 0; i < 5; i++) {
         if (this.mipViews[i] != null) {
            this.mipViews[i].close();
            this.mipViews[i] = null;
         }

         if (this.mipTextures[i] != null) {
            this.mipTextures[i].close();
            this.mipTextures[i] = null;
         }
      }
   }

   public void jhNzkHDAifxL(CommandEncoder encoder, float halfPixelX, float halfPixelY, float offset) {
      this.kawaseData.clear();
      this.kawaseData.putFloat(halfPixelX);
      this.kawaseData.putFloat(halfPixelY);
      this.kawaseData.putFloat(offset);
      this.kawaseData.putFloat(0.0F);
      this.kawaseData.flip();
      encoder.writeToBuffer(this.kawaseBuffer.slice(), this.kawaseData);
   }

   public void Gv0ATJHc(CommandEncoder encoder, int width, int height, ShaderEspOutlinePipeline.Params p) {
      this.espData.clear();
      this.BfNsOrQuJo(p.color);
      this.espData.putFloat(RjV1snpa(p.opacity, 0.0F, 1.0F));
      this.BfNsOrQuJo(p.friendColor);
      this.espData.putFloat(p.friendEnabled ? 1.0F : 0.0F);
      this.espData.putFloat(1.0F / width);
      this.espData.putFloat(1.0F / height);
      this.espData.putFloat(Math.max(0, Math.min(5, p.outlineWidth)));
      this.espData.putFloat(p.outlineMode);
      this.espData.putFloat(Math.max(0.0F, p.glowStrength));
      this.espData.putFloat(Math.max(0.05F, p.glowFalloff));
      this.espData.putFloat(Math.max(0.0F, p.fillOpacity));
      this.espData.putFloat(Math.max(0.0F, p.innerGlow));
      this.espData.putFloat(Math.max(0.0F, p.outlineStrength));
      this.espData.putFloat(RjV1snpa(p.outlineWhite, 0.0F, 1.0F));
      this.espData.putFloat(p.glowEnabled ? 1.0F : 0.0F);
      this.espData.putFloat(p.fillEnabled ? 1.0F : 0.0F);
      this.espData.putFloat(KczQMWQeC(p.shimmerPeriodSec));
      this.espData.putFloat(p.shimmerEnabled ? 1.0F : 0.0F);
      this.espData.putFloat(Math.max(0.005F, p.shimmerWidth));
      this.espData.putFloat(Math.max(0.0F, p.shimmerBrightness));
      this.espData.putFloat(p.pulseEnabled ? RjV1snpa(p.pulseAmount, 0.0F, 1.0F) : 0.0F);
      this.espData.putFloat(KczQMWQeC(1.0F / Math.max(0.05F, p.pulseSpeed)));
      this.espData.putFloat(Math.max(0.0F, p.saturation));
      this.espData.putFloat(p.outlineEnabled ? 1.0F : 0.0F);
      this.espData.flip();
      encoder.writeToBuffer(this.espBuffer.slice(), this.espData);
   }

   public void BfNsOrQuJo(int argb) {
      this.espData.putFloat((argb >> 16 & 0xFF) / 255.0F);
      this.espData.putFloat((argb >> 8 & 0xFF) / 255.0F);
      this.espData.putFloat((argb & 0xFF) / 255.0F);
   }

   public static float RjV1snpa(float v, float min, float max) {
      return v < min ? min : Math.min(v, max);
   }

   public static float KczQMWQeC(float periodSec) {
      long periodMs = Math.max(1L, (long)(periodSec * 1000.0F));
      return (float)(System.currentTimeMillis() % periodMs) / (float)periodMs;
   }

   public void render(GpuTextureView maskView, GpuTextureView targetView, int width, int height, ShaderEspOutlinePipeline.Params p) {
      this.IFeUSGNC();
      this.N5LGVCWqY(width, height);
      float radius = RjV1snpa(p.glowRadius, 0.0F, 1.0F);
      int levels = Math.max(1, Math.min(5, 1 + Math.round(radius * 4.0F)));
      float upOffset = 0.5F + radius * 3.5F;
      CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
      GpuSampler linearSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
      GpuTextureView currentInput = maskView;
      int inputW = width;
      int inputH = height;

      for (int i = 0; i < levels; i++) {
         this.jhNzkHDAifxL(encoder, 0.5F / inputW, 0.5F / inputH, 1.0F);
         GpuBufferSlice dt = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), COLOR_MODULATOR, MODEL_OFFSET, TEXTURE_MATRIX);
         GpuTextureView src = currentInput;
         int fi = i;
         RenderPass rp = encoder.createRenderPass(() -> "minecraft:shader_esp_down_" + fi, this.mipViews[i], OptionalInt.of(0));

         try {
            rp.setPipeline(DOWN_PIPELINE);
            rp.setVertexBuffer(0, this.dummyVertexBuffer);
            rp.bindTexture("Sampler0", src, linearSampler);
            RenderSystem.bindDefaultUniforms(rp);
            rp.setUniform("DynamicTransforms", dt);
            rp.setUniform("EspKawaseData", this.kawaseBuffer);
            rp.draw(0, 6);
         } catch (Throwable var26) {
            if (rp != null) {
               try {
                  rp.close();
               } catch (Throwable var23) {
                  var26.addSuppressed(var23);
               }
            }

            throw var26;
         }

         if (rp != null) {
            rp.close();
         }

         currentInput = this.mipViews[i];
         inputW = this.mipWidths[i];
         inputH = this.mipHeights[i];
      }

      for (int i = levels - 1; i > 0; i--) {
         this.jhNzkHDAifxL(encoder, 0.5F / this.mipWidths[i], 0.5F / this.mipHeights[i], upOffset);
         GpuBufferSlice dt = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), COLOR_MODULATOR, MODEL_OFFSET, TEXTURE_MATRIX);
         int fi = i;
         RenderPass rp = encoder.createRenderPass(() -> "minecraft:shader_esp_up_" + (fi - 1), this.mipViews[fi - 1], OptionalInt.of(0));

         try {
            rp.setPipeline(UP_PIPELINE);
            rp.setVertexBuffer(0, this.dummyVertexBuffer);
            rp.bindTexture("Sampler0", this.mipViews[fi], linearSampler);
            RenderSystem.bindDefaultUniforms(rp);
            rp.setUniform("DynamicTransforms", dt);
            rp.setUniform("EspKawaseData", this.kawaseBuffer);
            rp.draw(0, 6);
         } catch (Throwable var25) {
            if (rp != null) {
               try {
                  rp.close();
               } catch (Throwable var22) {
                  var25.addSuppressed(var22);
               }
            }

            throw var25;
         }

         if (rp != null) {
            rp.close();
         }
      }

      this.Gv0ATJHc(encoder, width, height, p);
      GpuBufferSlice dt = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), COLOR_MODULATOR, MODEL_OFFSET, TEXTURE_MATRIX);
      RenderPass rp = encoder.createRenderPass(() -> "minecraft:shader_esp_combine", targetView, OptionalInt.empty());

      try {
         rp.setPipeline(COMBINE_PIPELINE);
         rp.setVertexBuffer(0, this.dummyVertexBuffer);
         rp.bindTexture("maskTexture", maskView, linearSampler);
         rp.bindTexture("glowTexture", this.mipViews[0], linearSampler);
         RenderSystem.bindDefaultUniforms(rp);
         rp.setUniform("DynamicTransforms", dt);
         rp.setUniform("EspData", this.espBuffer);
         rp.draw(0, 6);
      } catch (Throwable var24) {
         if (rp != null) {
            try {
               rp.close();
            } catch (Throwable var21) {
               var24.addSuppressed(var21);
            }
         }

         throw var24;
      }

      if (rp != null) {
         rp.close();
      }
   }

   public void close() {
      this.fNC4C0XcOWFC();
      if (this.kawaseBuffer != null) {
         this.kawaseBuffer.close();
         this.kawaseBuffer = null;
      }

      if (this.espBuffer != null) {
         this.espBuffer.close();
         this.espBuffer = null;
      }

      if (this.dummyVertexBuffer != null) {
         this.dummyVertexBuffer.close();
         this.dummyVertexBuffer = null;
      }

      if (this.kawaseData != null) {
         MemoryUtil.memFree(this.kawaseData);
         this.kawaseData = null;
      }

      if (this.espData != null) {
         MemoryUtil.memFree(this.espData);
         this.espData = null;
      }

      this.initialized = false;
      this.lastWidth = 0;
      this.lastHeight = 0;
   }

   @Environment(EnvType.CLIENT)
   public static final class Params {
      public int color = -16711681;
      public int friendColor = -11141291;
      public boolean friendEnabled = true;
      public float opacity = 1.0F;
      public float saturation = 1.0F;
      public boolean glowEnabled = true;
      public float glowRadius = 0.5F;
      public float glowStrength = 1.4F;
      public float glowFalloff = 1.2F;
      public boolean fillEnabled = true;
      public float fillOpacity = 0.35F;
      public float innerGlow = 0.5F;
      public boolean outlineEnabled = true;
      public int outlineWidth = 2;
      public int outlineMode = 0;
      public float outlineStrength = 1.5F;
      public float outlineWhite = 0.5F;
      public boolean pulseEnabled = false;
      public float pulseSpeed = 1.0F;
      public float pulseAmount = 0.3F;
      public boolean shimmerEnabled = true;
      public float shimmerWidth = 0.04F;
      public float shimmerPeriodSec = 5.0F;
      public float shimmerBrightness = 0.8F;
   }
}
