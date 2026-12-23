package radatiz.arwik.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderPass;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.PostEffectPass;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import radatiz.arwik.utils.render.zenith.ZenithPostUniforms;

@Environment(EnvType.CLIENT)
@Mixin({PostEffectPass.class})
public abstract class PostEffectPassBlockMixin {
   @WrapOperation(
      method = {"method_67884"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/systems/RenderPass;setUniform(Ljava/lang/String;Lcom/mojang/blaze3d/buffers/GpuBuffer;)V"
      )}
   )
   private void nightshift$postBlockSlice(RenderPass pass, String name, GpuBuffer buffer, Operation<Void> original) {
      if ("ZenithPost".equals(name)) {
         GpuBufferSlice slice = ZenithPostUniforms.II1Il11l111II11IIl((PostEffectPass)(Object)this);
         if (slice != null) {
            pass.setUniform(name, slice);
            return;
         }
      }

      original.call(new Object[]{pass, name, buffer});
   }
}
