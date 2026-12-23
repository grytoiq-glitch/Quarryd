package radatiz.arwik.utils.render.shader;

import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import java.awt.Color;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public final class ScanWorldRenderer {
   public static ScanWorldRenderer instance;
   public final MinecraftClient mc = MinecraftClient.getInstance();
   public final ScanWorldCompositePipeline pipeline = new ScanWorldCompositePipeline();
   public GpuTexture depthTexture;
   public GpuTextureView depthTextureView;
   public int lastWidth;
   public int lastHeight;
   public static final int MAX_SCANS = 12;
   public final List<ScanWorldRenderer.Scan> scans = new CopyOnWriteArrayList<>();
   public float duration = 2.5F;
   public float width = 10.0F;
   public float maxRadius = 80.0F;
   public float fadeOutPortion = 0.25F;
   public Color outerColor = new Color(0, 0, 0, 255);
   public Color midColor = new Color(0, 0, 0, 255);
   public Color innerColor = new Color(80, 220, 255, 180);
   public Color scanlineColor = new Color(120, 255, 255, 120);

   public static ScanWorldRenderer getInstance() {
      if (instance == null) {
         instance = new ScanWorldRenderer();
      }

      return instance;
   }

   public void startScan(Vec3d center) {
      if (this.scans.size() >= 12) {
         this.scans.remove(0);
      }

      this.scans.add(new ScanWorldRenderer.Scan(center, System.currentTimeMillis()));
   }

   public void stopScan() {
      this.scans.clear();
   }

   public void setDuration(float duration) {
      this.duration = duration;
   }

   public void setFadeOutPortion(float fadeOutPortion) {
      this.fadeOutPortion = fadeOutPortion;
   }

   public void setWidth(float width) {
      this.width = width;
   }

   public void setMaxRadius(float maxRadius) {
      this.maxRadius = maxRadius;
   }

   public void setOuterColor(Color color) {
      this.outerColor = color;
   }

   public void setMidColor(Color color) {
      this.midColor = color;
   }

   public void setInnerColor(Color color) {
      this.innerColor = color;
   }

   public void setScanlineColor(Color color) {
      this.scanlineColor = color;
   }

   public void render(Matrix4f viewMatrix, Matrix4f projectionMatrix) {
      if (!this.scans.isEmpty()) {
         long now = System.currentTimeMillis();
         float safeDuration = Math.max(this.duration, 0.001F);
         this.scans.removeIf(s -> (float)(now - s.startTime()) / 1000.0F > safeDuration);
         if (!this.scans.isEmpty()) {
            Framebuffer fb = this.mc.getFramebuffer();
            if (fb != null && fb.getDepthAttachment() != null && fb.getColorAttachmentView() != null) {
               int widthPx = fb.textureWidth;
               int heightPx = fb.textureHeight;
               this.i7ABxdDTX(widthPx, heightPx);
               CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
               encoder.copyTextureToTexture(fb.getDepthAttachment(), this.depthTexture, 0, 0, 0, 0, 0, widthPx, heightPx);
               Matrix4f invView = new Matrix4f(viewMatrix).invert();
               Matrix4f invProj = new Matrix4f(projectionMatrix).invert();
               Vec3d cameraPos = this.mc.gameRenderer.getCamera().getCameraPos();
               float fadeStart = 1.0F - Math.max(0.01F, Math.min(this.fadeOutPortion, 0.95F));

               for (ScanWorldRenderer.Scan scan : this.scans) {
                  float elapsed = (float)(now - scan.startTime()) / 1000.0F;
                  float progress = elapsed / safeDuration;
                  float radius = progress * this.maxRadius;
                  float fade = 1.0F;
                  if (progress >= fadeStart) {
                     float t = (progress - fadeStart) / (1.0F - fadeStart);
                     t = Math.max(0.0F, Math.min(t, 1.0F));
                     fade = 1.0F - t;
                     fade *= fade;
                  }

                  this.pipeline
                     .render(
                        fb.getColorAttachmentView(),
                        this.depthTextureView,
                        widthPx,
                        heightPx,
                        cameraPos,
                        scan.center(),
                        invView,
                        invProj,
                        radius,
                        this.width,
                        fade,
                        this.outerColor,
                        this.midColor,
                        this.innerColor,
                        this.scanlineColor
                     );
               }
            }
         }
      }
   }

   public void i7ABxdDTX(int width, int height) {
      if (this.depthTexture == null || width != this.lastWidth || height != this.lastHeight) {
         this.Ikklqt59Nv1();
         this.depthTexture = RenderSystem.getDevice().createTexture(() -> "client:scanworld_depth_copy", 5, TextureFormat.DEPTH32, width, height, 1, 1);
         this.depthTextureView = RenderSystem.getDevice().createTextureView(this.depthTexture);
         this.lastWidth = width;
         this.lastHeight = height;
      }
   }

   public void Ikklqt59Nv1() {
      if (this.depthTextureView != null) {
         this.depthTextureView.close();
         this.depthTextureView = null;
      }

      if (this.depthTexture != null) {
         this.depthTexture.close();
         this.depthTexture = null;
      }
   }

   public void close() {
      this.Ikklqt59Nv1();
      this.pipeline.close();
      this.scans.clear();
   }

   @Environment(EnvType.CLIENT)
   public record Scan(Vec3d center, long startTime) {
   }
}
