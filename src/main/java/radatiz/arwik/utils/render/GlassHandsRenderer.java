package radatiz.arwik.utils.render;

import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;

@Environment(EnvType.CLIENT)
public class GlassHandsRenderer {
   public static GlassHandsRenderer instance;
   public final MinecraftClient client;
   public KawaseBlurPipeline kawaseBlur;
   public GlassCompositePipeline glassComposite;
   public MaskDiffPipeline maskDiff;
   public GlassOutlinePipeline glassOutline;
   public BurningHandsPipeline burningHands;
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
   public GpuTexture burnGlowTexture;
   public GpuTextureView burnGlowTextureView;
   public final GpuTexture[] burnTrailTextures = new GpuTexture[2];
   public final GpuTextureView[] burnTrailTextureViews = new GpuTextureView[2];
   public int burnTrailIndex = 0;
   public int lastWidth = 0;
   public int lastHeight = 0;
   public boolean capturing = false;
   public boolean maskReady = false;
   public boolean keepHandsResult = false;
   public boolean enabled = false;
   public boolean initialized = false;
   public boolean blurEnabled = true;
   public float blurRadius = 6.0F;
   public int blurIterations = 4;
   public float saturation = 1.0F;
   public boolean reflect = true;
   public int tintColor = 0;
   public float tintIntensity = 0.1F;
   public float edgeGlowIntensity = 0.3F;
   public float edgeSoftness = 0.0F;
   public float iceIntensity = 0.0F;
   public float frostScale = 18.0F;
   public float crackIntensity = 0.5F;
   public float smokeAmount = 0.0F;
   public float smokeScale = 6.0F;
   public float smokeSpeed = 0.25F;
   public float smokeReach = 40.0F;
   public boolean fireEnabled = false;
   public float fireRadius = 15.0F;
   public float fireStrength = 1.18F;
   public float fireSpeed = 1.1F;
   public float fireHeight = 28.0F;
   public float fireDecay = 0.94F;
   public float fireTrailStrength = 1.16F;
   public int fireColor = 16744486;
   public float fireColorMix = 0.0F;
   public boolean fireFillMode = false;
   public boolean outlineEnabled = true;
   public float outlineGlowStrength = 20.0F;
   public int outlineColor = -1;
   public int outlineColorFill = -1;
   public int outlineWidth = 1;
   public int outlineGlowMode = 2;
   public boolean outlineUseItemColor = false;

   public GlassHandsRenderer() {
      this.client = MinecraftClient.getInstance();
      instance = this;
   }

   public static GlassHandsRenderer getInstance() {
      if (instance == null) {
         instance = new GlassHandsRenderer();
      }

      return instance;
   }

   public static void resetInstance() {
      if (instance != null) {
         instance.close();
         instance.initialized = false;
      }
   }

