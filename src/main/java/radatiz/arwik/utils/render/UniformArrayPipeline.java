package radatiz.arwik.utils.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public abstract class UniformArrayPipeline implements DrawBatcher.Batched {
   public static final float FIXED_GUI_SCALE = 2.0F;
   public static final int HEADER_SIZE = 16;
   public final String debugName;
   public final RenderPipeline renderPipeline;
   public final String uniformName;
   public final int maxItems;
   public final int bufferSize;
   public final int uniformRing;
   public GpuBuffer[] uniformBuffers;
   public int uniformRingIndex = 0;
   public GpuBuffer dummyVertexBuffer;
   public ByteBuffer dataBuffer;
   public boolean initialized = false;
   public int batchedItems = 0;
   public final ArrayList<UniformArrayPipeline.Chunk> chunks = new ArrayList<>();

   public UniformArrayPipeline(String debugName, RenderPipeline renderPipeline, String uniformName, int maxItems, int itemSize, int uniformRing) {
      this.debugName = debugName;
      this.renderPipeline = renderPipeline;
      this.uniformName = uniformName;
      this.maxItems = maxItems;
      this.bufferSize = 16 + maxItems * itemSize;
      this.uniformRing = uniformRing;
   }

   public void hHchysjdjO() {
      if (!this.initialized) {
         this.dataBuffer = MemoryUtil.memAlloc(this.bufferSize);
         ByteBuffer dummyData = MemoryUtil.memAlloc(4);
         dummyData.putInt(0);
         dummyData.flip();
         this.dummyVertexBuffer = RenderSystem.getDevice().createBuffer(() -> "client:" + this.debugName + "_dummy_vertex", 32, dummyData);
         MemoryUtil.memFree(dummyData);
         this.uniformBuffers = new GpuBuffer[this.uniformRing];
         this.initialized = true;
      }
   }

   public GpuBuffer qGbaon() {
      GpuBuffer buf = this.uniformBuffers[this.uniformRingIndex];
      if (buf == null) {
         int idx = this.uniformRingIndex;
         buf = RenderSystem.getDevice().createBuffer(() -> "client:" + this.debugName + "_uniform_" + idx, 136, this.bufferSize);
         this.uniformBuffers[this.uniformRingIndex] = buf;
      }

      this.uniformRingIndex = (this.uniformRingIndex + 1) % this.uniformRing;
      return buf;
   }

   public final ByteBuffer beginItem() {
      this.hHchysjdjO();
      if (this.batchedItems == 0) {
         this.dataBuffer.clear();
         this.dataBuffer.position(16);
      }

      return this.dataBuffer;
   }

   public final void endItem() {
      this.batchedItems++;
      if (DrawBatcher.isEnabled()) {
         DrawBatcher.register(this);
         if (this.batchedItems >= this.maxItems) {
            if (this.chunks.size() >= this.uniformRing - 1) {
               DrawBatcher.drawImmediate(this);
            } else {
               this.kpNvHa5thN();
            }
         }
      } else {
         DrawBatcher.drawImmediate(this);
      }
   }

   public void kpNvHa5thN() {
      if (this.batchedItems != 0) {
         MinecraftClient client = MinecraftClient.getInstance();
         float fixedScreenWidth = client.getWindow().getFramebufferWidth() / 2.0F;
         float fixedScreenHeight = client.getWindow().getFramebufferHeight() / 2.0F;
         int endPosition = this.dataBuffer.position();
         this.dataBuffer.position(0);
         this.dataBuffer.putFloat(fixedScreenWidth);
         this.dataBuffer.putFloat(fixedScreenHeight);
         this.dataBuffer.putFloat(2.0F);
         this.dataBuffer.putFloat(0.0F);
         this.dataBuffer.position(0);
         this.dataBuffer.limit(endPosition);
         GpuBuffer uniformBuffer = this.qGbaon();
         RenderSystem.getDevice().createCommandEncoder().writeToBuffer(uniformBuffer.slice(0L, this.dataBuffer.remaining()), this.dataBuffer);
         this.dataBuffer.limit(this.dataBuffer.capacity());
         this.chunks.add(new UniformArrayPipeline.Chunk(uniformBuffer, this.batchedItems));
         this.batchedItems = 0;
      }
   }

   @Override
   public final void uploadBatch(CommandEncoder encoder) {
      this.kpNvHa5thN();
   }

   @Override
   public final void drawBatch(RenderPass pass) {
      if (!this.chunks.isEmpty()) {
         pass.setPipeline(this.renderPipeline);
         pass.setVertexBuffer(0, this.dummyVertexBuffer);

         for (UniformArrayPipeline.Chunk chunk : this.chunks) {
            pass.setUniform(this.uniformName, chunk.buffer());
            pass.draw(0, chunk.count() * 6);
         }

         this.chunks.clear();
      }
   }

   @Override
   public final void discardBatch() {
      this.chunks.clear();
   }

   public final void flush() {
      if (this.batchedItems != 0 || !this.chunks.isEmpty()) {
         DrawBatcher.drawImmediate(this);
      }
   }

   public void close() {
      this.batchedItems = 0;
      this.discardBatch();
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

   @Environment(EnvType.CLIENT)
   public record Chunk(GpuBuffer buffer, int count) {
   }
}
