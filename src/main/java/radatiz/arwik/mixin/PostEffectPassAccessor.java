package radatiz.arwik.mixin;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.PostEffectPass;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(EnvType.CLIENT)
@Mixin({PostEffectPass.class})
public interface PostEffectPassAccessor {
   @Accessor("uniformBuffers")
   Map<String, GpuBuffer> nightshift$uniformBuffers();

   @Accessor("pipeline")
   RenderPipeline nightshift$pipeline();
}
