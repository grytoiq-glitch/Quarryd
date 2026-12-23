package radatiz.arwik.module.impl.display.interfaceimpl;

import dev.redstones.mediaplayerinfo.IMediaSession;
import dev.redstones.mediaplayerinfo.MediaInfo;
import dev.redstones.mediaplayerinfo.MediaPlayerInfo;
import java.awt.Color;
import java.util.Comparator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.util.math.MathHelper;
import radatiz.arwik.manager.event_impl.MousePressEvent;
import radatiz.arwik.module.api.settings.impl.DragSetting;
import radatiz.arwik.module.impl.display.InterFace;
import radatiz.arwik.theme.ThemeColor;
import radatiz.arwik.utils.animation.Animation;
import radatiz.arwik.utils.animation.Easings;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.render.MediaTextureUtil;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.Scissor;
import radatiz.arwik.utils.render.font.Font;
import radatiz.arwik.utils.render.font.Fonts;
import radatiz.arwik.utils.taskript.StopWatch;

@Environment(EnvType.CLIENT)
public class MusicHud implements element {
   public static final MediaInfo EMPTY = new MediaInfo("Нет трека", "—", new byte[0], 0L, 0L, false);
   public static float S = 1.0F;
   public ExecutorService executor;
   public final StopWatch lastMedia = new StopWatch();
   public final Animation openAnimation = new Animation();
   public volatile MediaInfo mediaInfo = EMPTY;
   public volatile IMediaSession session;
   public float progressWidth;
   public float playX;
   public float playY;
   public float playW;
   public float playH;
   public float prevX;
   public float prevY;
   public float prevW;
   public float prevH;
   public float nextX;
   public float nextY;
   public float nextW;
   public float nextH;