   public void QLEJtCAVj() {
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

         if (this.burningHands != null) {
            this.burningHands.close();
         }

         this.kawaseBlur = new KawaseBlurPipeline();
         this.glassComposite = new GlassCompositePipeline();
         this.maskDiff = new MaskDiffPipeline();
         this.glassOutline = new GlassOutlinePipeline();
         this.burningHands = new BurningHandsPipeline();
         this.lastWidth = 0;
         this.lastHeight = 0;
         this.initialized = true;
      }
   }

   public void setEnabled(boolean enabled) {
      this.enabled = enabled;
      if (enabled) {
         this.QLEJtCAVj();
      }
   }

   public boolean isEnabled() {
      return this.enabled;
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

   public void setEdgeGlowIntensity(float intensity) {
      this.edgeGlowIntensity = intensity;
   }

   public void setEdgeSoftness(float px) {
      this.edgeSoftness = Math.max(0.0F, px);
   }

   public void setIceIntensity(float intensity) {
      this.iceIntensity = intensity;
   }

   public void setFrostScale(float scale) {
      this.frostScale = scale;
   }

   public void setCrackIntensity(float intensity) {
      this.crackIntensity = intensity;
   }

   public void setSmokeAmount(float amount) {
      this.smokeAmount = amount;
   }

   public void setSmokeScale(float scale) {
      this.smokeScale = scale;
   }

   public void setSmokeSpeed(float speed) {
      this.smokeSpeed = speed;
   }

   public void setSmokeReach(float reach) {
      this.smokeReach = reach;
   }

   public void setFireEnabled(boolean enabled) {
      this.fireEnabled = enabled;
   }

   public void setFireRadius(float radius) {
      this.fireRadius = radius;
   }

   public void setFireStrength(float strength) {
      this.fireStrength = strength;
   }

   public void setFireSpeed(float speed) {
      this.fireSpeed = speed;
   }

   public void setFireHeight(float height) {
      this.fireHeight = height;
   }

   public void setFireTrailStrength(float strength) {
      this.fireTrailStrength = strength;
   }

   public void setFireColor(int rgb) {
      this.fireColor = rgb;
   }

   public void setFireColorMix(float mix) {
      this.fireColorMix = mix;
   }

   public void setFireFillMode(boolean fill) {
      this.fireFillMode = fill;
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

   public void setOutlineFillColor(int color) {
      this.outlineColorFill = color;
   }

   public void setKeepHandsResult(boolean keep) {
      this.keepHandsResult = keep;
   }

   public void setOutlineWidth(int width) {
      this.outlineWidth = width;
   }

   public void setOutlineGlowMode(int mode) {
      this.outlineGlowMode = mode;
   }

   public void setOutlineUseItemColor(boolean use) {
      this.outlineUseItemColor = use;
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

   public void pKnGElg(int width, int height) {
      if (width != this.lastWidth || height != this.lastHeight || this.sceneBeforeTexture == null) {
         this.nBCusPNyM0gS();
         this.sceneBeforeTexture = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_scene_before", 13, TextureFormat.RGBA8, width, height, 1, 1);
         this.sceneBeforeTextureView = RenderSystem.getDevice().createTextureView(this.sceneBeforeTexture);
         this.sceneAfterTexture = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_scene_after", 13, TextureFormat.RGBA8, width, height, 1, 1);
         this.sceneAfterTextureView = RenderSystem.getDevice().createTextureView(this.sceneAfterTexture);
         this.depthBeforeTexture = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_depth_before", 13, TextureFormat.DEPTH32, width, height, 1, 1);
         this.depthBeforeTextureView = RenderSystem.getDevice().createTextureView(this.depthBeforeTexture);
         this.depthAfterTexture = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_depth_after", 13, TextureFormat.DEPTH32, width, height, 1, 1);
         this.depthAfterTextureView = RenderSystem.getDevice().createTextureView(this.depthAfterTexture);
         this.maskTexture = RenderSystem.getDevice().createTexture(() -> "minecraft:glass_mask", 13, TextureFormat.RGBA8, width, height, 1, 1);
         this.maskTextureView = RenderSystem.getDevice().createTextureView(this.maskTexture);
         this.burnGlowTexture = RenderSystem.getDevice().createTexture(() -> "minecraft:burn_glow", 13, TextureFormat.RGBA8, width, height, 1, 1);
         this.burnGlowTextureView = RenderSystem.getDevice().createTextureView(this.burnGlowTexture);

         for (int i = 0; i < 2; i++) {
            int idx = i;
            this.burnTrailTextures[i] = RenderSystem.getDevice()
               .createTexture(() -> "minecraft:burn_trail_" + idx, 13, TextureFormat.RGBA8, width, height, 1, 1);
            this.burnTrailTextureViews[i] = RenderSystem.getDevice().createTextureView(this.burnTrailTextures[i]);
            CommandEncoder clearEncoder = RenderSystem.getDevice().createCommandEncoder();
            RenderPass clearPass = clearEncoder.createRenderPass(() -> "minecraft:burn_trail_clear", this.burnTrailTextureViews[i], OptionalInt.of(0));
            if (clearPass != null) {
               clearPass.close();
            }
         }

         this.burnTrailIndex = 0;
         this.lastWidth = width;
         this.lastHeight = height;
      }
   }

   public void nBCusPNyM0gS() {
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

      if (this.burnGlowTextureView != null) {
         this.burnGlowTextureView.close();
         this.burnGlowTextureView = null;
      }

      if (this.burnGlowTexture != null) {
         this.burnGlowTexture.close();
         this.burnGlowTexture = null;
      }

      for (int i = 0; i < 2; i++) {
         if (this.burnTrailTextureViews[i] != null) {
            this.burnTrailTextureViews[i].close();
            this.burnTrailTextureViews[i] = null;
         }

         if (this.burnTrailTextures[i] != null) {
            this.burnTrailTextures[i].close();
            this.burnTrailTextures[i] = null;
         }
      }
   }

   public void captureSceneBeforeHands() {
      if (this.enabled) {
         this.QLEJtCAVj();
         Framebuffer fb = this.client.getFramebuffer();
         if (fb != null && fb.getColorAttachment() != null) {
            int width = fb.textureWidth;
            int height = fb.textureHeight;
            this.pKnGElg(width, height);
            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            encoder.copyTextureToTexture(fb.getColorAttachment(), this.sceneBeforeTexture, 0, 0, 0, 0, 0, width, height);
            if (fb.getDepthAttachment() != null) {
               encoder.copyTextureToTexture(fb.getDepthAttachment(), this.depthBeforeTexture, 0, 0, 0, 0, 0, width, height);
            }

            this.capturing = true;
         }
      }
   }

   public void captureSceneAfterHands() {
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
            this.maskReady = true;
            boolean iceActive = this.iceIntensity > 0.001F;
            boolean smokeActive = this.smokeAmount > 0.001F;
            if (this.blurEnabled || iceActive || smokeActive) {
               GpuTextureView blurredView;
               if (this.blurEnabled) {
                  blurredView = this.kawaseBlur
                     .blur(this.sceneBeforeTexture, this.sceneBeforeTextureView, this.lastWidth, this.lastHeight, this.blurIterations, this.blurRadius);
               } else {
                  blurredView = this.sceneBeforeTextureView;
               }

               if (blurredView == null) {
                  this.capturing = false;
                  return;
               }

               float effSaturation = this.blurEnabled ? this.saturation : 1.0F;
               int effTint = this.blurEnabled ? this.tintColor : 0;
               float effTintIntensity = this.blurEnabled ? this.tintIntensity : 0.0F;
               this.glassComposite
                  .composite(
                     fb.getColorAttachmentView(),
                     this.sceneBeforeTextureView,
                     blurredView,
                     this.maskTextureView,
                     this.lastWidth,
                     this.lastHeight,
                     effSaturation,
                     this.reflect,
                     effTint,
                     effTintIntensity,
                     0.0F,
                     this.edgeSoftness,
                     this.iceIntensity,
                     this.frostScale,
                     this.crackIntensity,
                     this.smokeAmount,
                     this.smokeScale,
                     this.smokeSpeed,
                     this.smokeReach
                  );
            }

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
                     this.outlineColor,
                     this.outlineColorFill,
                     this.sceneAfterTextureView,
                     this.outlineUseItemColor
                  );
            }

            if (this.fireEnabled) {
               this.burningHands
                  .updateUniforms(
                     this.lastWidth,
                     this.lastHeight,
                     this.fireFillMode,
                     this.fireRadius,
                     this.fireStrength,
                     this.fireSpeed,
                     this.fireColorMix,
                     this.fireDecay,
                     this.fireHeight,
                     this.fireSpeed,
                     this.fireTrailStrength,
                     this.fireColor,
                     this.fireStrength
                  );
               this.burningHands.renderGlow(this.burnGlowTextureView, this.sceneAfterTextureView, this.maskTextureView);
               int prev = this.burnTrailIndex;
               int cur = 1 - this.burnTrailIndex;
               this.burningHands
                  .renderTrail(
                     this.burnTrailTextureViews[cur],
                     this.burnTrailTextureViews[prev],
                     this.burnGlowTextureView,
                     this.sceneAfterTextureView,
                     this.maskTextureView
                  );
               this.burnTrailIndex = cur;
               this.burningHands.composite(fb.getColorAttachmentView(), this.maskTextureView, this.burnGlowTextureView, this.burnTrailTextureViews[cur]);
            }

            if (this.keepHandsResult && this.sceneAfterTexture != null) {
               RenderSystem.getDevice()
                  .createCommandEncoder()
                  .copyTextureToTexture(fb.getColorAttachment(), this.sceneAfterTexture, 0, 0, 0, 0, 0, this.lastWidth, this.lastHeight);
            }

            this.capturing = false;
         } else {
            this.capturing = false;
         }
      }
   }

   public void restoreHandsAfterOverlay() {
      if (this.enabled
         && this.maskReady
         && this.sceneBeforeTexture != null
         && this.sceneAfterTextureView != null
         && this.maskTextureView != null
         && this.glassComposite != null) {
         Framebuffer fb = this.client.getFramebuffer();
         if (fb != null && fb.getColorAttachment() != null && fb.getColorAttachmentView() != null) {
            DrawBatcher.flushPending();
            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            encoder.copyTextureToTexture(fb.getColorAttachment(), this.sceneBeforeTexture, 0, 0, 0, 0, 0, this.lastWidth, this.lastHeight);
            this.glassComposite
               .composite(
                  fb.getColorAttachmentView(),
                  this.sceneBeforeTextureView,
                  this.sceneAfterTextureView,
                  this.maskTextureView,
                  this.lastWidth,
                  this.lastHeight,
                  1.0F,
                  false,
                  0,
                  0.0F,
                  0.0F,
                  this.edgeSoftness,
                  0.0F,
                  this.frostScale,
                  0.0F,
                  0.0F,
                  this.smokeScale,
                  this.smokeSpeed,
                  this.smokeReach
               );
            if (this.outlineEnabled && this.glassOutline != null) {
               this.glassOutline
                  .renderOutline(
                     this.maskTextureView,
                     fb.getColorAttachmentView(),
                     this.lastWidth,
                     this.lastHeight,
                     this.outlineGlowStrength,
                     this.outlineWidth,
                     this.outlineGlowMode,
                     this.outlineColor,
                     this.outlineColorFill,
                     this.sceneAfterTextureView,
                     this.outlineUseItemColor
                  );
            }

            this.maskReady = false;
         } else {
            this.maskReady = false;
         }
      }
   }

   public boolean isCapturing() {
      return this.capturing;
   }

   public void invalidate() {
      this.nBCusPNyM0gS();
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

      if (this.burningHands != null) {
         this.burningHands.close();
      }

      this.kawaseBlur = null;
      this.glassComposite = null;
      this.maskDiff = null;
      this.glassOutline = null;
      this.burningHands = null;
      this.lastWidth = 0;
      this.lastHeight = 0;
      this.initialized = false;
      this.capturing = false;
   }

   public void close() {
      this.nBCusPNyM0gS();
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

      if (this.burningHands != null) {
         this.burningHands.close();
         this.burningHands = null;
      }

      this.lastWidth = 0;
      this.lastHeight = 0;
      this.initialized = false;
   }
}
