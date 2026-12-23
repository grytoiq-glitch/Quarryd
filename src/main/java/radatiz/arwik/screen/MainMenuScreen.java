package radatiz.arwik.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import radatiz.arwik.Client;
import radatiz.arwik.alt.AltManager;
import radatiz.arwik.lang.Lang;
import radatiz.arwik.utils.animation.Animation;
import radatiz.arwik.utils.animation.Easings;
import radatiz.arwik.utils.annotation.IMinecraft;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.math.MathUtil;
import radatiz.arwik.utils.render.Draw;
import radatiz.arwik.utils.render.MainMenuShaderRenderer;
import radatiz.arwik.utils.render.Render2D;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.ScreenBlur;
import radatiz.arwik.utils.render.TexturePipeline;
import radatiz.arwik.utils.render.ThemeBackground;
import radatiz.arwik.utils.render.font.Font;
import radatiz.arwik.utils.render.font.Fonts;

@Environment(EnvType.CLIENT)
public class MainMenuScreen extends Screen implements IMinecraft {
   public static final Identifier SHARP_FLAKE_TEX = Identifier.of("client", "textures/menu/snow_bokeh_sharp.png");
   public static final Identifier SOFT_BOKEH_TEX = Identifier.of("client", "textures/menu/snow_bokeh_soft.png");
   public static final Identifier FROST_FLOOR_TEX = Identifier.of("client", "textures/menu/snow_glow_floor.png");
   public static final int SNOW_COUNT = 135;
   public static final int[] FLAKE_COLORS = new int[4];
   public static final float[] FLAKE_RADII = new float[]{0.0F, 0.0F, 0.0F, 0.0F};
   public final MainMenuScreen.SnowFlake[] snowFlakes = new MainMenuScreen.SnowFlake[135];
   public long lastSnowNs;
   public float snowTimeSec;
   public double prevSnowMouseX;
   public double prevSnowMouseY;
   public boolean hasPrevSnowMouse;
   public Animation alpha = new Animation();
   public final List<MainMenuScreen.MenuButton> buttons = new ArrayList<>();
   public MainMenuScreen.MenuButton multiplayerButton;
   public MainMenuScreen.MenuButton singleplayerButton;
   public MainMenuScreen.MenuButton settingsButton;
   public MainMenuScreen.MenuButton accountsButton;
   public MainMenuScreen.MenuButton modsButton;
   public MainMenuScreen.MenuButton exitButton;
   public boolean exit = false;
   public float scaleFix = 1.0F;
   public double lastMouseX;
   public double lastMouseY;
   public final MainMenuShaderRenderer menuShader = new MainMenuShaderRenderer();
   public boolean exitSlideDragging = false;
   public float exitSlideProgress = 0.0F;
   public float langBtnX;
   public float langBtnY;
   public float langBtnW;
   public float langBtnH;
   public final Animation langHover = new Animation();

   public MainMenuScreen() {
      super(Text.literal("MainMenuScreen"));
      this.oafS4XjrQ7I();
   }

   public void oafS4XjrQ7I() {
      Random rng = new Random(20261203L);

      for (int i = 0; i < 135; i++) {
         MainMenuScreen.SnowFlake f = new MainMenuScreen.SnowFlake();
         f.xNorm = rng.nextFloat();
         f.yNorm = rng.nextFloat();
         float r = rng.nextFloat();
         if (r < 0.36F) {
            f.depth = 0.22F + rng.nextFloat() * 0.22F;
            f.bokeh = false;
            f.size = 2.6F + rng.nextFloat() * 2.4F;
            f.baseAlpha = 0.22F + rng.nextFloat() * 0.24F;
         } else if (r < 0.78F) {
            f.depth = 0.45F + rng.nextFloat() * 0.38F;
            f.bokeh = false;
            f.size = 4.4F + rng.nextFloat() * 4.4F;
            f.baseAlpha = 0.48F + rng.nextFloat() * 0.38F;
         } else if (r < 0.91F) {
            f.depth = 0.85F + rng.nextFloat() * 0.18F;
            f.bokeh = false;
            f.size = 7.5F + rng.nextFloat() * 4.5F;
            f.baseAlpha = 0.62F + rng.nextFloat() * 0.32F;
         } else {
            f.depth = 1.04F + rng.nextFloat() * 0.32F;
            f.bokeh = true;
            f.size = 13.0F + rng.nextFloat() * 15.0F;
            f.baseAlpha = 0.11F + rng.nextFloat() * 0.15F;
         }

         f.fallSpeed = (18.0F + rng.nextFloat() * 24.0F) * (0.45F + 0.65F * f.depth);
         f.swayAmp = (5.0F + rng.nextFloat() * 14.0F) * (0.6F + 0.5F * f.depth);
         f.swayFreq = 0.55F + rng.nextFloat() * 1.15F;
         f.phase = rng.nextFloat() * 6.283F;
         f.tumblePhase = rng.nextFloat() * 6.283F;
         f.tumbleSpeed = 1.2F + rng.nextFloat() * 2.2F;
         f.rot = rng.nextFloat() * 6.283F;
         f.rotSpeed = (rng.nextFloat() - 0.5F) * 1.1F;
         f.coolTint = i % 3 == 0;
         this.snowFlakes[i] = f;
      }
   }