   public synchronized ExecutorService VmBkOQ9K() {
      if (this.executor == null || this.executor.isShutdown()) {
         this.executor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "white-media-hud");
            t.setDaemon(true);
            return t;
         });
      }

      return this.executor;
   }

   public void onTick() {
      if (mc.player != null && mc.world != null) {
         if (mc.player.age % 5 == 0) {
            this.VmBkOQ9K()
               .submit(
                  () -> {
                     try {
                        IMediaSession current = MediaPlayerInfo.Instance
                           .getMediaSessions()
                           .stream()
                           .max(Comparator.comparingInt(s -> s.getMedia().getPlaying() ? 1 : 0))
                           .orElse(null);
                        this.session = current;
                        if (current == null) {
                           return;
                        }

                        MediaInfo info = current.getMedia();
                        if (info.getTitle().isEmpty() && info.getArtist().isEmpty()) {
                           return;
                        }

                        this.mediaInfo = info;
                        this.lastMedia.reset();
                        MediaTextureUtil.updateArtwork(info.getArtworkPng());
                     } catch (Throwable var3) {
                     }
                  }
               );
         }
      }
   }

   public boolean onMouseClick(MousePressEvent event) {
      if (event.getAction() == 1 && event.getButton() == 0) {
         if (this.openAnimation.get() <= 0.01F) {
            return false;
         } else {
            double mx = event.getMouseX();
            double my = event.getMouseY();
            IMediaSession active = this.session;
            if (active == null) {
               return false;
            } else if (ISleJgRew(mx, my, this.prevX, this.prevY, this.prevW, this.prevH)) {
               active.previous();
               return true;
            } else if (ISleJgRew(mx, my, this.playX, this.playY, this.playW, this.playH)) {
               active.playPause();
               return true;
            } else if (ISleJgRew(mx, my, this.nextX, this.nextY, this.nextW, this.nextH)) {
               active.next();
               return true;
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   @Override
   public void onRender(DragSetting dragSetting, InterFace interFace) {
      boolean hasMedia = !this.lastMedia.finished(2000.0);
      boolean chatOpen = mc.currentScreen instanceof ChatScreen;
      boolean visible = hasMedia || chatOpen;
      this.openAnimation.update();
      this.openAnimation.run(visible ? 1.0 : 0.0, 0.12F, Easings.SINE_OUT, true);
      float alpha = this.openAnimation.get();
      if (!visible && alpha <= 0.01F) {
         dragSetting.active = false;
      } else {
         dragSetting.active = true;
         S = InterFace.getInstance().sizeHud.getValue();
         float WIDTH = 79.0F * S;
         float HEIGHT = 41.0F * S;
         float PAD = 4.0F * S;
         float RADIUS = 5.0F * S;
         float ART_SIZE = 19.0F * S;
         float ART_RADIUS = 4.0F * S;
         MediaInfo info = this.mediaInfo;
         float x = dragSetting.position.x;
         float y = dragSetting.position.y;
         RenderUtil.Render2D.glow(x, y, WIDTH, HEIGHT, ColorUtil.replAlpha(ColorUtil.getColor(0), 0.1F * alpha), RADIUS, 12.0F, 1.0F);
         RenderUtil.Blur.blur(x, y, WIDTH, HEIGHT, alpha, RADIUS, ColorUtil.replAlpha(-16777216, InterFace.getInstance().alphaHUD.getValue() * alpha));
         float artX = x + PAD;
         float artY = y + PAD;
         if (MediaTextureUtil.hasArtwork()) {
            RenderUtil.Images.texture(MediaTextureUtil.ARTWORK_ID, artX, artY, ART_SIZE, ART_SIZE, 1.0F, ART_RADIUS, ColorUtil.getColor(255, alpha));
         } else {
            RenderUtil.Render2D.rect(artX, artY, ART_SIZE, ART_SIZE, ColorUtil.multAlpha(new Color(30, 30, 36).getRGB(), alpha), ART_RADIUS);
            Fonts.icon.drawCentered("M", artX + ART_SIZE / 2.0F, artY + ART_SIZE / 2.0F - 1.75F * S, 3.75F * S, ThemeColor.getHudColor(alpha));
         }

         float textX = artX + ART_SIZE + 5.0F * S;
         float textW = x + WIDTH - PAD - textX;
         Font titleFont = Fonts.sf_regular;
         Font metaFont = Fonts.sf_regular;
         String title = info.getTitle().isEmpty() ? "Нет трека" : info.getTitle();
         String artist = info.getArtist().isEmpty() ? "—" : info.getArtist();
         Scissor.enable(textX, artY, textW, ART_SIZE);
         titleFont.drawFadingText(title, textX, artY + 2.0F * S, textW, ColorUtil.getColor(255, alpha), 7.0F * S);
         metaFont.drawFadingText(artist, textX, artY + 10.0F * S, textW, ColorUtil.getColor(180, alpha), 6.0F * S);
         Scissor.disable();
         long duration = Math.max(1L, info.getDuration());
         long position = MathHelper.clamp(info.getPosition(), 0L, duration);
         String posText = qGdtcU(position);
         String durText = qGdtcU(duration);
         float timeSize = 6.0F * S;
         float progressRowY = artY + ART_SIZE + 2.0F * S;
         float posW = metaFont.getWidth(posText, timeSize);
         float durW = metaFont.getWidth(durText, timeSize);
         int timeColor = ColorUtil.getColor(150, alpha);
         metaFont.draw(posText, x + PAD, progressRowY + 0.5F * S, timeSize, timeColor);
         metaFont.draw(durText, x + WIDTH - PAD - durW, progressRowY + 0.5F * S, timeSize, timeColor);
         float barX = x + PAD + posW + 2.5F * S;
         float barW = x + WIDTH - PAD - durW - 2.5F * S - barX;
         float barY = progressRowY + 3.25F * S;
         float barH = 1.25F * S;
         float targetProgress = barW * ((float)position / (float)duration);
         this.progressWidth = MathHelper.lerp(0.18F, this.progressWidth, MathHelper.clamp(targetProgress, 0.0F, barW));
         int trackColor = ColorUtil.multAlpha(new Color(0).getRGB(), alpha * 0.1F);
         RenderUtil.Render2D.rect(barX, barY, barW, barH, trackColor, barH / 2.0F);
         if (this.progressWidth > 0.5F) {
            int[] progressColors = new int[]{
               ColorUtil.multAlpha(ColorUtil.getClientColor1(1), alpha),
               ColorUtil.multAlpha(ColorUtil.getClientColor1(1), alpha),
               ColorUtil.multAlpha(ColorUtil.getClientColor1(1), alpha),
               ColorUtil.multAlpha(ColorUtil.getClientColor1(1), alpha)
            };
            RenderUtil.Render2D.gradientRect(barX, barY, this.progressWidth, barH, progressColors, barH / 2.0F);
         }

         float controlsY = y + HEIGHT - PAD - 5.0F * S;
         float centerX = x + WIDTH / 2.0F;
         float controlSpacing = 10.0F * S;
         int controlColor = ThemeColor.getHudColor(alpha);
         int controlColor2 = ThemeColor.getHudColor(alpha * 0.6F);
         this.prevW = 6.0F * S;
         this.prevH = 5.0F * S;
         this.prevX = centerX - controlSpacing - this.prevW / 2.0F;
         this.prevY = controlsY;
         this.playW = 6.0F * S;
         this.playH = 5.0F * S;
         this.playX = centerX - this.playW / 2.0F;
         this.playY = controlsY;
         this.nextW = 6.0F * S;
         this.nextH = 5.0F * S;
         this.nextX = centerX + controlSpacing - this.nextW / 2.0F;
         this.nextY = controlsY;
         Font icon = Fonts.icon;
         float iconSize = 4.5F * S;
         icon.drawCentered("O", this.prevX + this.prevW / 2.0F, controlsY + 0.75F * S, iconSize, controlColor2);
         icon.drawCentered(info.getPlaying() ? "V" : "M", this.playX + this.playW / 2.0F, controlsY + 0.75F * S, iconSize, controlColor);
         icon.drawCentered("N", this.nextX + this.nextW / 2.0F, controlsY + 0.75F * S, iconSize, controlColor2);
         dragSetting.size.set(WIDTH, HEIGHT);
      }
   }

   public synchronized void shutdown() {
      if (this.executor != null) {
         this.executor.shutdownNow();
      }

      MediaTextureUtil.reset();
   }

   public static boolean ISleJgRew(double mx, double my, float x, float y, float w, float h) {
      return mx >= x && mx <= x + w && my >= y && my <= y + h;
   }

   public static String qGdtcU(long seconds) {
      long mins = seconds / 60L;
      long secs = seconds % 60L;
      return String.format("%d:%02d", mins, secs);
   }
}
