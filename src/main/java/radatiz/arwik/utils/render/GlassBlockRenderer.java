package radatiz.arwik.utils.render;

import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;

@Environment(EnvType.CLIENT)
public class GlassBlockRenderer {
   public static GlassBlockRenderer instance;
   public final MinecraftClient client;
   public KawaseBlurPipeline kawaseBlur;
   public GlassCompositePipeline glassComposite;
   public MaskDiffPipeline maskDiff;
   public GlassOutlinePipeline glassOutline;
   public GpuTexture sceneBeforeTexture;
   public GpuTextureView sceneBeforeTextureView;
   public GpuTexture sceneAfterTexture;
   public GpuTextureView sceneAfterTextureView;
   public GpuTexture depthBeforeTexture;
   public GpuTextureView depthBeforeTextureView;
   public GpuTexture depthAfterTexture;
   public GpuTextureView depthAfterTextureView;
   public GpuTexture maskTexture;
   public GpuTextureView maskTextureView;
   public int lastWidth = 0;
   public int lastHeight = 0;
   public boolean capturing = false;
   public boolean enabled = false;
   public boolean initialized = false;
   public boolean blurEnabled = true;
   public float blurRadius = 2.5F;
   public int blurIterations = 3;
   public float saturation = 0.0F;
   public boolean reflect = true;
   public int tintColor = 0;
   public float tintIntensity = 0.0F;
   public boolean outlineEnabled = true;
   public float outlineGlowStrength = 4.0F;
   public int outlineColor = -1;
   public int outlineColorFill = -1;
   public int outlineWidth = 1;
   public int outlineGlowMode = 2;

   public GlassBlockRenderer() {
      this.client = MinecraftClient.getInstance();
      instance = this;
   }

   public static GlassBlockRenderer getInstance() {
      if (instance == null) {
         instance = new GlassBlockRenderer();
      }

      return instance;
   }

   public void garzhF2HGhP() {
      if (!this.initialized) {
         if (this.kawaseBlur != null) {
            this.kawaseBlur.close();
         }

         if (this.glassComposite != null) {
            this.glassComposite.close();
         }

         if (this.maskDiff != null) {
            this.maskDiff.close();
         }

         if (this.glassOutline != null) {
            this.glassOutline.close();
         }

         this.kawaseBlur = new KawaseBlurPipeline();
         this.glassComposite = new GlassCompositePipeline();
         this.maskDiff = new MaskDiffPipeline();
         this.glassOutline = new GlassOutlinePipeline();
         this.lastWidth = 0;
         this.lastHeight = 0;
         this.initialized = true;
      }
   }

   public void setEnabled(boolean enabled) {
      this.enabled = enabled;
      if (enabled) {
         this.garzhF2HGhP();
      }
   }

   public void setBlurEnabled(boolean enabled) {
      this.blurEnabled = enabled;
   }

   public void setBlurRadius(float radius) {
      this.blurRadius = radius;
   }

   public void setBlurIterations(int iterations) {
      this.blurIterations = Math.max(1, Math.min(8, iterations));
   }

   public void setSaturation(float saturation) {
      this.saturation = saturation;
   }

   public void setReflect(boolean reflect) {
      this.reflect = reflect;
   }

   public void setTintColor(int color) {
      this.tintColor = color;
   }

   public void setTintIntensity(float intensity) {
      this.tintIntensity = intensity;
   }

   public void setOutlineEnabled(boolean enabled) {
      this.outlineEnabled = enabled;
   }

   public void setOutlineGlowStrength(float strength) {
      this.outlineGlowStrength = strength;
   }

   public void setOutlineColor(int color) {
      this.outlineColor = color;
      this.outlineColorFill = color;
   }

   public void setOutlineWidth(int width) {
      this.outlineWidth = width;
   }

   public void setOutlineGlowMode(int mode) {
      this.outlineGlowMode = mode;
   }

   public void setShimmerEnabled(boolean enabled) {
      if (this.glassOutline != null) {
         this.glassOutline.setShimmerEnabled(enabled);
      }
   }

