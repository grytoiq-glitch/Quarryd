package radatiz.arwik.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.resource.ResourceReload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import radatiz.arwik.lang.Lang;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.render.Render2D;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.ScreenBlur;
import radatiz.arwik.utils.render.font.Fonts;

@Environment(EnvType.CLIENT)
@Mixin({SplashOverlay.class})
public abstract class SplashOverlayMixin {
   @Shadow
   @Final
   public MinecraftClient client;
   @Shadow
   @Final
   public ResourceReload reload;
   @Shadow
   @Final
   public boolean reloading;
   @Shadow
   public float progress;
   @Shadow
   public long reloadCompleteTime;
   @Shadow
   public long reloadStartTime;
   @Unique
   public static final int NIGHTIX_BG = 658964;
   @Unique
   public static final Identifier MENU_BG = Identifier.of("client", "textures/frame/menu.png");
   @Unique
   public long nightixStart = -1L;

   @Unique
   public static int withAlpha(int rgb, int alpha) {
      return rgb & 16777215 | alpha << 24;
   }

   @Inject(
      method = {"render"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void nightixRender(DrawContext context, int mouseX, int mouseY, float deltaTicks, CallbackInfo ci) {
      int i = context.getScaledWindowWidth();
      int j = context.getScaledWindowHeight();
      long l = Util.getMeasuringTimeMs();
      if (this.nightixStart == -1L) {
         this.nightixStart = l;
      }

      if (this.reloading && this.reloadStartTime == -1L) {
         this.reloadStartTime = l;
      }

      float f = this.reloadCompleteTime > -1L ? (float)(l - this.reloadCompleteTime) / 1000.0F : -1.0F;
      float g = this.reloadStartTime > -1L ? (float)(l - this.reloadStartTime) / 500.0F : -1.0F;
      float alpha;
      if (f >= 1.0F) {
         if (this.client.currentScreen != null) {
            this.client.currentScreen.renderWithTooltip(context, 0, 0, deltaTicks);
         } else {
            this.client.inGameHud.renderDeferredSubtitles();
         }

         context.createNewRootLayer();
         alpha = 1.0F - MathHelper.clamp(f - 1.0F, 0.0F, 1.0F);
      } else if (this.reloading) {
         if (this.client.currentScreen != null && g < 1.0F) {
            this.client.currentScreen.renderWithTooltip(context, mouseX, mouseY, deltaTicks);
         } else {
            this.client.inGameHud.renderDeferredSubtitles();
         }

         context.createNewRootLayer();
         alpha = MathHelper.clamp(g, 0.0F, 1.0F);
      } else {
         RenderSystem.getDevice().createCommandEncoder().clearColorTexture(this.client.getFramebuffer().getColorAttachment(), -16118252);
         alpha = 1.0F;
      }

      float rp = this.reload.getProgress();
      this.progress = MathHelper.clamp(this.progress * 0.95F + rp * 0.050000012F, 0.0F, 1.0F);
      boolean drawn = false;

      try {
         drawn = this.drawNightix(context, alpha, l);
      } catch (Throwable var16) {
         drawn = false;
      }

      if (!drawn) {
         this.drawFallback(context, i, j, alpha);
      }

      if (f >= 2.0F) {
         this.client.setOverlay(null);
      }

      ci.cancel();
   }

   @Unique
   public boolean drawNightix(DrawContext context, float fade, long now) {
      double scaleFactor = this.client.getWindow().getScaleFactor();
      if (scaleFactor <= 0.0) {
         return false;
      } else {
         float scaleFix = 2.0F / (float)scaleFactor;
         int sw = (int)(this.client.getWindow().getScaledWidth() / scaleFix);
         int sh = (int)(this.client.getWindow().getScaledHeight() / scaleFix);
         if (sw > 0 && sh > 0) {
            float intro = MathHelper.clamp((float)(now - this.nightixStart) / 600.0F, 0.0F, 1.0F);
            float ease = 1.0F - (1.0F - intro) * (1.0F - intro) * (1.0F - intro);
            float a = MathHelper.clamp(fade * ease, 0.0F, 1.0F);
            if (a <= 0.01F) {
               return true;
            } else {
               float t = (float)now / 1000.0F;
               float breathe = 1.0F + 0.03F * (float)Math.sin(t * 2.0F);
               float floatY = 2.0F * (float)Math.sin(t * 1.3F);
               float rise = (1.0F - ease) * 14.0F;
               context.getMatrices().pushMatrix();
               Render2D.beginOverlay();
               RenderUtil.Render2D.rect(0.0F, 0.0F, sw, sh, ColorUtil.getColor(0, a));
               RenderUtil.Images.texture(MENU_BG, 0.0F, 0.0F, sw, sh, ColorUtil.getColor(255, a));
               RenderUtil.Render2D.rect(0.0F, 0.0F, sw, sh, ColorUtil.getColor(0, a * 0.2F));
               ScreenBlur.capture(2);
               float cx = sw / 2.0F;
               float cy = sh / 2.0F - 18.0F + floatY + rise;
               Fonts.sf_medium.drawCentered("a", cx + 0.25F, cy + 0.25F, 40.0F * breathe, ColorUtil.getColor(138, 161, 186, a * 0.9F));
               Fonts.sf_medium.drawCentered("a", cx, cy, 39.0F * breathe, ColorUtil.getColor(175, 199, 230, a));
               Fonts.sf_bold.drawCentered("NightShift", cx, cy + 34.0F, 24.0F, ColorUtil.getColor(255, a));
               int dots = (int)(now / 400L % 4L);
               String sub = "загрузка ресурсов" + ".".repeat(dots);
               Fonts.sf_regular.drawCentered(sub, cx, cy + 68.0F, 9.0F, ColorUtil.getColor(154, 164, 184, a * 0.85F));
               this.drawBarBranded(sw, sh, a, t);
               Fonts.sf_bold
                  .drawCentered(
                     Lang.pick("NightShift · 2026 · Все права защищены", "NightShift · 2026 · All rights reserved"),
                     cx,
                     sh - 22.0F,
                     8.0F,
                     ColorUtil.getColor(255, a * 0.12F)
                  );
               Render2D.endOverlay();
               context.getMatrices().popMatrix();
               return true;
            }
         } else {
            return false;
         }
      }
   }

   @Unique
   public void drawBarBranded(int sw, int sh, float a, float t) {
      float barW = Math.min(sw * 0.36F, 280.0F);
      float barH = 4.0F;
      float x = sw / 2.0F - barW / 2.0F;
      float y = sh * 0.74F;
      RenderUtil.Render2D.rect(x, y, barW, barH, ColorUtil.getColor(35, 42, 58, a * 0.85F), barH / 2.0F);
      float fillW = barW * this.progress;
      if (fillW > 0.5F) {
         RenderUtil.Render2D.rect(x, y, fillW, barH, ColorUtil.getColor(125, 145, 244, a), barH / 2.0F);
         float sweep = t * 0.6F % 1.0F;
         float sx = x + sweep * fillW;
         RenderUtil.Render2D.rect(sx - 6.0F, y, 12.0F, barH, ColorUtil.getColor(210, 220, 255, a * 0.35F), barH / 2.0F);
      }

      String pct = (int)(this.progress * 100.0F) + "%";
      Fonts.sf_bold.draw(pct, x + barW + 8.0F, y - 2.5F, 8.0F, ColorUtil.getColor(220, 226, 240, a));
   }

   @Unique
   public void drawFallback(DrawContext context, int width, int height, float alpha) {
      int a = MathHelper.ceil(MathHelper.clamp(alpha, 0.0F, 1.0F) * 255.0F);
      if (a > 4) {
         context.fill(0, 0, width, height, withAlpha(658964, a));
         TextRenderer tr = this.client.textRenderer;
         Matrix3x2fStack matrices = context.getMatrices();
         String title = "NIGHTSHIFT";
         float s = 4.0F;
         matrices.pushMatrix();
         matrices.scale(s, s);
         float cx = width / 2.0F / s;
         float ty = (height / 2.0F - 26.0F) / s;
         float half = tr.getWidth(title) / 2.0F;
         context.drawText(tr, title, (int)(cx - half), (int)ty, withAlpha(8229364, a), false);
         matrices.popMatrix();
         int barW = (int)Math.min(width * 0.5F, 320.0F);
         int x = width / 2 - barW / 2;
         int y = (int)(height * 0.78F);
         context.fill(x, y, x + barW, y + 4, withAlpha(2304570, (int)(a * 0.85F)));
         int fillW = MathHelper.ceil((barW - 2) * this.progress);
         context.fill(x + 1, y + 1, x + 1 + fillW, y + 3, withAlpha(8229364, a));
         String pct = (int)(this.progress * 100.0F) + "%";
         context.drawText(tr, pct, x + barW + 8, y - 2, ColorHelper.getArgb(a, 220, 226, 240), false);
      }
   }
}
