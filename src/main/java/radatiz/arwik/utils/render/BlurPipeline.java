package radatiz.arwik.utils.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class BlurPipeline implements DrawBatcher.Batched {
   public static final Identifier PIPELINE_ID = Identifier.of("client", "pipeline/blur");
   public static final Identifier VERTEX_SHADER = Identifier.of("client", "core/blur");
   public static final Identifier FRAGMENT_SHADER = Identifier.of("client", "core/blur");
   public static final float FIXED_GUI_SCALE = 2.0F;
   public static final RenderPipeline PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
         .withLocation(PIPELINE_ID)
         .withVertexShader(VERTEX_SHADER)
         .withFragmentShader(FRAGMENT_SHADER)
         .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
         .withUniform("BlurData", UniformType.UNIFORM_BUFFER)
         .withSampler("Sampler0")
         .withBlend(BlendFunction.TRANSLUCENT)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withCull(false)
         .build()
   );
   public static final int BUFFER_SIZE = 128;
   public static final int UNIFORM_RING = 64;
   public GpuBuffer[] uniformBuffers;
   public int uniformRingIndex = 0;
   public GpuBuffer dummyVertexBuffer;
   public ByteBuffer dataBuffer;
   public boolean initialized = false;
   public final ArrayList<GpuBuffer> pendingDraws = new ArrayList<>();

   public int k0vbExVOreC() {
      MinecraftClient client = MinecraftClient.getInstance();
      return client != null && client.getWindow() != null ? (int)Math.ceil(client.getWindow().getFramebufferWidth() / 2.0) : 960;
   }

   public int AgS27GH() {
      MinecraftClient client = MinecraftClient.getInstance();
      return client != null && client.getWindow() != null ? (int)Math.ceil(client.getWindow().getFramebufferHeight() / 2.0) : 540;
   }

   public void VzZbnp() {
      if (!this.initialized) {
         this.dataBuffer = MemoryUtil.memAlloc(128);
         ByteBuffer dummyData = MemoryUtil.memAlloc(4);
         dummyData.putInt(0);
         dummyData.flip();
         this.dummyVertexBuffer = RenderSystem.getDevice().createBuffer(() -> "client:blur_vertex", 32, dummyData);
         MemoryUtil.memFree(dummyData);
         this.uniformBuffers = new GpuBuffer[64];
         this.initialized = true;
      }
   }

   public GpuBuffer CrkHeRMe() {
      GpuBuffer buf = this.uniformBuffers[this.uniformRingIndex];
      if (buf == null) {
         int idx = this.uniformRingIndex;
         buf = RenderSystem.getDevice().createBuffer(() -> "client:blur_uniform_" + idx, 136, 128L);
         this.uniformBuffers[this.uniformRingIndex] = buf;
      }

      this.uniformRingIndex = (this.uniformRingIndex + 1) % 64;
      return buf;
   }

   public void drawBlur(float x, float y, float width, float height, float radius, float[] radii, int color) {
      this.vVHPtz(x, y, width, height, radius, radii, color, 0.0F, 0.0F, 0.0F, 0.0F);
   }

   public void drawGlassBlur(
      float x, float y, float width, float height, float alpha, float[] radii, int tintColor, float distortion, float waveSize, float edgeLight, float shine
   ) {
      this.vVHPtz(x, y, width, height, alpha, radii, tintColor, distortion, waveSize, edgeLight, shine);
   }

   public void vVHPtz(
      float x, float y, float width, float height, float radius, float[] radii, int color, float distortion, float waveSize, float edgeLight, float shine
   ) {
      ScreenBlur.markUsed();
      if (ScreenBlur.isReady()) {
         MinecraftClient client = MinecraftClient.getInstance();
         if (client.getFramebuffer() != null) {
            this.VzZbnp();
            int fbWidth = ScreenBlur.getCachedWidth();
            int fbHeight = ScreenBlur.getCachedHeight();
            int fixedScreenWidth = this.k0vbExVOreC();
            int fixedScreenHeight = this.AgS27GH();
            this.y7rnzun(
               x, y, width, height, fixedScreenWidth, fixedScreenHeight, fbWidth, fbHeight, 2.0F, radius, radii, color, distortion, waveSize, edgeLight, shine
            );
            GpuBuffer uniformBuffer = this.CrkHeRMe();
            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(uniformBuffer.slice(0L, this.dataBuffer.remaining()), this.dataBuffer);
            this.pendingDraws.add(uniformBuffer);
            if (DrawBatcher.isEnabled()) {
               DrawBatcher.register(this);
               if (this.pendingDraws.size() >= 64) {
                  DrawBatcher.drawImmediate(this);
               }
            } else {
               DrawBatcher.flushPending();
               DrawBatcher.drawImmediate(this);
            }
         }
      }
   }

   @Override
   public int batchLayer() {
      return -1;
   }

   @Override
   public void uploadBatch(CommandEncoder encoder) {
   }

   @Override
   public void drawBatch(RenderPass pass) {
      if (!this.pendingDraws.isEmpty()) {
         if (!ScreenBlur.isReady()) {
            this.pendingDraws.clear();
         } else {
            GpuSampler sampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
            pass.setPipeline(PIPELINE);
            pass.setVertexBuffer(0, this.dummyVertexBuffer);
            pass.bindTexture("Sampler0", ScreenBlur.getBlurredView(), sampler);

            for (GpuBuffer uniformBuffer : this.pendingDraws) {
               pass.setUniform("BlurData", uniformBuffer);
               pass.draw(0, 6);
            }

            this.pendingDraws.clear();
         }
      }
   }

   @Override
   public void discardBatch() {
      this.pendingDraws.clear();
   }

   public void flush() {
      if (!this.pendingDraws.isEmpty()) {
         DrawBatcher.drawImmediate(this);
      }
   }

   public void y7rnzun(
      float x,
      float y,
      float width,
      float height,
      float screenWidth,
      float screenHeight,
      int fbWidth,
      int fbHeight,
      float guiScale,
      float blurRadius,
      float[] radii,
      int color,
      float distortion,
      float waveSize,
      float edgeLight,
      float shine
   ) {
      this.dataBuffer.clear();
      this.dataBuffer.putFloat(x);
      this.dataBuffer.putFloat(y);
      this.dataBuffer.putFloat(width);
      this.dataBuffer.putFloat(height);
      this.dataBuffer.putFloat(screenWidth);
      this.dataBuffer.putFloat(screenHeight);
      this.dataBuffer.putFloat(guiScale);
      this.dataBuffer.putFloat(blurRadius);
      this.dataBuffer.putFloat(fbWidth);
      this.dataBuffer.putFloat(fbHeight);
      this.dataBuffer.putFloat(0.0F);
      this.dataBuffer.putFloat(0.0F);
      this.dataBuffer.putFloat(radii[0]);
      this.dataBuffer.putFloat(radii[1]);
      this.dataBuffer.putFloat(radii[2]);
      this.dataBuffer.putFloat(radii[3]);
      float a = (color >> 24 & 0xFF) / 255.0F;
      float r = (color >> 16 & 0xFF) / 255.0F;
      float g = (color >> 8 & 0xFF) / 255.0F;
      float b = (color & 0xFF) / 255.0F;
      this.dataBuffer.putFloat(r);
      this.dataBuffer.putFloat(g);
      this.dataBuffer.putFloat(b);
      this.dataBuffer.putFloat(a);
      this.dataBuffer.putFloat(Math.max(0.0F, distortion));
      this.dataBuffer.putFloat(Math.max(0.0F, waveSize));
      this.dataBuffer.putFloat(Math.max(0.0F, edgeLight));
      this.dataBuffer.putFloat(Math.max(0.0F, shine));
      this.dataBuffer.flip();
   }

   public void close() {
      this.pendingDraws.clear();
      if (this.uniformBuffers != null) {
         for (GpuBuffer buf : this.uniformBuffers) {
            if (buf != null) {
               buf.close();
            }
         }

         this.uniformBuffers = null;
      }

      this.uniformRingIndex = 0;
      if (this.dummyVertexBuffer != null) {
         this.dummyVertexBuffer.close();
         this.dummyVertexBuffer = null;
      }

      if (this.dataBuffer != null) {
         MemoryUtil.memFree(this.dataBuffer);
         this.dataBuffer = null;
      }

      this.initialized = false;
   }
}
