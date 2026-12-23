package radatiz.arwik.utils.render.shader;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.awt.Color;
import java.nio.ByteBuffer;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public final class ScanWorldCompositePipeline {
   public static final Identifier PIPELINE_ID = Identifier.of("client", "pipeline/scanworld_composite");
   public static final Identifier SHADER_ID = Identifier.of("client", "core/scanworld_composite");
   public static final BlendFunction ADD_BLEND = new BlendFunction(SourceFactor.ONE, DestFactor.ONE, SourceFactor.ONE, DestFactor.ONE);
   public static final RenderPipeline PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
         .withLocation(PIPELINE_ID)
         .withVertexShader(SHADER_ID)
         .withFragmentShader(SHADER_ID)
         .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
         .withUniform("ScanData", UniformType.UNIFORM_BUFFER)
         .withSampler("DepthSampler")
         .withBlend(ADD_BLEND)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withCull(false)
         .build()
   );
   public static final Vector4f COLOR_MODULATOR = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
   public static final Vector3f MODEL_OFFSET = new Vector3f(0.0F, 0.0F, 0.0F);
   public static final Matrix4f TEXTURE_MATRIX = new Matrix4f();
   public static final int BUFFER_SIZE = 256;
   public static final int UNIFORM_RING = 16;
   public GpuBuffer[] uniformBuffers;
   public int uniformRingIndex;
   public GpuBuffer dummyVertexBuffer;
   public ByteBuffer dataBuffer;
   public boolean initialized;

   public void cySgDOdeVMTJ() {
      if (!this.initialized) {
         this.dataBuffer = MemoryUtil.memAlloc(256);
         ByteBuffer dummy = MemoryUtil.memAlloc(4);
         dummy.putInt(0).flip();
         this.dummyVertexBuffer = RenderSystem.getDevice().createBuffer(() -> "client:scanworld_dummy_vertex", 32, dummy);
         MemoryUtil.memFree(dummy);
         this.uniformBuffers = new GpuBuffer[16];
         this.initialized = true;
      }
   }

   public GpuBuffer l5uncefJe() {
      GpuBuffer buf = this.uniformBuffers[this.uniformRingIndex];
      if (buf == null) {
         int idx = this.uniformRingIndex;
         buf = RenderSystem.getDevice().createBuffer(() -> "client:scanworld_uniform_" + idx, 136, 256L);
         this.uniformBuffers[this.uniformRingIndex] = buf;
      }

      this.uniformRingIndex = (this.uniformRingIndex + 1) % 16;
      return buf;
   }

   public void render(
      GpuTextureView targetView,
      GpuTextureView depthView,
      int width,
      int height,
      Vec3d cameraPos,
      Vec3d center,
      Matrix4f invView,
      Matrix4f invProj,
      float radius,
      float bandWidth,
      float fade,
      Color outerColor,
      Color midColor,
      Color innerColor,
      Color scanlineColor
   ) {
      this.cySgDOdeVMTJ();
      this.RQ1UJW(width, height, cameraPos, center, invView, invProj, radius, bandWidth, fade, outerColor, midColor, innerColor, scanlineColor);
      GpuBuffer uniformBuffer = this.l5uncefJe();
      CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
      encoder.writeToBuffer(uniformBuffer.slice(0L, this.dataBuffer.remaining()), this.dataBuffer);
      GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms()
         .write(RenderSystem.getModelViewMatrix(), COLOR_MODULATOR, MODEL_OFFSET, TEXTURE_MATRIX);
      GpuSampler depthSampler = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
      RenderPass pass = encoder.createRenderPass(() -> "client:scanworld_pass", targetView, OptionalInt.empty());

      try {
         pass.setPipeline(PIPELINE);
         pass.setVertexBuffer(0, this.dummyVertexBuffer);
         pass.bindTexture("DepthSampler", depthView, depthSampler);
         RenderSystem.bindDefaultUniforms(pass);
         pass.setUniform("DynamicTransforms", dynamicTransforms);
         pass.setUniform("ScanData", uniformBuffer);
         pass.draw(0, 6);
      } catch (Throwable var24) {
         if (pass != null) {
            try {
               pass.close();
            } catch (Throwable var23) {
               var24.addSuppressed(var23);
            }
         }

         throw var24;
      }

      if (pass != null) {
         pass.close();
      }
   }

   public void RQ1UJW(
      int width,
      int height,
      Vec3d cameraPos,
      Vec3d center,
      Matrix4f invView,
      Matrix4f invProj,
      float radius,
      float bandWidth,
      float fade,
      Color outerColor,
      Color midColor,
      Color innerColor,
      Color scanlineColor
   ) {
      this.dataBuffer.clear();
      nAIkHcHDCu(this.dataBuffer, invView);
      nAIkHcHDCu(this.dataBuffer, invProj);
      this.dataBuffer.putFloat((float)cameraPos.x);
      this.dataBuffer.putFloat((float)cameraPos.y);
      this.dataBuffer.putFloat((float)cameraPos.z);
      this.dataBuffer.putFloat(0.0F);
      this.dataBuffer.putFloat((float)center.x);
      this.dataBuffer.putFloat((float)center.y);
      this.dataBuffer.putFloat((float)center.z);
      this.dataBuffer.putFloat(radius);
      BnRJTzlXSY(this.dataBuffer, outerColor);
      BnRJTzlXSY(this.dataBuffer, midColor);
      BnRJTzlXSY(this.dataBuffer, innerColor);
      BnRJTzlXSY(this.dataBuffer, scanlineColor);
      this.dataBuffer.putFloat(width);
      this.dataBuffer.putFloat(height);
      this.dataBuffer.putFloat(bandWidth);
      this.dataBuffer.putFloat((float)(System.currentTimeMillis() % 1000000L) / 1000.0F);
      this.dataBuffer.putFloat(fade);
      this.dataBuffer.putFloat(0.0F);
      this.dataBuffer.putFloat(0.0F);
      this.dataBuffer.putFloat(0.0F);
      this.dataBuffer.flip();
   }

   public static void BnRJTzlXSY(ByteBuffer buffer, Color color) {
      buffer.putFloat(color.getRed() / 255.0F);
      buffer.putFloat(color.getGreen() / 255.0F);
      buffer.putFloat(color.getBlue() / 255.0F);
      buffer.putFloat(color.getAlpha() / 255.0F);
   }

   public static void nAIkHcHDCu(ByteBuffer buffer, Matrix4f matrix) {
      buffer.putFloat(matrix.m00()).putFloat(matrix.m01()).putFloat(matrix.m02()).putFloat(matrix.m03());
      buffer.putFloat(matrix.m10()).putFloat(matrix.m11()).putFloat(matrix.m12()).putFloat(matrix.m13());
      buffer.putFloat(matrix.m20()).putFloat(matrix.m21()).putFloat(matrix.m22()).putFloat(matrix.m23());
      buffer.putFloat(matrix.m30()).putFloat(matrix.m31()).putFloat(matrix.m32()).putFloat(matrix.m33());
   }

   public void close() {
      if (this.uniformBuffers != null) {
         for (int i = 0; i < this.uniformBuffers.length; i++) {
            if (this.uniformBuffers[i] != null) {
               this.uniformBuffers[i].close();
               this.uniformBuffers[i] = null;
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
