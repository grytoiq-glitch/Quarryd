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
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.awt.Color;
import java.nio.ByteBuffer;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;
import radatiz.arwik.module.impl.render.ShaderSky;

@Environment(EnvType.CLIENT)
public class ShaderSkyRenderer {
   public static final Identifier SHADER_PIPELINE_ID = Identifier.of("client", "pipeline/shader_sky");
   public static final Identifier BLUR_PIPELINE_ID = Identifier.of("client", "pipeline/shader_sky_blur");
   public static final Identifier VERTEX_SHADER = Identifier.of("client", "core/shader_sky");
   public static final Identifier FULLSCREEN_VERTEX_SHADER = Identifier.of("client", "core/shader_sky_fullscreen");
   public static final Identifier SHADER_FRAGMENT = Identifier.of("client", "core/shader_sky");
   public static final Identifier BLUR_FRAGMENT = Identifier.of("client", "core/shader_sky_blur");
   public static final RenderPipeline SHADER_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
         .withLocation(SHADER_PIPELINE_ID)
         .withVertexShader(VERTEX_SHADER)
         .withFragmentShader(SHADER_FRAGMENT)
         .withVertexFormat(VertexFormats.POSITION, DrawMode.TRIANGLES)
         .withUniform("ShaderSkyData", UniformType.UNIFORM_BUFFER)
         .withBlend(BlendFunction.TRANSLUCENT)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withCull(false)
         .build()
   );
   public static final RenderPipeline BLUR_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
         .withLocation(BLUR_PIPELINE_ID)
         .withVertexShader(FULLSCREEN_VERTEX_SHADER)
         .withFragmentShader(BLUR_FRAGMENT)
         .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
         .withUniform("ShaderSkyData", UniformType.UNIFORM_BUFFER)
         .withSampler("Sampler0")
         .withBlend(BlendFunction.TRANSLUCENT)
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(false)
         .withCull(false)
         .build()
   );
   public static final Vector4f COLOR_MODULATOR = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
   public static final Vector3f MODEL_OFFSET = new Vector3f(0.0F, 0.0F, 0.0F);
   public static final Matrix4f TEXTURE_MATRIX = new Matrix4f();
   public static final int BUFFER_SIZE = 96;
   public static ShaderSkyRenderer instance;
   public final MinecraftClient client;
   public final KawaseBlurPipeline blurPipeline = new KawaseBlurPipeline();
   public GpuBuffer uniformBuffer;
   public GpuBuffer dummyVertexBuffer;
   public GpuBuffer celestialVertexBuffer;
   public ByteBuffer dataBuffer;
   public boolean initialized = false;
   public boolean enabled = false;
   public long startTime = System.currentTimeMillis();

   public ShaderSkyRenderer() {
      this.client = MinecraftClient.getInstance();
      instance = this;
   }

   public static ShaderSkyRenderer getInstance() {
      if (instance == null) {
         instance = new ShaderSkyRenderer();
      }

      return instance;
   }

   public void setEnabled(boolean enabled) {
      this.enabled = enabled;
      if (enabled) {
         this.XZaJ2Y();
         this.startTime = System.currentTimeMillis();
      }
   }

   public void XZaJ2Y() {
      if (!this.initialized) {
         this.dataBuffer = MemoryUtil.memAlloc(96);
         ByteBuffer dummy = MemoryUtil.memAlloc(4);
         dummy.putInt(0);
         dummy.flip();
         this.dummyVertexBuffer = RenderSystem.getDevice().createBuffer(() -> "client:shader_sky_dummy_vertex", 32, dummy);
         MemoryUtil.memFree(dummy);
         this.uniformBuffer = RenderSystem.getDevice().createBuffer(() -> "client:shader_sky_uniform", 136, 96L);
         ByteBuffer celestialVertices = jmJlimArp();
         this.celestialVertexBuffer = RenderSystem.getDevice().createBuffer(() -> "client:shader_sky_celestial_vertex", 32, celestialVertices);
         MemoryUtil.memFree(celestialVertices);
         this.initialized = true;
      }
   }

   public void renderSky() {
      ShaderSky module = ShaderSky.getInstance();
      if (this.enabled && module != null && module.isEnabled()) {
         if (module.mode.is("Blur")) {
            Framebuffer framebuffer = this.client.getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachmentView() != null) {
               this.XZaJ2Y();
               this.XodrqVQPEACL(framebuffer, module);
            }
         }
      }
   }

   public void renderCelestialShader() {
      ShaderSky module = ShaderSky.getInstance();
      if (this.enabled && module != null && module.isEnabled() && !module.mode.is("Blur")) {
         Framebuffer framebuffer = this.client.getFramebuffer();
         if (framebuffer != null && framebuffer.getColorAttachmentView() != null) {
            this.XZaJ2Y();
            this.dQ7Mm7mLr(framebuffer.textureWidth, framebuffer.textureHeight, module);
            this.sIGKif(framebuffer);
         }
      }
   }

   public void XodrqVQPEACL(Framebuffer framebuffer, ShaderSky module) {
      if (framebuffer.getColorAttachment() != null && framebuffer.getColorAttachmentView() != null) {
         GpuTextureView blurred = this.blurPipeline
            .blur(framebuffer.getColorAttachment(), framebuffer.getColorAttachmentView(), framebuffer.textureWidth, framebuffer.textureHeight, 3, 3.0F);
         if (blurred != null) {
            this.dQ7Mm7mLr(framebuffer.textureWidth, framebuffer.textureHeight, module);
            this.tAj5z6(framebuffer, BLUR_PIPELINE, blurred);
         }
      }
   }

   public void dQ7Mm7mLr(int width, int height, ShaderSky module) {
      float alpha = bdxVtqDC(module);
      Color color1 = new Color(ShaderSky.geteColor1(), true);
      Color color2 = new Color(ShaderSky.geteColor2(), true);
      Color accentColor = Color.WHITE;
      this.dataBuffer.clear();
      this.dataBuffer.putFloat(width);
      this.dataBuffer.putFloat(height);
      this.dataBuffer.putFloat((float)(System.currentTimeMillis() - this.startTime) / 1000.0F);
      this.dataBuffer.putFloat(alpha);
      u8IXrMo(this.dataBuffer, color1, alpha);
      u8IXrMo(this.dataBuffer, color2, alpha);
      u8IXrMo(this.dataBuffer, accentColor, alpha);
      this.dataBuffer.putFloat(kJNG1cZ(module.mode.getValue()));
      this.dataBuffer.putFloat(module.speed.getValue());
      this.dataBuffer.putFloat(module.scale.getValue());
      this.dataBuffer.putFloat(module.intensity.getValue());
      this.dataBuffer.putFloat(module.stars.getValue());
      this.dataBuffer.putFloat(module.vanillaSky.getValue() ? 1.0F : 0.0F);
      this.dataBuffer.putFloat(0.0F);
      this.dataBuffer.putFloat(0.0F);
      this.dataBuffer.flip();
      RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.uniformBuffer.slice(), this.dataBuffer);
   }

   public void sIGKif(Framebuffer framebuffer) {
      CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
      GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), COLOR_MODULATOR, MODEL_OFFSET, TEXTURE_MATRIX);
      RenderPass renderPass = encoder.createRenderPass(
         () -> "client:shader_sky_pass",
         framebuffer.getColorAttachmentView(),
         OptionalInt.empty(),
         framebuffer.getDepthAttachmentView(),
         OptionalDouble.empty()
      );

      try {
         renderPass.setPipeline(SHADER_PIPELINE);
         renderPass.setVertexBuffer(0, this.celestialVertexBuffer);
         RenderSystem.bindDefaultUniforms(renderPass);
         renderPass.setUniform("DynamicTransforms", transforms);
         renderPass.setUniform("ShaderSkyData", this.uniformBuffer);
         renderPass.draw(0, 36);
      } catch (Throwable var8) {
         if (renderPass != null) {
            try {
               renderPass.close();
            } catch (Throwable var7) {
               var8.addSuppressed(var7);
            }
         }

         throw var8;
      }

      if (renderPass != null) {
         renderPass.close();
      }
   }

   public static void u8IXrMo(ByteBuffer buffer, Color color, float opacity) {
      buffer.putFloat(color.getRed() / 255.0F);
      buffer.putFloat(color.getGreen() / 255.0F);
      buffer.putFloat(color.getBlue() / 255.0F);
      buffer.putFloat(color.getAlpha() / 255.0F * opacity);
   }

   public static int kJNG1cZ(String mode) {
      return switch (mode) {
         case "Night" -> 1;
         case "Snow" -> 2;
         case "Sky" -> 3;
         case "Star" -> 4;
         case "Glow" -> 5;
         default -> 0;
      };
   }

   public static float bdxVtqDC(ShaderSky module) {
      if (module.mode.is("Blur")) {
         return module.intensity.getValue();
      } else {
         return module.vanillaSky.getValue() ? 0.78F : 1.0F;
      }
   }

   public void tAj5z6(Framebuffer framebuffer, RenderPipeline pipeline, GpuTextureView texture) {
      CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
      GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), COLOR_MODULATOR, MODEL_OFFSET, TEXTURE_MATRIX);
      RenderPass renderPass = encoder.createRenderPass(
         () -> "client:shader_sky_pass",
         framebuffer.getColorAttachmentView(),
         OptionalInt.empty(),
         framebuffer.getDepthAttachmentView(),
         OptionalDouble.empty()
      );

      try {
         renderPass.setPipeline(pipeline);
         renderPass.setVertexBuffer(0, this.dummyVertexBuffer);
         if (texture != null) {
            GpuSampler sampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
            renderPass.bindTexture("Sampler0", texture, sampler);
         }

         RenderSystem.bindDefaultUniforms(renderPass);
         renderPass.setUniform("DynamicTransforms", transforms);
         renderPass.setUniform("ShaderSkyData", this.uniformBuffer);
         renderPass.draw(0, 6);
      } catch (Throwable var10) {
         if (renderPass != null) {
            try {
               renderPass.close();
            } catch (Throwable var9) {
               var10.addSuppressed(var9);
            }
         }

         throw var10;
      }

      if (renderPass != null) {
         renderPass.close();
      }
   }

   public static ByteBuffer jmJlimArp() {
      float s = 512.0F;
      float[] vertices = new float[]{
         -s,
         -s,
         -s,
         s,
         -s,
         -s,
         s,
         s,
         -s,
         -s,
         -s,
         -s,
         s,
         s,
         -s,
         -s,
         s,
         -s,
         s,
         -s,
         s,
         -s,
         -s,
         s,
         -s,
         s,
         s,
         s,
         -s,
         s,
         -s,
         s,
         s,
         s,
         s,
         s,
         -s,
         -s,
         s,
         -s,
         -s,
         -s,
         -s,
         s,
         -s,
         -s,
         -s,
         s,
         -s,
         s,
         -s,
         -s,
         s,
         s,
         s,
         -s,
         -s,
         s,
         -s,
         s,
         s,
         s,
         s,
         s,
         -s,
         -s,
         s,
         s,
         s,
         s,
         s,
         -s,
         -s,
         s,
         -s,
         s,
         s,
         -s,
         s,
         s,
         s,
         -s,
         s,
         -s,
         s,
         s,
         s,
         -s,
         s,
         s,
         -s,
         -s,
         s,
         s,
         -s,
         s,
         s,
         -s,
         -s,
         -s,
         -s,
         s,
         s,
         -s,
         -s,
         -s,
         -s,
         -s
      };
      ByteBuffer buffer = MemoryUtil.memAlloc(vertices.length * 4);

      for (float vertex : vertices) {
         buffer.putFloat(vertex);
      }

      buffer.flip();
      return buffer;
   }

   public void invalidate() {
      this.enabled = false;
      this.close();
   }

   public void close() {
      if (this.uniformBuffer != null) {
         this.uniformBuffer.close();
         this.uniformBuffer = null;
      }

      if (this.dummyVertexBuffer != null) {
         this.dummyVertexBuffer.close();
         this.dummyVertexBuffer = null;
      }

      if (this.celestialVertexBuffer != null) {
         this.celestialVertexBuffer.close();
         this.celestialVertexBuffer = null;
      }

      if (this.dataBuffer != null) {
         MemoryUtil.memFree(this.dataBuffer);
         this.dataBuffer = null;
      }

      this.blurPipeline.close();
      this.initialized = false;
   }
}
