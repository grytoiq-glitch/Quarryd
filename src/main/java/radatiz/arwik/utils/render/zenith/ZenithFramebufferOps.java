package radatiz.arwik.utils.render.zenith;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.shaders.ShaderType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.GlBackend;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.texture.GlTextureView;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ColorHelper;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public final class ZenithFramebufferOps {
   public static SimpleFramebuffer II1Il11l111II11IIl(String var0, int var1, int var2, boolean var3) {
      SimpleFramebuffer var4 = new SimpleFramebuffer(var0, Math.max(1, var1), Math.max(1, var2), var3);
      l1I1IlllIlI(var4, 0);
      return var4;
   }

   public static void lIIl11l111lIIl1ll(@Nullable Framebuffer var0) {
      if (var0 != null) {
         var0.delete();
      }
   }

   @Nullable
   public static GpuTextureView l1IIl11lI(@Nullable Framebuffer var0) {
      return var0 == null ? null : var0.getColorAttachmentView();
   }

   @Nullable
   public static GpuTextureView I1lIIII1III1lIlIl1l(@Nullable Framebuffer var0) {
      return var0 != null && var0.useDepthAttachment ? var0.getDepthAttachmentView() : null;
   }

   public static Framebuffer l1ll1lI1IllI1l1III1l() {
      return MinecraftClient.getInstance().getFramebuffer();
   }

   public static void II1Il11l111II11IIl(@Nullable Framebuffer var0, @Nullable Framebuffer var1) {
      if (var0 != null && var1 != null) {
         GpuTexture var2 = var0.getColorAttachment();
         GpuTexture var3 = var1.getColorAttachment();
         if (var2 != null && var3 != null) {
            if ((var0.textureWidth != var1.textureWidth || var0.textureHeight != var1.textureHeight) && Illl1lllI1l1IllIlIIlllIllI()) {
               II1Il11l111II11IIl(var0.getColorAttachmentView(), var1);
            } else {
               RenderSystem.getDevice()
                  .createCommandEncoder()
                  .copyTextureToTexture(
                     var2, var3, 0, 0, 0, 0, 0, Math.min(var0.textureWidth, var1.textureWidth), Math.min(var0.textureHeight, var1.textureHeight)
                  );
            }
         }
      }
   }

   public static boolean Illl1lllI1l1IllIlIIlllIllI() {
      MinecraftClient var0 = MinecraftClient.getInstance();
      return var0 != null && var0.getShaderLoader() != null
         ? var0.getShaderLoader().getSource(Identifier.ofVanilla("core/screenquad"), ShaderType.VERTEX) != null
            && var0.getShaderLoader().getSource(Identifier.ofVanilla("core/blit_screen"), ShaderType.FRAGMENT) != null
         : false;
   }

   public static void II1Il11l111II11IIl(@Nullable GpuTextureView var0, @Nullable Framebuffer var1) {
      if (var0 != null && var1 != null && var1.getColorAttachmentView() != null && Illl1lllI1l1IllIlIIlllIllI()) {
         RenderPass var2 = RenderSystem.getDevice()
            .createCommandEncoder()
            .createRenderPass(() -> "Zenith blit", var1.getColorAttachmentView(), OptionalInt.empty());

         try {
            var2.setPipeline(RenderPipelines.TRACY_BLIT);
            RenderSystem.bindDefaultUniforms(var2);
            var2.bindTexture("InSampler", var0, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
            var2.draw(0, 3);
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
   }

   public static void l1I1IlllIlI(@Nullable Framebuffer var0, int var1) {
      if (var0 != null && var0.getColorAttachment() != null) {
         if (var0.useDepthAttachment && var0.getDepthAttachment() != null) {
            RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(var0.getColorAttachment(), var1, var0.getDepthAttachment(), 1.0);
         } else if (!MzanDehA2s(var0, var1)) {
            RenderSystem.getDevice().createCommandEncoder().clearColorTexture(var0.getColorAttachment(), var1);
         }
      }
   }

   public static boolean MzanDehA2s(Framebuffer var0, int var1) {
      GpuTexture var2 = var0.getColorAttachment();
      if (RenderSystem.isOnRenderThread()
         && RenderSystem.getDevice() instanceof GlBackend var3
         && var0.getColorAttachmentView() instanceof GlTextureView var4
         && !var4.isClosed()
         && var4.texture() == var2
         && !var2.isClosed()
         && var2.getFormat().hasColorAspect()
         && (var2.usage() & 8) != 0
         && var2.getDepthOrLayers() <= 1) {
         ZenithImmediateDraw.lIllI11Ill111Il111I1lll();
         GlStateManager._glBindFramebuffer(36160, var4.getOrCreateFramebuffer(var3.getBufferManager(), null));
         GL11.glClearColor(ColorHelper.getRedFloat(var1), ColorHelper.getGreenFloat(var1), ColorHelper.getBlueFloat(var1), ColorHelper.getAlphaFloat(var1));
         GlStateManager._disableScissorTest();
         GlStateManager._colorMask(true, true, true, true);
         GlStateManager._clear(16384);
         return true;
      } else {
         return false;
      }
   }

   public static void II1Il11l111II11IIl(@Nullable Framebuffer var0, int var1, int var2) {
      if (var0 != null) {
         var0.resize(Math.max(1, var1), Math.max(1, var2));
         l1I1IlllIlI(var0, 0);
      }
   }
}
