package radatiz.arwik.utils.render.zenith;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.RenderSystem.ShapeIndexBuffer;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.BuiltBuffer.DrawParameters;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

@Environment(EnvType.CLIENT)
public final class ZenithGpuMesh implements AutoCloseable {
   public static final Vector3f aXK = new Vector3f();
   public static final Matrix4f aXL = new Matrix4f();
   public static final Vector4f aXM = new Vector4f();
   public final String aXN;
   @Nullable
   public GpuBuffer aXO;
   public int aWH;
   public DrawMode aWE = DrawMode.QUADS;

   public ZenithGpuMesh(String var1) {
      this.aXN = var1;
   }

   public boolean isEmpty() {
      return this.aXO == null || this.aWH == 0;
   }

   public void l1I1IlllIlI(@Nullable BuiltBuffer var1) {
      if (var1 != null) {
         BuiltBuffer var2 = var1;

         try {
            DrawParameters var3 = var1.getDrawParameters();
            ByteBuffer var4 = var1.getBuffer();
            if (this.aXO != null && !this.aXO.isClosed() && this.aXO.size() >= var4.remaining()) {
               RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.aXO.slice(0L, var4.remaining()), var4);
            } else {
               this.close();
               this.aXO = RenderSystem.getDevice().createBuffer(() -> this.aXN, 40, var4);
            }

            this.aWH = var3.indexCount();
            this.aWE = var3.mode();
         } catch (Throwable var61) {
            if (var1 != null) {
               try {
                  var2.close();
               } catch (Throwable var51) {
                  var61.addSuppressed(var51);
               }
            }

            throw var61;
         }

         if (var1 != null) {
            var1.close();
         }
      }
   }

   public void II1Il11l111II11IIl(RenderPipeline var1, Matrix4f var2) {
      this.II1Il11l111II11IIl(var1, var2, null, null);
   }

   public void II1Il11l111II11IIl(ZenithCustomShader var1, VertexFormat var2, Matrix4f var3, @Nullable Framebuffer var4) {
      this.II1Il11l111II11IIl(var1.II1Il11l111II11IIl(var2, this.aWE, ZenithRenderState.l1I1IIIllII1IlII1lII()), var3, var4, var1.IlIlII1ll1lII1I());
   }

   public void II1Il11l111II11IIl(RenderPipeline var1, Matrix4f var2, @Nullable Framebuffer var3) {
      this.II1Il11l111II11IIl(var1, var2, var3, null);
   }

   public void II1Il11l111II11IIl(RenderPipeline var1, Matrix4f var2, @Nullable Framebuffer var3, @Nullable GpuBufferSlice var4) {
      II1Il11l111II11IIl(List.of(this), var1, var2, var3, var4);
   }

   public static void II1Il11l111II11IIl(
      List<ZenithGpuMesh> var0, GpuBufferSlice[] var1, RenderPipeline var2, Framebuffer var3, GpuTextureView var4, GpuSampler var5, GpuTextureView var6
   ) {
      int var7 = 0;

      for (ZenithGpuMesh var9 : var0) {
         if (!var9.isEmpty()) {
            var7 = Math.max(var7, var9.aWH);
         }
      }

      if (var7 != 0) {
         ShapeIndexBuffer var17 = RenderSystem.getSequentialBuffer(DrawMode.QUADS);
         GpuBuffer var18 = var17.getIndexBuffer(var7);
         GpuTextureView var10 = var3.getColorAttachmentView();
         GpuTextureView var11 = var3.useDepthAttachment ? var3.getDepthAttachmentView() : null;
         RenderPass var12 = RenderSystem.getDevice()
            .createCommandEncoder()
            .createRenderPass(() -> "Zenith sections", var10, OptionalInt.empty(), var11, OptionalDouble.empty());

         try {
            var12.setPipeline(var2);
            RenderSystem.bindDefaultUniforms(var12);
            var12.bindTexture("Sampler0", var4, var5);
            var12.bindTexture("Sampler2", var6, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
            var12.setIndexBuffer(var18, var17.getIndexType());

            for (int var13 = 0; var13 < var0.size(); var13++) {
               ZenithGpuMesh var14 = var0.get(var13);
               if (!var14.isEmpty() && var14.aWE == DrawMode.QUADS) {
                  var12.setUniform("ChunkSection", var1[var13]);
                  var12.setVertexBuffer(0, var14.aXO);
                  var12.drawIndexed(0, 0, var14.aWH, 1);
               }
            }
         } catch (Throwable var16) {
            if (var12 != null) {
               try {
                  var12.close();
               } catch (Throwable var15) {
                  var16.addSuppressed(var15);
               }
            }

            throw var16;
         }

         if (var12 != null) {
            var12.close();
         }
      }
   }

   public static void II1Il11l111II11IIl(
      List<ZenithGpuMesh> var0, RenderPipeline var1, Matrix4f var2, @Nullable Framebuffer var3, @Nullable GpuBufferSlice var4
   ) {
      int var5 = 0;
      DrawMode var6 = null;

      for (ZenithGpuMesh var8 : var0) {
         if (!var8.isEmpty()) {
            var5 = Math.max(var5, var8.aWH);
            var6 = var8.aWE;
         }
      }

      if (var6 != null) {
         ShapeIndexBuffer var19 = RenderSystem.getSequentialBuffer(var6);
         GpuBuffer var20 = var19.getIndexBuffer(var5);
         GpuBufferSlice var9 = RenderSystem.getDynamicUniforms()
            .write(
               var2,
               aXM.set(
                  ZenithRenderState.lI11ll1l1111l1II(),
                  ZenithRenderState.Illl1l1IlIlIIlI1I1I1lllI1ll111(),
                  ZenithRenderState.Ill1lI11l1l1IIlIII1ll1II1I(),
                  ZenithRenderState.l11lI1IIIII11l1II1I1l1l1I1()
               ),
               aXK,
               aXL
            );
         Framebuffer var10 = var3 != null ? var3 : ZenithFramebufferOps.l1ll1lI1IllI1l1III1l();
         GpuTextureView var11 = var10.getColorAttachmentView();
         GpuTextureView var12 = var10.useDepthAttachment ? var10.getDepthAttachmentView() : null;
         RenderPass var13 = RenderSystem.getDevice()
            .createCommandEncoder()
            .createRenderPass(() -> "Zenith mesh", var11, OptionalInt.empty(), var12, OptionalDouble.empty());

         try {
            var13.setPipeline(var1);
            RenderSystem.bindDefaultUniforms(var13);
            var13.setUniform("DynamicTransforms", var9);
            if (var4 != null) {
               var13.setUniform("ZenithData", var4);
            }

            for (int var14 = 0; var14 < 8; var14++) {
               GpuTextureView var15 = ZenithRenderState.Ill11lI1lIlllIl(var14);
               if (var15 != null) {
                  String var16 = ZenithPipelineCache.aXY[var14];
                  if (var1.getSamplers().contains(var16)) {
                     var13.bindTexture(var16, var15, ZenithRenderState.II1lIIlIII1(var14));
                  }
               }
            }

            var13.setIndexBuffer(var20, var19.getIndexType());

            for (ZenithGpuMesh var22 : var0) {
               if (!var22.isEmpty() && var22.aWE == var6) {
                  var13.setVertexBuffer(0, var22.aXO);
                  var13.drawIndexed(0, 0, var22.aWH, 1);
               }
            }
         } catch (Throwable var18) {
            if (var13 != null) {
               try {
                  var13.close();
               } catch (Throwable var17) {
                  var18.addSuppressed(var17);
               }
            }

            throw var18;
         }

         if (var13 != null) {
            var13.close();
         }
      }
   }

   @Override
   public void close() {
      if (this.aXO != null) {
         this.aXO.close();
         this.aXO = null;
      }

      this.aWH = 0;
   }
}