   public void setShimmerWidth(float width) {
      if (this.glassOutline != null) {
         this.glassOutline.setShimmerWidth(width);
      }
   }

   public void setShimmerPeriodSec(float sec) {
      if (this.glassOutline != null) {
         this.glassOutline.setShimmerPeriodSec(sec);
      }
   }

   public void BVNFCpY(int width, int height) {
      if (width != this.lastWidth || height != this.lastHeight || this.sceneBeforeTexture == null) {
         this.HlbUxGOXRXf();
         this.sceneBeforeTexture = RenderSystem.getDevice()
            .createTexture(() -> "minecraft:glass_block_scene_before", 13, TextureFormat.RGBA8, width, height, 1, 1);
         this.sceneBeforeTextureView = RenderSystem.getDevice().createTextureView(this.sceneBeforeTexture);
         this.sceneAfterTexture = RenderSystem.getDevice()
            .createTexture(() -> "minecraft:glass_block_scene_after", 13, TextureFormat.RGBA8, width, height, 1, 1);
         this.sceneAfterTextureView = RenderSystem.getDevice().createTextureView(this.sceneAfterTexture);
         this.depthBeforeTexture = RenderSystem.getDevice()
            .createTexture(() -> "minecraft:glass_block_depth_before", 13, TextureFormat.DEPTH32, width, height, 1, 1);
         this.depthBeforeTextureView = RenderSystem.getDevice().createTextureView(this.depthBeforeTexture);
         this.depthAfterTexture = RenderSystem.getDevice()
            .createTexture(() -> "minecraft:glass_block_depth_after", 13, TextureFormat.DEPTH32, width, height, 1, 1);
         this.depthAfterTextureView = RenderSystem.getDevice().createTextureView(this.depthAfterTexture);
         this.maskTexture = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_block_mask", 13, TextureFormat.RGBA8, width, height, 1, 1);
         this.maskTextureView = RenderSystem.getDevice().createTextureView(this.maskTexture);
         this.lastWidth = width;
         this.lastHeight = height;
      }
   }

   public void HlbUxGOXRXf() {
      if (this.sceneBeforeTextureView != null) {
         this.sceneBeforeTextureView.close();
         this.sceneBeforeTextureView = null;
      }

      if (this.sceneBeforeTexture != null) {
         this.sceneBeforeTexture.close();
         this.sceneBeforeTexture = null;
      }

      if (this.sceneAfterTextureView != null) {
         this.sceneAfterTextureView.close();
         this.sceneAfterTextureView = null;
      }

      if (this.sceneAfterTexture != null) {
         this.sceneAfterTexture.close();
         this.sceneAfterTexture = null;
      }

      if (this.depthBeforeTextureView != null) {
         this.depthBeforeTextureView.close();
         this.depthBeforeTextureView = null;
      }

      if (this.depthBeforeTexture != null) {
         this.depthBeforeTexture.close();
         this.depthBeforeTexture = null;
      }

      if (this.depthAfterTextureView != null) {
         this.depthAfterTextureView.close();
         this.depthAfterTextureView = null;
      }

      if (this.depthAfterTexture != null) {
         this.depthAfterTexture.close();
         this.depthAfterTexture = null;
      }

      if (this.maskTextureView != null) {
         this.maskTextureView.close();
         this.maskTextureView = null;
      }

      if (this.maskTexture != null) {
         this.maskTexture.close();
         this.maskTexture = null;
      }
   }

   public boolean captureSceneBeforeBlock() {
      if (!this.enabled) {
         return false;
      } else {
         this.garzhF2HGhP();
         Framebuffer fb = this.client.getFramebuffer();
         if (fb != null && fb.getColorAttachment() != null) {
            int width = fb.textureWidth;
            int height = fb.textureHeight;
            this.BVNFCpY(width, height);
            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            encoder.copyTextureToTexture(fb.getColorAttachment(), this.sceneBeforeTexture, 0, 0, 0, 0, 0, width, height);
            if (fb.getDepthAttachment() != null) {
               encoder.copyTextureToTexture(fb.getDepthAttachment(), this.depthBeforeTexture, 0, 0, 0, 0, 0, width, height);
            }

            this.capturing = true;
            return true;
         } else {
            return false;
         }
      }
   }