   public void init() {
      this.exit = false;
      this.alpha.set(0.0);
      this.alpha.run(1.0, 0.5, Easings.BACK_OUT);
      AltManager.get().bootstrap();
      this.Kxug82ysvP();
   }

   public void Kxug82ysvP() {
      this.buttons.clear();
      this.singleplayerButton = new MainMenuScreen.MenuButton(
         "Одиночная игра",
         "Singleplayer",
         "Играть в кампанию и оффлайн-миры",
         "Play the campaign and offline worlds",
         () -> mc.setScreen(new SelectWorldScreen(this))
      );
      this.multiplayerButton = new MainMenuScreen.MenuButton(
         "Сетевая игра",
         "Multiplayer",
         "Подключиться к мультиплеер-серверам",
         "Join and play on multiplayer servers",
         () -> mc.setScreen(new MultiplayerScreen(this))
      );
      this.buttons.add(this.multiplayerButton);
      this.buttons.add(this.singleplayerButton);
      if (FabricLoader.getInstance().isModLoaded("modmenu")) {
         this.modsButton = new MainMenuScreen.MenuButton(
            "Моды", "Mods", "Управление установленными модификациями", "Manage your installed modifications", () -> {
               try {
                  Class<?> modMenuClass = Class.forName("com.terraformersmc.modmenu.gui.ModsScreen");
                  Screen modsScreen = (Screen)modMenuClass.getConstructor(Screen.class).newInstance(this);
                  mc.setScreen(modsScreen);
               } catch (Exception var3) {
                  var3.printStackTrace();
               }
            }
         );
         this.buttons.add(this.modsButton);
      } else {
         this.modsButton = null;
      }

      this.accountsButton = new MainMenuScreen.MenuButton(
         "Аккаунты", "Accounts", "Переключение и управление аккаунтами", "Switch and manage your accounts", () -> mc.setScreen(new AltManagerScreen(this))
      );
      this.settingsButton = new MainMenuScreen.MenuButton(
         "Настройки", "Settings", "Настройки игры и видео", "Adjust game and video options", () -> mc.setScreen(new OptionsScreen(this, mc.options))
      );
      this.exitButton = new MainMenuScreen.MenuButton(
         "Выход", "Exit", "Закрыть игру и выйти на рабочий стол", "Close the game and return to desktop", true, () -> mc.scheduleStop()
      );
      this.buttons.add(this.settingsButton);
      this.buttons.add(this.accountsButton);
      this.buttons.add(this.exitButton);
   }

