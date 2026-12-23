package radatiz.arwik.mixin;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.Window;
import net.minecraft.client.util.tracy.TracyFrameCapturer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import radatiz.arwik.utils.render.zenith.ZenithDynamicUniforms;
import radatiz.arwik.utils.render.zenith.ZenithImmediateDraw;

@Environment(EnvType.CLIENT)
@Mixin({RenderSystem.class})
public class FrameEndSwapMixin {
   @Inject(
      method = {"flipFrame"},
      at = {@At("HEAD")}
   )
   private static void nightshift$frameEnd(Window window, TracyFrameCapturer tracy, CallbackInfo ci) {
      ZenithImmediateDraw.III1IIl1ll1II1IIllllI11IIll11l();
      ZenithDynamicUniforms.endFrame();
      GlStateManager._glBindFramebuffer(36160, 0);
   }
}
