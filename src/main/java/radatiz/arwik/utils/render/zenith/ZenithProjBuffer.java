package radatiz.arwik.utils.render.zenith;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryStack;

@Environment(EnvType.CLIENT)
public final class ZenithProjBuffer {
   public final GpuBuffer aZi;
   public final GpuBufferSlice aZj;
   public final Matrix4f aZk = new Matrix4f().scale(0.0F);

   public ZenithProjBuffer(String var1) {
      this.aZi = RenderSystem.getDevice().createBuffer(() -> "Projection matrix UBO " + var1, 136, RenderSystem.PROJECTION_MATRIX_UBO_SIZE);
      this.aZj = this.aZi.slice(0L, RenderSystem.PROJECTION_MATRIX_UBO_SIZE);
   }

   public GpuBufferSlice I1lIIII1III1lIlIl1l(Matrix4f var1) {
      if (!this.aZk.equals(var1)) {
         this.aZk.set(var1);
         MemoryStack var2 = MemoryStack.stackPush();

         try {
            ByteBuffer var3 = Std140Builder.onStack(var2, RenderSystem.PROJECTION_MATRIX_UBO_SIZE).putMat4f(var1).get();
            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.aZi.slice(), var3);
         } catch (Throwable var6) {
            if (var2 != null) {
               try {
                  var2.close();
               } catch (Throwable var5) {
                  var6.addSuppressed(var5);
               }
            }

            throw var6;
         }

         if (var2 != null) {
            var2.close();
         }
      }

      return this.aZj;
   }
}
