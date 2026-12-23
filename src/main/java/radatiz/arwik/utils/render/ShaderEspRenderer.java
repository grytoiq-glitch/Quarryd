package radatiz.arwik.utils.render;

import com.mojang.blaze3d.textures.GpuTextureView;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;

@Environment(EnvType.CLIENT)
public class ShaderEspRenderer {
   public ShaderEspOutlinePipeline outlinePipeline;
   public final ShaderEspOutlinePipeline.Params params = new ShaderEspOutlinePipeline.Params();
   public static ShaderEspRenderer instance;

   public ShaderEspRenderer() {
      instance = this;
   }

   public static ShaderEspRenderer getInstance() {
      if (instance == null) {
         instance = new ShaderEspRenderer();
      }

      return instance;
   }

   public void NfOwV8XLP() {
      if (this.outlinePipeline == null) {
         this.outlinePipeline = new ShaderEspOutlinePipeline();
      }
   }

   public void renderFromFbo(Framebuffer maskFbo, int width, int height) {
      if (maskFbo != null) {
         this.NfOwV8XLP();
         GpuTextureView maskView = maskFbo.getColorAttachmentView();
         if (maskView != null) {
            Framebuffer fb = MinecraftClient.getInstance().getFramebuffer();
            if (fb != null && fb.getColorAttachmentView() != null) {
               this.outlinePipeline.render(maskView, fb.getColorAttachmentView(), width, height, this.params);
            }
         }
      }
   }

   public void invalidate() {
      if (this.outlinePipeline != null) {
         this.outlinePipeline.close();
         this.outlinePipeline = null;
      }
   }

   public void close() {
      this.invalidate();
   }
}