   public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
   }

   public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
      this.oJ5qNp9AcF();
      mouseX = (int)(mouseX / this.scaleFix);
      mouseY = (int)(mouseY / this.scaleFix);
      this.lastMouseX = mouseX;
      this.lastMouseY = mouseY;
      this.alpha.update();
      this.renderOverlay(context);
   }

   public void renderOverlay(DrawContext context) {
      float targetScale = 2.0F;
      float currentScale = mc.getWindow().getScaleFactor();
      this.scaleFix = targetScale / currentScale;
      int screenWidth = (int)(mc.getWindow().getScaledWidth() / this.scaleFix);
      int screenHeight = (int)(mc.getWindow().getScaledHeight() / this.scaleFix);
      if (context != null) {
         context.getMatrices().pushMatrix();
      }

      Render2D.beginOverlay();
      float alphaVal = this.alpha.get();
      float parallaxStrength = 0.07F;
      float offsetX = (screenWidth / 2.0F - (float)this.lastMouseX) * parallaxStrength;
      float offsetY = (screenHeight / 2.0F - (float)this.lastMouseY) * parallaxStrength;
      float bgScale = 1.1F;
      float bgW = screenWidth * bgScale;
      float bgH = screenHeight * bgScale;
      float bgX = (screenWidth - bgW) / 2.0F + offsetX;
      float bgY = (screenHeight - bgH) / 2.0F + offsetY;
      RenderUtil.Images.texture(ThemeBackground.get(), bgX, bgY, bgW, bgH, ColorUtil.getColor(255, Math.max(alphaVal, 0.25F)));
      ScreenBlur.capture(2);
      RenderUtil.Blur.blur(0.0F, 0.0F, screenWidth, screenHeight, alphaVal, ColorUtil.getColor(0, alphaVal * 0.2F));
      ScreenBlur.capture(4);
      this.Ex8QRyyeJ(screenWidth, screenHeight);
      this.HyovbYJOq(screenWidth, screenHeight, alphaVal, offsetX, offsetY);
      Fonts.nightix_2
         .drawCentered("G", screenWidth / 2, screenHeight * 0.32F + 30.0F - 30.0F * alphaVal, 16.0F, ColorUtil.replAlpha(ColorUtil.client(), alphaVal));
      Fonts.sf_regular.drawCentered("NightShift Leak by @userglim", screenWidth / 2, screenHeight * 0.36F + 30.0F - 30.0F * alphaVal, 12.0F, ColorUtil.getColor(255, alphaVal));

      for (MainMenuScreen.MenuButton b : this.buttons) {
         b.update(this.lastMouseX, this.lastMouseY);
      }

      this.hes3WSJFgIA(screenWidth, screenHeight, alphaVal);
      this.ujEhoEsSe(screenWidth, alphaVal);
      Client.get().render2D().flushAll();
      this.Sm9XZ1nr(screenWidth, screenHeight, alphaVal, offsetX, true);
      Render2D.endOverlay();
      if (context != null) {
         context.getMatrices().popMatrix();
      }
   }

   public void Ex8QRyyeJ(int screenWidth, int screenHeight) {
      long nowNs = System.nanoTime();
      float dt = this.lastSnowNs == 0L ? 0.016F : Math.min(0.05F, (float)(nowNs - this.lastSnowNs) / 1.0E9F);
      this.lastSnowNs = nowNs;
      this.snowTimeSec += dt;
      float h = Math.max(240.0F, (float)screenHeight);
      float w = Math.max(320.0F, (float)screenWidth);
      float mouseVx = 0.0F;
      float mouseVy = 0.0F;
      if (this.hasPrevSnowMouse) {
         mouseVx = Math.max(-420.0F, Math.min(420.0F, (float)((this.lastMouseX - this.prevSnowMouseX) / Math.max(0.008F, dt))));
         mouseVy = Math.max(-420.0F, Math.min(420.0F, (float)((this.lastMouseY - this.prevSnowMouseY) / Math.max(0.008F, dt))));
      }

      this.prevSnowMouseX = this.lastMouseX;
      this.prevSnowMouseY = this.lastMouseY;
      this.hasPrevSnowMouse = true;
      boolean hasCursorWake = mouseVx * mouseVx + mouseVy * mouseVy > 400.0F;
      float globalWind = (float)(Math.sin(this.snowTimeSec * 0.28) * 11.0 + Math.sin(this.snowTimeSec * 0.71) * 5.0);
      float damp = (float)Math.exp(-2.8 * dt);

      for (MainMenuScreen.SnowFlake f : this.snowFlakes) {
         if (hasCursorWake) {
            float fx = f.xNorm * w;
            float fy = f.yNorm * h;
            float dx = fx - (float)this.lastMouseX;
            float dy = fy - (float)this.lastMouseY;
            float distSq = dx * dx + dy * dy;
            float radius = 58.0F * f.depth;
            if (distSq < radius * radius) {
               float falloff = 1.0F - (float)Math.sqrt(distSq) / radius;
               f.vx = f.vx + (mouseVx * 0.22F + dx * 1.4F) * falloff * f.depth * dt;
               f.vy = f.vy + (mouseVy * 0.16F + dy * 1.1F) * falloff * f.depth * dt;
            }
         }

         f.vx *= damp;
         f.vy *= damp;
         float flutterX = (float)Math.sin(this.snowTimeSec * f.swayFreq + f.phase) * f.swayAmp * 0.42F;
         f.xNorm = f.xNorm + (globalWind * f.depth + flutterX + f.vx) * dt / w;
         f.yNorm = f.yNorm + (f.fallSpeed + f.vy) * dt / h;
         f.tumblePhase = f.tumblePhase + f.tumbleSpeed * dt;
         f.rot = f.rot + f.rotSpeed * dt;
         if (f.yNorm > 1.06F) {
            f.yNorm = -0.06F;
            f.xNorm = f.xNorm + 0.31F + (float)Math.sin(f.phase) * 0.13F;
            f.vx = 0.0F;
            f.vy = 0.0F;
         }

         if (f.xNorm < -0.06F) {
            f.xNorm++;
         }

         if (f.xNorm > 1.06F) {
            f.xNorm--;
         }
      }
   }

   public void HyovbYJOq(int screenWidth, int screenHeight, float alphaVal, float offsetX, float offsetY) {
      if (!(alphaVal <= 0.01F)) {
         this.Sm9XZ1nr(screenWidth, screenHeight, alphaVal, offsetX, false);
         float floorH = Math.max(64.0F, Math.min(96.0F, screenHeight * 0.19F));
         Draw.texture(
            FROST_FLOOR_TEX,
            -24.0F + offsetX * 0.25F,
            screenHeight - floorH,
            screenWidth + 48.0F,
            floorH + 2.0F,
            1.0F,
            0.0F,
            ColorUtil.getColor(255, alphaVal * 0.9F)
         );
      }
   }

   public void Sm9XZ1nr(int screenWidth, int screenHeight, float alphaVal, float offsetX, boolean foreground) {
      if (!(alphaVal <= 0.01F)) {
         TexturePipeline texPipe = Client.get().render2D().getTexturePipeline();
         int queued = 0;

         for (MainMenuScreen.SnowFlake f : this.snowFlakes) {
            boolean isFront = f.depth >= 0.95F;
            if (isFront == foreground) {
               float x = f.xNorm * screenWidth + (float)Math.sin(this.snowTimeSec * f.swayFreq + f.phase) * f.swayAmp + offsetX * (0.22F + 0.55F * f.depth);
               float y = f.yNorm * screenHeight;
               float edgeFade = 1.0F;
               if (y < 18.0F) {
                  edgeFade = Math.max(0.0F, (y + 16.0F) / 34.0F);
               } else if (y > screenHeight - 18.0F) {
                  edgeFade = Math.max(0.0F, (screenHeight - y + 10.0F) / 28.0F);
               }

               float a = Math.max(0.0F, Math.min(1.0F, f.baseAlpha * alphaVal * edgeFade));
               if (!(a <= 0.015F)) {
                  int r = f.coolTint ? 228 : 250;
                  int g = f.coolTint ? 242 : 252;
                  int col = ColorUtil.getColor(r, g, 255, Math.round(a * 255.0F));
                  FLAKE_COLORS[0] = col;
                  FLAKE_COLORS[1] = col;
                  FLAKE_COLORS[2] = col;
                  FLAKE_COLORS[3] = col;
                  float flutterSquash = f.bokeh ? 1.0F : 0.76F + 0.24F * (float)Math.sin(f.tumblePhase);
                  float dw = f.size * flutterSquash;
                  float dh = f.size;
                  texPipe.drawTexture(
                     f.bokeh ? SOFT_BOKEH_TEX : SHARP_FLAKE_TEX,
                     x - dw * 0.5F,
                     y - dh * 0.5F,
                     dw,
                     dh,
                     0.0F,
                     0.0F,
                     1.0F,
                     1.0F,
                     FLAKE_COLORS,
                     FLAKE_RADII,
                     1.0F,
                     f.rot
                  );
                  if (++queued >= 40) {
                     texPipe.flush();
                     queued = 0;
                  }
               }
            }
         }

         if (queued > 0) {
            texPipe.flush();
         }
      }
   }

   public void hes3WSJFgIA(int screenWidth, int screenHeight, float alphaVal) {
      this.MPRdfP15FNU();
      float gap = 4.0F;
      float panelWidth = Math.min(220.0F, screenWidth - 36.0F);
      float cardWidth = (panelWidth - gap) / 2.0F;
      float cardHeight = 25.0F;
      float totalCardsWidth = cardWidth * 2.0F + gap;
      float smallGap = 4.0F;
      int smallCount = this.modsButton == null ? 2 : 3;
      float smallWidth = (totalCardsWidth - smallGap * (smallCount - 1)) / smallCount;
      float smallHeight = 25.0F;
      float exitWidth = Math.min(150.0F, totalCardsWidth * 0.65F);
      float exitHeight = 25.0F;
      float totalBlockHeight = cardHeight + gap + smallHeight + gap + exitHeight;
      float startX = screenWidth / 2.0F - totalCardsWidth / 2.0F;
      float startY = screenHeight / 2.0F - totalBlockHeight / 2.0F;
      float appearY = (1.0F - alphaVal) * 34.0F;
      float currentY = startY + appearY;
      this.multiplayerButton.drawHero(startX, currentY, cardWidth, cardHeight, alphaVal, 0);
      this.singleplayerButton.drawHero(startX + cardWidth + gap, currentY, cardWidth, cardHeight, alphaVal, 1);
      currentY += cardHeight + gap;
      this.settingsButton.drawCompact(startX, currentY, smallWidth, smallHeight, alphaVal, "l");
      float smallX = startX + (smallWidth + smallGap);
      this.accountsButton.drawCompact(smallX, currentY, smallWidth, smallHeight, alphaVal, "m");
      if (this.modsButton != null) {
         smallX += smallWidth + smallGap;
         this.modsButton.drawCompact(smallX, currentY, smallWidth, smallHeight, alphaVal, "n");
      }

      currentY += smallHeight + gap;
      float exitX = screenWidth / 2.0F - exitWidth / 2.0F;
      this.exitButton.drawExit(exitX, currentY, exitWidth, exitHeight, alphaVal, this.exitSlideProgress, this.exitSlideDragging);
   }

   public void MPRdfP15FNU() {
      if (this.exitSlideDragging && this.exitButton != null) {
         float trackX = this.exitButton.getLastX() + 5.0F;
         float trackW = Math.max(1.0F, this.exitButton.getLastW() - 34.0F);
         this.exitSlideProgress = Math.max(0.0F, Math.min(1.0F, ((float)this.lastMouseX - trackX) / trackW));
      }
   }

   public void ujEhoEsSe(int screenWidth, float alphaVal) {
      float w = 25.0F;
      float h = 15.0F;
      float bx = screenWidth - w - 12.0F;
      float by = 12.0F;
      this.langBtnX = bx;
      this.langBtnY = by;
      this.langBtnW = w;
      this.langBtnH = h;
      boolean hov = MathUtil.isHovered((float)this.lastMouseX, (float)this.lastMouseY, bx, by, w, h);
      this.langHover.update();
      this.langHover.run(hov ? 1.0 : 0.0, 0.18F, Easings.QUAD_OUT);
      float hp = this.langHover.get();
      int accent = ColorUtil.getColor(125, 145, 244);
      RenderUtil.Blur.blur(bx, by, w, h, 1.0F, 5.0F, ColorUtil.getColor(20, alphaVal * (0.3F + 0.1F * hp)));
      int textColor = ColorUtil.replAlpha(ColorUtil.interpolateColor(ColorUtil.getColor(170, 170, 170, 1.0F), accent, hp), alphaVal);
      Fonts.sf_regular.drawCentered(Lang.tag(), bx + w / 2.0F, by + h / 2.0F - 3.8F, 6.0F, textColor);
   }

   public boolean mouseClicked(Click click, boolean doubled) {
      float mouseX = (float)(click.x() / this.scaleFix);
      float mouseY = (float)(click.y() / this.scaleFix);
      int button = click.button();
      if (button == 0) {
         if (MathUtil.isHovered(mouseX, mouseY, this.langBtnX, this.langBtnY, this.langBtnW, this.langBtnH)) {
            Lang.toggle();
            return true;
         }

         for (MainMenuScreen.MenuButton btn : this.buttons) {
            if (btn.isHovered()) {
               if (btn == this.exitButton) {
                  this.exitSlideDragging = true;
                  this.MPRdfP15FNU();
                  return true;
               }

               btn.onClick();
               return true;
            }
         }
      }

      return super.mouseClicked(click, doubled);
   }

   public boolean mouseDragged(Click click, double offsetX, double offsetY) {
      if (this.exitSlideDragging) {
         this.lastMouseX = click.x() / this.scaleFix;
         this.lastMouseY = click.y() / this.scaleFix;
         this.MPRdfP15FNU();
         return true;
      } else {
         return super.mouseDragged(click, offsetX, offsetY);
      }
   }

   public boolean mouseReleased(Click click) {
      if (this.exitSlideDragging) {
         this.lastMouseX = click.x() / this.scaleFix;
         this.lastMouseY = click.y() / this.scaleFix;
         this.MPRdfP15FNU();
         this.exitSlideDragging = false;
         if (this.exitSlideProgress >= 0.9F) {
            this.exitSlideProgress = 1.0F;
            this.exitButton.onClick();
         } else {
            this.exitSlideProgress = 0.0F;
         }

         return true;
      } else {
         return super.mouseReleased(click);
      }
   }

   public boolean shouldPause() {
      return false;
   }

   public boolean shouldCloseOnEsc() {
      if (!this.exit) {
         this.exit = false;
      }

      return false;
   }

   public void oJ5qNp9AcF() {
      if (this.exit && this.alpha.isFinished()) {
         this.close();
         this.alpha.run(0.0, 0.5, Easings.SINE_OUT);
         this.exit = false;
      }
   }

   @Environment(EnvType.CLIENT)
   public static class MenuButton {
      public final String textRu;
      public final String textEn;
      public final String descRu;
      public final String descEn;
      public final Runnable action;
      public final boolean danger;
      public final Animation hoverAnim = new Animation();
      public boolean hovered;
      public float lastX;
      public float lastY;
      public float lastW;
      public float lastH;

      public MenuButton(String textRu, String textEn, String descRu, String descEn, Runnable action) {
         this(textRu, textEn, descRu, descEn, false, action);
      }

      public MenuButton(String textRu, String textEn, String descRu, String descEn, boolean danger, Runnable action) {
         this.textRu = textRu;
         this.textEn = textEn;
         this.descRu = descRu;
         this.descEn = descEn;
         this.danger = danger;
         this.action = action;
         this.hoverAnim.set(0.0);
      }

      public String GUpjRL() {
         return Lang.pick(this.textRu, this.textEn);
      }

      public String txKnSPLLzP() {
         return Lang.pick(this.descRu, this.descEn);
      }

      public float getWidth() {
         Font font = Fonts.sf_regular;
         return Math.max(font.getWidth(this.GUpjRL(), 8.0F), font.getWidth(this.txKnSPLLzP(), 6.0F)) + 34.0F;
      }

      public float getHoverValue() {
         return this.hoverAnim.get();
      }

      public void update(double mouseX, double mouseY) {
         this.hovered = MathUtil.isHovered((float)mouseX, (float)mouseY, this.lastX, this.lastY, this.lastW, this.lastH);
         this.hoverAnim.update();
         this.hoverAnim.run(this.hovered ? 1.0 : 0.0, 0.18F, Easings.QUAD_OUT);
      }

      public void vSIwapd(float x, float y, float width, float height) {
         this.lastX = x;
         this.lastY = y;
         this.lastW = width;
         this.lastH = height;
      }

      public float getLastX() {
         return this.lastX;
      }

      public float getLastW() {
         return this.lastW;
      }

      public void drawHero(float x, float y, float width, float height, float globalAlpha, int variant) {
         this.vSIwapd(x, y, width, height);
         float hp = this.hoverAnim.get();
         float radius = 6.0F;
         int accent = ColorUtil.overCol(ColorUtil.getColor(125, 125, 125), ColorUtil.client(), hp);
         RenderUtil.Blur.blur(x, y, width, height, 1.0F, 6.0F, ColorUtil.getColor(12, globalAlpha * (0.3F + hp * 0.1F)));
         int textColor = ColorUtil.replAlpha(
            ColorUtil.interpolateColor(ColorUtil.getColor(255, 1.0F), ColorUtil.getColor(255, 1.0F), hp), globalAlpha * (0.3F + hp * 0.7F)
         );
         Fonts.sf_regular.draw(this.GUpjRL(), x + 12.0F, y + 7.8F, 7.0F, textColor);
         Fonts.icon.drawCentered(variant == 0 ? "j" : "k", x + width - 15.0F, y + 9.25F, 6.0F, ColorUtil.replAlpha(accent, globalAlpha * (0.3F + hp * 0.7F)));
      }

      public void drawCompact(float x, float y, float width, float height, float globalAlpha, String icon) {
         this.vSIwapd(x, y, width, height);
         float hp = this.hoverAnim.get();
         float radius = 6.0F;
         int accent = ColorUtil.overCol(ColorUtil.getColor(255), ColorUtil.client(), hp);
         int fill = ColorUtil.getColor(12, globalAlpha * (0.3F + hp * 0.1F));
         RenderUtil.Blur.blur(x, y, width, height, 1.0F, radius, fill);
         int textColor = ColorUtil.replAlpha(ColorUtil.getColor(255), globalAlpha * (0.3F + hp * 0.7F));
         Fonts.sf_regular.draw(this.GUpjRL(), x + 12.0F, y + 7.8F, 7.0F, textColor);
         Fonts.icon.drawCentered(icon, x + width - 15.0F, y + 9.25F, 6.0F, ColorUtil.replAlpha(accent, globalAlpha * (0.2F + hp * 0.8F)));
      }

      public void drawExit(float x, float y, float width, float height, float globalAlpha, float slideProgress, boolean dragging) {
         this.vSIwapd(x, y, width, height);
         float hp = this.hoverAnim.get();
         float radius = 6.0F;
         int accent = ColorUtil.getColor(255, dragging ? 145 : 255, dragging ? 145 : 255);
         int fill = ColorUtil.getColor(20, globalAlpha * (0.35F + hp * 0.1F));
         float progress = Math.max(0.0F, Math.min(1.0F, slideProgress));
         float knobSize = height - 8.0F;
         float knobX = x + 5.0F + (width - knobSize - 10.0F) * progress;
         RenderUtil.Blur.blur(x, y, width, height, 1.0F, radius, fill);
         RenderUtil.Render2D.rect(
            knobX, y + 4.0F, knobSize, knobSize, ColorUtil.getColor(255, 255, 255, globalAlpha * (0.02F + hp * 0.03F + (dragging ? 0.02F : 0.0F))), 4.0F
         );
         Fonts.icon
            .drawCentered(
               "i", knobX + knobSize / 2.0F, y + height / 2.0F - 3.0F, 7.0F, ColorUtil.replAlpha(accent, globalAlpha * (0.2F + hp * 0.2F + progress * 0.2F))
            );
         Fonts.sf_regular
            .drawCentered(
               Lang.pick("Сдвиньте, чтобы выйти", "Slide to exit"),
               x + width / 2.0F + 8.0F,
               y + height / 2.0F - 4.4F,
               7.0F,
               ColorUtil.getColor(255, globalAlpha * (0.1F + hp * 0.2F - progress * 0.16F))
            );
      }

      public void draw(float x, float y, float width, float height, float globalAlpha) {
         float hp = this.hoverAnim.get();
         float radius = 6.0F;
         int accent = ColorUtil.getColor(125, 145, 244);
         this.vSIwapd(x, y, width, height);
         int fill = this.danger
            ? ColorUtil.overCol(ColorUtil.getColor(12, globalAlpha * (0.3F - 0.2F * hp)), ColorUtil.getColor(45, 0, 0, globalAlpha * 0.3F), hp)
            : ColorUtil.getColor(12, globalAlpha * (0.3F - 0.2F * hp));
         RenderUtil.Blur.blur(x, y, width, height, 1.0F, radius, fill);
         Font font = Fonts.sf_regular;
         int titleTarget = this.danger ? ColorUtil.getColor(255, 125, 125) : accent;
         int titleColor = ColorUtil.replAlpha(ColorUtil.interpolateColor(ColorUtil.getColor(160, 160, 160, 1.0F), titleTarget, hp), globalAlpha);
         String text = this.GUpjRL();
         float titleX = x + width / 2.0F - font.getWidth(text, 8.0F) / 2.0F;
         font.draw(text, titleX, y + 12.0F, 8.0F, titleColor);
      }

      public boolean isHovered() {
         return this.hovered;
      }

      public void onClick() {
         if (this.action != null) {
            this.action.run();
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public static final class SnowFlake {
      public float xNorm;
      public float yNorm;
      public float vx;
      public float vy;
      public float depth;
      public float size;
      public float fallSpeed;
      public float swayAmp;
      public float swayFreq;
      public float phase;
      public float tumblePhase;
      public float tumbleSpeed;
      public float rot;
      public float rotSpeed;
      public float baseAlpha;
      public boolean bokeh;
      public boolean coolTint;
   }
}