   public void captureSceneAfterBlock() {
      if (this.enabled && this.capturing) {
         Framebuffer fb = this.client.getFramebuffer();
         if (fb != null && fb.getColorAttachment() != null) {
            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            encoder.copyTextureToTexture(fb.getColorAttachment(), this.sceneAfterTexture, 0, 0, 0, 0, 0, this.lastWidth, this.lastHeight);
            if (fb.getDepthAttachment() != null) {
               encoder.copyTextureToTexture(fb.getDepthAttachment(), this.depthAfterTexture, 0, 0, 0, 0, 0, this.lastWidth, this.lastHeight);
            }
         }
      }
   }

   public void renderGlassEffect() {
      if (this.enabled && this.capturing) {
         Framebuffer fb = this.client.getFramebuffer();
         if (fb != null && fb.getColorAttachment() != null) {
            this.maskDiff
               .createMask(
                  this.maskTextureView,
                  this.sceneBeforeTextureView,
                  this.sceneAfterTextureView,
                  this.depthBeforeTextureView,
                  this.depthAfterTextureView,
                  this.lastWidth,
                  this.lastHeight
               );
            GpuTextureView glassView = this.sceneBeforeTextureView;
            if (this.blurEnabled) {
               glassView = this.kawaseBlur
                  .blur(this.sceneBeforeTexture, this.sceneBeforeTextureView, this.lastWidth, this.lastHeight, this.blurIterations, this.blurRadius);
               if (glassView == null) {
                  this.capturing = false;
                  return;
               }
            }

            this.glassComposite
               .composite(
                  fb.getColorAttachmentView(),
                  this.sceneBeforeTextureView,
                  glassView,
                  this.maskTextureView,
                  this.lastWidth,
                  this.lastHeight,
                  this.saturation,
                  this.reflect,
                  this.tintColor,
                  this.tintIntensity,
                  0.0F,
                  12.0F,
                  0.0F,
                  18.0F,
                  0.0F,
                  0.0F,
                  6.0F,
                  0.25F,
                  40.0F
               );
            if (this.outlineEnabled) {
               this.glassOutline
                  .renderOutline(
                     this.maskTextureView,
                     fb.getColorAttachmentView(),
                     this.lastWidth,
                     this.lastHeight,
                     this.outlineGlowStrength,
                     this.outlineWidth,
                     this.outlineGlowMode,
                     this.outlineColorFill,
                     this.outlineColor
                  );
            }

            this.capturing = false;
         } else {
            this.capturing = false;
         }
      }
   }

   public void invalidate() {
      this.HlbUxGOXRXf();
      if (this.kawaseBlur != null) {
         this.kawaseBlur.close();
      }

      if (this.glassComposite != null) {
         this.glassComposite.close();
      }

      if (this.maskDiff != null) {
         this.maskDiff.close();
      }

      if (this.glassOutline != null) {
         this.glassOutline.close();
      }

      this.kawaseBlur = null;
      this.glassComposite = null;
      this.maskDiff = null;
      this.glassOutline = null;
      this.lastWidth = 0;
      this.lastHeight = 0;
      this.initialized = false;
      this.capturing = false;
   }

   public void close() {
      this.HlbUxGOXRXf();
      if (this.kawaseBlur != null) {
         this.kawaseBlur.close();
         this.kawaseBlur = null;
      }

      if (this.glassComposite != null) {
         this.glassComposite.close();
         this.glassComposite = null;
      }

      if (this.maskDiff != null) {
         this.maskDiff.close();
         this.maskDiff = null;
      }

      if (this.glassOutline != null) {
         this.glassOutline.close();
         this.glassOutline = null;
      }

      this.lastWidth = 0;
      this.lastHeight = 0;
      this.initialized = false;
      this.capturing = false;
   }
}
