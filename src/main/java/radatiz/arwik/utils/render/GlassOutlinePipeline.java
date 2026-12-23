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
public class GlassOutlinePipeline {
   public static final int MIP_LEVELS = 3;
   public static final Identifier DOWN_PIPELINE_ID = Identifier.of("client", "pipeline/glass_outline_down");
   public static final Identifier DOWN_VSH = Identifier.of("client", "core/glass_outline");
   public static final Identifier DOWN_FSH = Identifier.of("client", "core/glass_outline_down");
   public static final Identifier UP_PIPELINE_ID = Identifier.of("client", "pipeline/glass_outline_up");
   public static final Identifier UP_VSH = Identifier.of("client", "core/glass_outline");
   public static final Identifier UP_FSH = Identifier.of("client", "core/glass_outline_up");
   public static final Identifier COMBINE_PIPELINE_ID = Identifier.of("client", "pipeline/glass_outline_combine");
   public static final Identifier COMBINE_VSH = Identifier.of("client", "core/glass_outline");
   public static final Identifier COMBINE_FSH = Identifier.of("client", "core/glass_outline_combine");
   public static final RenderPipeline DOWN_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
         .withLocation(DOWN_PIPELINE_ID)
         .withVertexShader(DOWN_VSH)
         .withFragmentShader(DOWN_FSH)
         .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
         .withUniform("KawaseOutlineData", UniformType.UNIFORM_BUFFER)
         .withSampler("Sampler0")
         .withBlend(BlendFunction.LIGHTNING)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withCull(false)
         .build()
   );
   public static final RenderPipeline UP_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
         .withLocation(UP_PIPELINE_ID)
         .withVertexShader(UP_VSH)
         .withFragmentShader(UP_FSH)
         .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
         .withUniform("KawaseOutlineData", UniformType.UNIFORM_BUFFER)
         .withSampler("Sampler0")
         .withBlend(BlendFunction.LIGHTNING)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withCull(false)
         .build()
   );
   public static final RenderPipeline COMBINE_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
         .withLocation(COMBINE_PIPELINE_ID)
         .withVertexShader(COMBINE_VSH)
         .withFragmentShader(COMBINE_FSH)
         .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
         .withUniform("OutlineData", UniformType.UNIFORM_BUFFER)
         .withSampler("maskTexture")
         .withSampler("glowTexture")
         .withSampler("sceneTexture")
         .withBlend(BlendFunction.LIGHTNING)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withCull(false)
         .build()
   );
   public static final Vector4f COLOR_MODULATOR = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
   public static final Vector3f MODEL_OFFSET = new Vector3f(0.0F, 0.0F, 0.0F);
   public static final Matrix4f TEXTURE_MATRIX = new Matrix4f();
   public final GpuTexture[] mipTextures = new GpuTexture[3];
   public final GpuTextureView[] mipViews = new GpuTextureView[3];
   public final int[] mipWidths = new int[3];
   public final int[] mipHeights = new int[3];
   public static final int MAX_FRIEND_RECTS = 8;
   public GpuBuffer kawaseBuffer;
   public GpuBuffer combineBuffer;
   public GpuBuffer dummyVertexBuffer;
   public ByteBuffer kawaseData;
   public ByteBuffer combineData;
   public boolean initialized = false;
   public int lastWidth = 0;
   public int lastHeight = 0;
   public boolean shimmerEnabled = true;
   public float shimmerWidth = 0.04F;
   public float shimmerPeriodSec = 5.0F;
   public final float[] friendRects = new float[32];
   public int friendCount = 0;

   public void setShimmerEnabled(boolean enabled) {
      this.shimmerEnabled = enabled;
   }

   public void setShimmerWidth(float width) {
      this.shimmerWidth = Math.max(0.005F, width);
   }

   public void setShimmerPeriodSec(float sec) {
      this.shimmerPeriodSec = Math.max(0.5F, sec);
   }

   public void setFriendRects(float[] rects, int count) {
      this.friendCount = Math.min(count, 8);
      System.arraycopy(rects, 0, this.friendRects, 0, this.friendCount * 4);
   }

   public void mInPccHwSlY() {
      if (!this.initialized) {
         this.kawaseData = MemoryUtil.memAlloc(16);
         this.combineData = MemoryUtil.memAlloc(208);
         ByteBuffer dummy = MemoryUtil.memAlloc(4);
         dummy.putInt(0);
         dummy.flip();
         this.dummyVertexBuffer = RenderSystem.getDevice().createBuffer(() -> "minecraft:glass_outline_dummy_vertex", 32, dummy);
         MemoryUtil.memFree(dummy);
         this.kawaseBuffer = RenderSystem.getDevice().createBuffer(() -> "minecraft:glass_outline_kawase_ubo", 136, 16L);
         this.combineBuffer = RenderSystem.getDevice().createBuffer(() -> "minecraft:glass_outline_combine_ubo", 136, 208L);
         this.initialized = true;
      }
   }

   public void fRUVWxcp(int width, int height) {
      if (width != this.lastWidth || height != this.lastHeight || this.mipTextures[0] == null) {
         this.tZcnm3PRXgh();
         int w = width;
         int h = height;

         for (int i = 0; i < 3; i++) {
            w = Math.max(1, w / 2);
            h = Math.max(1, h / 2);
            this.mipWidths[i] = w;
            this.mipHeights[i] = h;
            int idx = i;
            this.mipTextures[i] = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_outline_mip_" + idx, 12, TextureFormat.RGBA8, w, h, 1, 1);
            this.mipViews[i] = RenderSystem.getDevice().createTextureView(this.mipTextures[i]);
         }

         this.lastWidth = width;
         this.lastHeight = height;
      }
   }

   public void tZcnm3PRXgh() {
      for (int i = 0; i < 3; i++) {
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

   public void AavwqvPFP(CommandEncoder encoder, float halfPixelX, float halfPixelY, float offset) {
      this.kawaseData.clear();
      this.kawaseData.putFloat(halfPixelX);
      this.kawaseData.putFloat(halfPixelY);
      this.kawaseData.putFloat(offset);
      this.kawaseData.putFloat(0.0F);
      this.kawaseData.flip();
      encoder.writeToBuffer(this.kawaseBuffer.slice(), this.kawaseData);
   }

   public void SMGkSR8C(
      CommandEncoder encoder,
      int width,
      int height,
      int fillColor,
      int outlineColor,
      int outlineWidth,
      int glowMode,
      float shimmerT,
      boolean useItemColor,
      float itemColorReach
   ) {
      this.combineData.clear();
      this.ysoX9wPPzCgI(fillColor);
      this.ysoX9wPPzCgI(outlineColor);
      this.combineData.putFloat(1.0F / width);
      this.combineData.putFloat(1.0F / height);
      this.combineData.putFloat(outlineWidth);
      this.combineData.putFloat(this.friendCount);
      this.combineData.putFloat(glowMode);
      this.combineData.putFloat(0.0F);
      this.combineData.putFloat(shimmerT);
      this.combineData.putFloat(this.shimmerEnabled ? 1.0F : 0.0F);
      this.combineData.putFloat(this.shimmerWidth);
      this.combineData.putFloat(useItemColor ? 1.0F : 0.0F);
      this.combineData.putFloat(itemColorReach);
      this.combineData.putFloat(0.0F);

      for (int i = 0; i < 8; i++) {
         int base = i * 4;
         if (i < this.friendCount) {
            this.combineData.putFloat(this.friendRects[base]);
            this.combineData.putFloat(this.friendRects[base + 1]);
            this.combineData.putFloat(this.friendRects[base + 2]);
            this.combineData.putFloat(this.friendRects[base + 3]);
         } else {
            this.combineData.putFloat(0.0F);
            this.combineData.putFloat(0.0F);
            this.combineData.putFloat(0.0F);
            this.combineData.putFloat(0.0F);
         }
      }

      this.combineData.flip();
      encoder.writeToBuffer(this.combineBuffer.slice(), this.combineData);
   }

   public void ysoX9wPPzCgI(int argb) {
      this.combineData.putFloat((argb >> 16 & 0xFF) / 255.0F);
      this.combineData.putFloat((argb >> 8 & 0xFF) / 255.0F);
      this.combineData.putFloat((argb & 0xFF) / 255.0F);
      this.combineData.putFloat((argb >> 24 & 0xFF) / 255.0F);
   }

   public void renderOutline(
      GpuTextureView maskView,
      GpuTextureView targetView,
      int width,
      int height,
      float glowStrength,
      int outlineWidth,
      int glowMode,
      int fillColor,
      int outlineColor
   ) {
      this.renderOutline(maskView, targetView, width, height, glowStrength, outlineWidth, glowMode, fillColor, outlineColor, maskView, false);
   }

   public void renderOutline(
      GpuTextureView maskView,
      GpuTextureView targetView,
      int width,
      int height,
      float glowStrength,
      int outlineWidth,
      int glowMode,
      int fillColor,
      int outlineColor,
      GpuTextureView sceneView,
      boolean useItemColor
   ) {
      this.mInPccHwSlY();
      this.fRUVWxcp(width, height);
      CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
      GpuSampler linearSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
      GpuTextureView currentInput = maskView;
      int inputW = width;
      int inputH = height;

      for (int i = 0; i < 3; i++) {
         this.AavwqvPFP(encoder, 0.5F / inputW, 0.5F / inputH, 1.0F);
         GpuBufferSlice dt = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), COLOR_MODULATOR, MODEL_OFFSET, TEXTURE_MATRIX);
         GpuTextureView src = currentInput;
         int fi = i;
         RenderPass rp = encoder.createRenderPass(() -> "minecraft:glass_outline_down_" + fi, this.mipViews[i], OptionalInt.of(0));

         try {
            rp.setPipeline(DOWN_PIPELINE);
            rp.setVertexBuffer(0, this.dummyVertexBuffer);
            rp.bindTexture("Sampler0", src, linearSampler);
            RenderSystem.bindDefaultUniforms(rp);
            rp.setUniform("DynamicTransforms", dt);
            rp.setUniform("KawaseOutlineData", this.kawaseBuffer);
            rp.draw(0, 6);
         } catch (Throwable var30) {
            if (rp != null) {
               try {
                  rp.close();
               } catch (Throwable var27) {
                  var30.addSuppressed(var27);
               }
            }

            throw var30;
         }

         if (rp != null) {
            rp.close();
         }

         currentInput = this.mipViews[i];
         inputW = this.mipWidths[i];
         inputH = this.mipHeights[i];
      }

      for (int i = 2; i > 0; i--) {
         float rawOffset = Math.max(0.5F, glowStrength / 4.0F);
         float offset = Math.min(rawOffset, 4.0F);
         this.AavwqvPFP(encoder, 0.5F / this.mipWidths[i], 0.5F / this.mipHeights[i], offset);
         GpuBufferSlice dt = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), COLOR_MODULATOR, MODEL_OFFSET, TEXTURE_MATRIX);
         int fi = i;
         RenderPass rp = encoder.createRenderPass(() -> "minecraft:glass_outline_up_" + (fi - 1), this.mipViews[fi - 1], OptionalInt.of(0));

         try {
            rp.setPipeline(UP_PIPELINE);
            rp.setVertexBuffer(0, this.dummyVertexBuffer);
            rp.bindTexture("Sampler0", this.mipViews[fi], linearSampler);
            RenderSystem.bindDefaultUniforms(rp);
            rp.setUniform("DynamicTransforms", dt);
            rp.setUniform("KawaseOutlineData", this.kawaseBuffer);
            rp.draw(0, 6);
         } catch (Throwable var29) {
            if (rp != null) {
               try {
                  rp.close();
               } catch (Throwable var26) {
                  var29.addSuppressed(var26);
               }
            }

            throw var29;
         }

         if (rp != null) {
            rp.close();
         }
      }

      long periodMs = (long)(this.shimmerPeriodSec * 1000.0F);
      float shimmerT = (float)(System.currentTimeMillis() % periodMs) / (float)periodMs;
      float itemColorReach = Math.max(8.0F, glowStrength + outlineWidth + 6.0F);
      this.SMGkSR8C(encoder, width, height, fillColor, outlineColor, outlineWidth, glowMode, shimmerT, useItemColor, itemColorReach);
      GpuBufferSlice dt = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), COLOR_MODULATOR, MODEL_OFFSET, TEXTURE_MATRIX);
      RenderPass rp = encoder.createRenderPass(() -> "minecraft:glass_outline_combine", targetView, OptionalInt.empty());

      try {
         rp.setPipeline(COMBINE_PIPELINE);
         rp.setVertexBuffer(0, this.dummyVertexBuffer);
         rp.bindTexture("maskTexture", maskView, linearSampler);
         rp.bindTexture("glowTexture", this.mipViews[0], linearSampler);
         rp.bindTexture("sceneTexture", sceneView, linearSampler);
         RenderSystem.bindDefaultUniforms(rp);
         rp.setUniform("DynamicTransforms", dt);
         rp.setUniform("OutlineData", this.combineBuffer);
         rp.draw(0, 6);
      } catch (Throwable var28) {
         if (rp != null) {
            try {
               rp.close();
            } catch (Throwable var25) {
               var28.addSuppressed(var25);
            }
         }

         throw var28;
      }

      if (rp != null) {
         rp.close();
      }
   }

   public void close() {
      this.tZcnm3PRXgh();
      if (this.kawaseBuffer != null) {
         this.kawaseBuffer.close();
         this.kawaseBuffer = null;
      }

      if (this.combineBuffer != null) {
         this.combineBuffer.close();
         this.combineBuffer = null;
      }

      if (this.dummyVertexBuffer != null) {
         this.dummyVertexBuffer.close();
         this.dummyVertexBuffer = null;
      }

      if (this.kawaseData != null) {
         MemoryUtil.memFree(this.kawaseData);
         this.kawaseData = null;
      }

      if (this.combineData != null) {
         MemoryUtil.memFree(this.combineData);
         this.combineData = null;
      }

      this.initialized = false;
      this.lastWidth = 0;
      this.lastHeight = 0;
   }
}
