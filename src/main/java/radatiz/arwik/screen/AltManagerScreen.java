package radatiz.arwik.screen;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import radatiz.arwik.alt.Account;
import radatiz.arwik.alt.AltManager;
import radatiz.arwik.lang.Lang;
import radatiz.arwik.utils.animation.Animation;
import radatiz.arwik.utils.animation.Easings;
import radatiz.arwik.utils.annotation.IMinecraft;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.math.MathUtil;
import radatiz.arwik.utils.render.Render2D;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.Scissor;
import radatiz.arwik.utils.render.ScreenBlur;
import radatiz.arwik.utils.render.ThemeBackground;
import radatiz.arwik.utils.render.font.Font;
import radatiz.arwik.utils.render.font.Fonts;

@Environment(EnvType.CLIENT)
public class AltManagerScreen extends Screen implements IMinecraft {
   public final Screen parent;
   public final Animation alpha = new Animation();
   public float scaleFix = 1.0F;
   public float mouseX;
   public float mouseY;
   public String inputText = "";
   public boolean inputFocused = false;
   public float scroll = 0.0F;
   public float scrollTarget = 0.0F;
   public boolean settingsOpen = false;
   public String randomBase = "";
   public boolean baseFocused = false;
   public final Animation addAnim = new Animation();
   public final Animation genAnim = new Animation();
   public final Animation inputAnim = new Animation();
   public final Animation gearAnim = new Animation();
   public final Animation settingsAnim = new Animation();
   public final Animation baseAnim = new Animation();
   public float gearX;
   public float gearY;
   public float gearW;
   public float gearH;
   public float sideX;
   public float sideY;
   public float sideW;
   public float sideH;
   public float baseX;
   public float baseY;
   public float baseW;
   public float baseH;
   public final Map<Account, AltManagerScreen.RowAnims> rowAnims = new IdentityHashMap<>();
   public final Set<Account> removing = Collections.newSetFromMap(new IdentityHashMap<>());
   public final SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm");
   public float panelX;
   public float panelY;
   public float panelW;
   public float panelH;
   public float inputX;
   public float inputY;
   public float inputW;
   public float inputH;
   public float addX;
   public float addY;
   public float addW;
   public float addH;
   public float genX;
   public float genY;
   public float genW;
   public float genH;
   public float listX;
   public float listY;
   public float listW;
   public float listH;
   public final List<float[]> rowRects = new ArrayList<>();
   public final List<float[]> delRects = new ArrayList<>();
   public final List<float[]> favRects = new ArrayList<>();
   public final List<Account> rowRefs = new ArrayList<>();
   public static final float ROW_H = 20.0F;
   public static final float ROW_GAP = 4.0F;

   public AltManagerScreen(Screen parent) {
      super(Text.literal("AltManager"));
      this.parent = parent;
   }

   public void init() {
      this.alpha.set(0.0);
      this.alpha.run(1.0, 0.5, Easings.BACK_OUT);
   }

   public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
   }

   public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
      this.mouseX = mouseX / this.scaleFix;
      this.mouseY = mouseY / this.scaleFix;
      this.alpha.update();
      this.settingsAnim.update();
      float targetScale = 2.0F;
      float currentScale = mc.getWindow().getScaleFactor();
      this.scaleFix = targetScale / currentScale;
      int screenWidth = (int)(mc.getWindow().getScaledWidth() / this.scaleFix);
      int screenHeight = (int)(mc.getWindow().getScaledHeight() / this.scaleFix);
      if (context != null) {
         context.getMatrices().pushMatrix();
      }

      Render2D.beginOverlay();
      float a = this.alpha.get();
      float parallaxStrength = 0.07F;
      float offsetX = (screenWidth / 2.0F - mouseX) * parallaxStrength;
      float offsetY = (screenHeight / 2.0F - mouseY) * parallaxStrength;
      float bgScale = 1.1F;
      float bgW = screenWidth * bgScale;
      float bgH = screenHeight * bgScale;
      float bgX = (screenWidth - bgW) / 2.0F + offsetX;
      float bgY = (screenHeight - bgH) / 2.0F + offsetY;
      RenderUtil.Images.texture(ThemeBackground.get(), bgX, bgY, bgW, bgH, ColorUtil.getColor(255, Math.max(a, 0.25F)));
      ScreenBlur.capture(2);
      RenderUtil.Blur.blur(0.0F, 0.0F, screenWidth, screenHeight, a, ColorUtil.getColor(0, a * 0.2F));
      ScreenBlur.capture(4);
      Font font = Fonts.sf_regular;
      this.panelW = 280.0F;
      this.panelH = 274.0F;
      this.panelX = screenWidth / 2.0F - this.panelW / 2.0F;
      this.panelY = screenHeight / 2.0F - this.panelH / 2.0F + 16.0F - 16.0F * a;
      float pad = 5.0F;
      float btnH = 20.0F;
      float gap = 5.0F;
      this.addY = this.genY = this.panelY + this.panelH - pad - btnH;
      this.addH = this.genH = btnH;
      this.addW = this.genW = (this.panelW - pad * 2.0F - gap) / 2.0F;
      this.addX = this.panelX + pad;
      this.genX = this.addX + this.addW + gap;
      this.inputH = 20.0F;
      this.gearW = this.gearH = this.inputH;
      this.inputX = this.panelX + pad;
      this.inputW = this.panelW - pad * 2.0F - this.gearW - 6.0F;
      this.inputY = this.addY - gap - this.inputH;
      this.gearX = this.inputX + this.inputW + 6.0F;
      this.gearY = this.inputY;
      this.listX = this.panelX + pad;
      this.listY = this.panelY + pad;
      this.listW = this.panelW - pad * 2.0F;
      this.listH = this.inputY - gap - this.listY;
      this.oBwgxx6cD(a, font);
      RenderUtil.Blur.blur(this.panelX, this.panelY, this.panelW, this.panelH, a, 5.0F, ColorUtil.getColor(20, a * 0.4F));
      Fonts.sf_regular
         .drawCentered(
            "Чтобы выйти, нажмите ESC или кликните по пустому месту.",
            screenWidth / 2,
            this.panelY + this.panelH + 5.0F,
            9.0F,
            ColorUtil.getColor(255, a * 0.06F)
         );
      this.rowRects.clear();
      this.delRects.clear();
      this.favRects.clear();
      this.rowRefs.clear();
      List<Account> all = AltManager.get().getAccounts();
      List<Account> accs = AltManager.get().getSorted();
      float contentH = accs.size() * 24.0F;
      float maxScroll = Math.max(0.0F, contentH - this.listH);
      this.scrollTarget = MathUtil.clamp(this.scrollTarget, 0.0F, maxScroll);
      this.scroll = this.scroll + (this.scrollTarget - this.scroll) * 0.4F;
      this.rowAnims.keySet().retainAll(all);
      Scissor.enable(this.listX, this.listY, this.listW, this.listH, 2.0F);
      float off = 0.0F;
      String current = AltManager.get().currentName();
      List<Account> finished = null;

      for (Account acc : accs) {
         AltManagerScreen.RowAnims an = this.rowAnims.computeIfAbsent(acc, k -> new AltManagerScreen.RowAnims());
         boolean leaving = this.removing.contains(acc);
         an.appear.run(leaving ? 0.0 : 1.0, leaving ? 0.22 : 0.35, Easings.QUAD_OUT, true);
         float ap = MathUtil.clamp(an.appear.get(), 0.0F, 1.0F);
         float slotH = 24.0F * ap;
         if (!an.hasOff) {
            an.curOff = off;
            an.hasOff = true;
         } else {
            an.curOff = an.curOff + (off - an.curOff) * 0.35F;
         }

         float ry = this.listY - this.scroll + an.curOff;
         if (RenderUtil.Images.isUrlLoaded(acc.headUrl())) {
            an.headFade.run(1.0, 0.3, Easings.QUAD_OUT, true);
         }

         boolean visible = ry + slotH >= this.listY && ry <= this.listY + this.listH;
         boolean inside = this.durUXR4aFQ() >= this.listY && this.durUXR4aFQ() <= this.listY + this.listH;
         float dw = 16.0F;
         float dh = 16.0F;
         float dx = this.listX + this.listW - dw - 4.0F;
         float dy = ry + (20.0F - dh) / 2.0F;
         float fx = dx - dw - 4.0F;
         boolean hovered = !leaving && visible && inside && MathUtil.isHovered(this.cDbOq0(), this.durUXR4aFQ(), this.listX, ry, this.listW, 20.0F);
         boolean delHover = !leaving && visible && inside && MathUtil.isHovered(this.cDbOq0(), this.durUXR4aFQ(), dx, dy, dw, dh);
         boolean favHover = !leaving && visible && inside && MathUtil.isHovered(this.cDbOq0(), this.durUXR4aFQ(), fx, dy, dw, dh);
         boolean active = acc.name.equalsIgnoreCase(current);
         an.hover.run(hovered && !delHover && !favHover ? 1.0 : 0.0, 0.18, Easings.QUAD_OUT, true);
         an.del.run(delHover ? 1.0 : 0.0, 0.18, Easings.QUAD_OUT, true);
         an.favHover.run(favHover ? 1.0 : 0.0, 0.18, Easings.QUAD_OUT, true);
         an.fav.run(acc.favorite ? 1.0 : 0.0, 0.25, Easings.QUAD_OUT, true);
         an.active.run(active ? 1.0 : 0.0, 0.25, Easings.QUAD_OUT, true);
         an.hover.update();
         an.del.update();
         an.favHover.update();
         an.fav.update();
         an.active.update();
         an.appear.update();
         an.headFade.update();
         float hp = MathUtil.clamp(an.hover.get(), 0.0F, 1.0F);
         float dp = MathUtil.clamp(an.del.get(), 0.0F, 1.0F);
         float fhp = MathUtil.clamp(an.favHover.get(), 0.0F, 1.0F);
         float fv = MathUtil.clamp(an.fav.get(), 0.0F, 1.0F);
         float acp = MathUtil.clamp(an.active.get(), 0.0F, 1.0F);
         float hf = MathUtil.clamp(an.headFade.get(), 0.0F, 1.0F);
         if (visible) {
            float ra = a * ap;
            float slide = (1.0F - ap) * 10.0F;
            float rx = this.listX + slide;
            float rw = this.listW;
            dx = rx + rw - dw - 3.0F;
            int rowBg = ColorUtil.getColor(255, ra * (0.015F + 0.05F * hp + 0.03F * acp));
            RenderUtil.Render2D.rect(rx, ry, rw, 20.0F, rowBg, 4.0F);
            float asz = 12.0F;
            float axx = rx + 5.0F;
            float ay = ry + (20.0F - asz) / 2.0F;
            RenderUtil.Render2D.rect(axx, ay, asz, asz, ColorUtil.getColor(255, ra * 0.06F), 3.0F);
            RenderUtil.Images.url(acc.headUrl(), axx, ay, asz, asz, 1.0F, 3.0F, ColorUtil.getColor(255, ra * hf));
            float tx = axx + asz + 4.0F;
            font.draw(acc.name, tx, ry + 5.0F, 8.0F, ColorUtil.getColor(255, ra * (0.7F + 0.3F * acp)));
            Fonts.sf_regular
               .draw(
                  this.dateFormat.format(new Date(acc.created)),
                  tx + 1.0F + font.getWidth(acc.name, 8.0F),
                  ry + 5.0F,
                  5.0F,
                  ColorUtil.getColor(255, ra * (0.15F + 0.15F * acp))
               );
            dy = ry + (20.0F - dh) / 2.0F;
            fx = dx - dw - 2.0F;
            RenderUtil.Render2D.rect(fx, dy, dw, dh, ColorUtil.getColor(255, ra * (0.015F + 0.025F * fhp)), 3.0F);
            int starCol = ColorUtil.overCol(
               ColorUtil.getColor(255, 255, 255, ra * (0.45F + 0.25F * fhp)), ColorUtil.replAlpha(ColorUtil.getClientColor(1), ra), fv
            );
            Fonts.icon.drawCentered("o", fx + dw / 2.0F, dy + dh / 2.0F - 2.7F, 6.0F, starCol);
            RenderUtil.Render2D.rect(dx, dy, dw, dh, ColorUtil.getColor(255, ra * (0.015F + 0.025F * dp)), 3.0F);
            Fonts.icon
               .drawCentered(
                  "W",
                  dx + dw / 2.0F + 0.15F,
                  dy + 4.6F,
                  7.0F,
                  ColorUtil.overCol(ColorUtil.getColor(255, 255, 255, ra * 0.5F), ColorUtil.getColor(255, 125, 125, ra * 0.9F), dp)
               );
            if (!leaving) {
               this.rowRects.add(new float[]{rx, ry, rw - dw * 2.0F - 16.0F, 20.0F});
               this.delRects.add(new float[]{dx, dy, dw, dh});
               this.favRects.add(new float[]{fx, dy, dw, dh});
               this.rowRefs.add(acc);
            }
         }

         if (leaving && ap <= 0.01F) {
            if (finished == null) {
               finished = new ArrayList<>();
            }

            finished.add(acc);
         }

         off += slotH;
      }

      if (finished != null) {
         for (Account acc : finished) {
            AltManager.get().remove(acc);
            this.rowAnims.remove(acc);
            this.removing.remove(acc);
         }
      }

      if (accs.isEmpty()) {
         font.drawCentered(
            Lang.pick("Пока нет аккаунтов", "No accounts yet"),
            this.listX + this.listW / 2.0F,
            this.listY + this.listH / 2.0F - 4.0F,
            12.0F,
            ColorUtil.getColor(255, a * 0.15F)
         );
      }

      Scissor.disable();
      this.inputAnim.run(this.inputFocused ? 1.0 : 0.0, 0.2, Easings.QUAD_OUT, true);
      this.inputAnim.update();
      float fp = MathUtil.clamp(this.inputAnim.get(), 0.0F, 1.0F);
      RenderUtil.Render2D.rect(this.inputX, this.inputY, this.inputW, this.inputH, ColorUtil.getColor(255, a * (0.015F + 0.03F * fp)), 4.0F);
      boolean blink = this.inputFocused && System.currentTimeMillis() / 450L % 2L == 0L;
      String shown = this.inputText.isEmpty() && !this.inputFocused ? "Введите ник" : this.inputText + (blink ? "_" : "");
      font.draw(
         shown,
         this.inputX + 10.0F,
         this.inputY + 5.4F,
         7.0F,
         this.inputText.isEmpty() && !this.inputFocused ? ColorUtil.getColor(140, a) : ColorUtil.getColor(185, a)
      );
      this.gearAnim
         .run(
            !MathUtil.isHovered(this.cDbOq0(), this.durUXR4aFQ(), this.gearX, this.gearY, this.gearW, this.gearH) && !this.settingsOpen ? 0.0 : 1.0,
            0.18,
            Easings.QUAD_OUT,
            true
         );
      this.gearAnim.update();
      float gp = MathUtil.clamp(this.gearAnim.get(), 0.0F, 1.0F);
      RenderUtil.Render2D.rect(this.gearX, this.gearY, this.gearW, this.gearH, ColorUtil.getColor(255, a * (0.015F + 0.04F * gp)), 4.0F);
      Fonts.icon.draw("l", this.gearX + 6.25F, this.gearY + 6.3F, 8.0F, ColorUtil.getColor(255, a * (0.35F + 0.3F * gp)));
      this.addAnim
         .run(MathUtil.isHovered(this.cDbOq0(), this.durUXR4aFQ(), this.addX, this.addY, this.addW, this.addH) ? 1.0 : 0.0, 0.18, Easings.QUAD_OUT, true);
      this.genAnim
         .run(MathUtil.isHovered(this.cDbOq0(), this.durUXR4aFQ(), this.genX, this.genY, this.genW, this.genH) ? 1.0 : 0.0, 0.18, Easings.QUAD_OUT, true);
      this.addAnim.update();
      this.genAnim.update();
      this.MCaO8UpKF(
         this.addX, this.addY, this.addW, this.addH, Lang.pick("Добавить аккаунт", "Add account"), a, MathUtil.clamp(this.addAnim.get(), 0.0F, 1.0F), false
      );
      this.MCaO8UpKF(
         this.genX, this.genY, this.genW, this.genH, Lang.pick("Случайный аккаунт", "Random account"), a, MathUtil.clamp(this.genAnim.get(), 0.0F, 1.0F), false
      );
      Render2D.endOverlay();
      if (context != null) {
         context.getMatrices().popMatrix();
      }
   }

   public void MCaO8UpKF(float x, float y, float w, float h, String label, float a, float hp, boolean accent) {
      int bg = accent ? ColorUtil.replAlpha(ColorUtil.getClientColor(1), a * (0.18F + 0.12F * hp)) : ColorUtil.getColor(255, a * (0.015F + 0.03F * hp));
      RenderUtil.Render2D.rect(x, y, w, h, bg, 4.0F);
      int border = ColorUtil.getColor(255, 255, 255, 1.0F);
      Fonts.sf_regular.drawCentered(label, x + w / 2.0F, y + h / 2.0F - 4.75F, 7.0F, ColorUtil.getColor(175, a));
   }

   public void oBwgxx6cD(float a, Font font) {
      this.settingsAnim.run(this.settingsOpen ? 1.0 : 0.0, 0.25, Easings.SINE_OUT);
      float sp = this.settingsAnim.get();
      float sa = a * sp;
      this.sideW = 168.0F;
      this.sideH = 96.0F;
      this.sideY = this.inputY + this.inputH - this.sideH;
      float hiddenX = this.panelX + this.panelW - this.sideW + 24.0F;
      float shownX = this.panelX + this.panelW + 8.0F;
      this.sideX = hiddenX + (shownX - hiddenX) - 8.0F + 8.0F * sa;
      RenderUtil.Blur.blur(this.sideX, this.sideY, this.sideW, this.sideH, sa, 6.0F, ColorUtil.getColor(20, sa * 0.3F));
      float pad = 12.0F;
      font.draw(Lang.pick("Настройки рандома", "Random settings"), this.sideX + pad, this.sideY + 9.0F, 8.0F, ColorUtil.getColor(185, sa));
      font.draw(Lang.pick("Начальный ник", "Initial nickname"), this.sideX + pad, this.sideY + 26.0F, 6.5F, ColorUtil.getColor(185, sa));
      this.baseX = this.sideX + pad;
      this.baseY = this.sideY + 37.0F;
      this.baseW = this.sideW - pad * 2.0F;
      this.baseH = 20.0F;
      this.baseAnim.run(this.baseFocused ? 1.0 : 0.0, 0.2, Easings.QUAD_OUT, true);
      this.baseAnim.update();
      float bf = MathUtil.clamp(this.baseAnim.get(), 0.0F, 1.0F);
      RenderUtil.Render2D.rect(this.baseX, this.baseY, this.baseW, this.baseH, ColorUtil.getColor(255, sa * (0.015F + 0.02F * bf)), 5.0F);
      boolean blink = this.baseFocused && System.currentTimeMillis() / 450L % 2L == 0L;
      String shown = this.randomBase.isEmpty() && !this.baseFocused ? Lang.pick("напр. night", "e.g. night") : this.randomBase + (blink ? "_" : "");
      font.draw(
         shown,
         this.baseX + 8.0F,
         this.baseY + 6.0F,
         6.5F,
         this.randomBase.isEmpty() && !this.baseFocused ? ColorUtil.getColor(140, sa) : ColorUtil.getColor(185, sa)
      );
      font.draw(
         Lang.pick("+ 4-12 случайных символов", "+ 4-12 random chars"),
         this.sideX + pad,
         this.sideY + this.sideH - 16.0F,
         7.0F,
         ColorUtil.getColor(185, sa * 0.5F)
      );
   }

   public float cDbOq0() {
      return this.mouseX;
   }

   public float durUXR4aFQ() {
      return this.mouseY;
   }

   public boolean mouseClicked(Click click, boolean doubled) {
      float mx = (float)(click.x() / this.scaleFix);
      float my = (float)(click.y() / this.scaleFix);
      if (click.button() != 0) {
         return super.mouseClicked(click, doubled);
      } else {
         boolean inSide = this.settingsOpen && MathUtil.isHovered(mx, my, this.sideX, this.sideY, this.sideW, this.sideH);
         if (!MathUtil.isHovered(mx, my, this.panelX, this.panelY, this.panelW, this.panelH) && !inSide) {
            mc.setScreen(this.parent);
            return true;
         } else if (inSide) {
            if (MathUtil.isHovered(mx, my, this.baseX, this.baseY, this.baseW, this.baseH)) {
               this.baseFocused = true;
               this.inputFocused = false;
            } else {
               this.baseFocused = false;
            }

            return true;
         } else if (MathUtil.isHovered(mx, my, this.gearX, this.gearY, this.gearW, this.gearH)) {
            this.settingsOpen = !this.settingsOpen;
            this.baseFocused = this.settingsOpen;
            this.inputFocused = false;
            return true;
         } else if (MathUtil.isHovered(mx, my, this.inputX, this.inputY, this.inputW, this.inputH)) {
            this.inputFocused = true;
            this.baseFocused = false;
            return true;
         } else {
            this.inputFocused = false;
            if (MathUtil.isHovered(mx, my, this.addX, this.addY, this.addW, this.addH)) {
               this.SnbPY7r();
               return true;
            } else if (MathUtil.isHovered(mx, my, this.genX, this.genY, this.genW, this.genH)) {
               this.inputText = AltManager.get().randomName(this.randomBase);
               this.inputFocused = true;
               this.baseFocused = false;
               return true;
            } else {
               for (int i = 0; i < this.favRects.size(); i++) {
                  float[] r = this.favRects.get(i);
                  if (MathUtil.isHovered(mx, my, r[0], r[1], r[2], r[3])) {
                     AltManager.get().toggleFavorite(this.rowRefs.get(i));
                     return true;
                  }
               }

               for (int ix = 0; ix < this.delRects.size(); ix++) {
                  float[] r = this.delRects.get(ix);
                  if (MathUtil.isHovered(mx, my, r[0], r[1], r[2], r[3])) {
                     this.removing.add(this.rowRefs.get(ix));
                     return true;
                  }
               }

               for (int ixx = 0; ixx < this.rowRects.size(); ixx++) {
                  float[] r = this.rowRects.get(ixx);
                  if (MathUtil.isHovered(mx, my, r[0], r[1], r[2], r[3])) {
                     AltManager.get().login(this.rowRefs.get(ixx));
                     return true;
                  }
               }

               return super.mouseClicked(click, doubled);
            }
         }
      }
   }

   public void SnbPY7r() {
      Account added = AltManager.get().add(this.inputText);
      if (added != null) {
         this.inputText = "";
         this.scrollTarget = Float.MAX_VALUE;
      }
   }

   public boolean keyPressed(KeyInput input) {
      int key = input.key();
      if (!this.baseFocused) {
         if (this.inputFocused) {
            if (key == 257) {
               this.SnbPY7r();
            } else if (key == 256) {
               this.inputFocused = false;
            } else if (key == 259 && !this.inputText.isEmpty()) {
               this.inputText = this.inputText.substring(0, this.inputText.length() - 1);
            }

            return true;
         } else if (key == 256) {
            if (this.settingsOpen) {
               this.settingsOpen = false;
               return true;
            } else {
               mc.setScreen(this.parent);
               return true;
            }
         } else {
            return super.keyPressed(input);
         }
      } else {
         if (key == 257 || key == 256) {
            this.baseFocused = false;
         } else if (key == 259 && !this.randomBase.isEmpty()) {
            this.randomBase = this.randomBase.substring(0, this.randomBase.length() - 1);
         }

         return true;
      }
   }

   public boolean charTyped(CharInput input) {
      if (this.baseFocused && input.isValidChar() && this.randomBase.length() < 12) {
         String s = input.asString();

         for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isLetterOrDigit(c) || c == '_') {
               this.randomBase = this.randomBase + c;
            }
         }

         return true;
      } else if (this.inputFocused && input.isValidChar() && this.inputText.length() < 16) {
         String s = input.asString();

         for (int ix = 0; ix < s.length(); ix++) {
            char c = s.charAt(ix);
            if (Character.isLetterOrDigit(c) || c == '_') {
               this.inputText = this.inputText + c;
            }
         }

         return true;
      } else {
         return super.charTyped(input);
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      this.scrollTarget -= (float)verticalAmount * 22.0F;
      return true;
   }

   public boolean shouldPause() {
      return false;
   }

   public boolean shouldCloseOnEsc() {
      return false;
   }

   @Environment(EnvType.CLIENT)
   public static final class RowAnims {
      public final Animation hover = new Animation();
      public final Animation del = new Animation();
      public final Animation active = new Animation();
      public final Animation appear = new Animation();
      public final Animation headFade = new Animation();
      public final Animation fav = new Animation();
      public final Animation favHover = new Animation();
      public float curOff;
      public boolean hasOff;

      public RowAnims() {
         this.appear.set(0.0);
         this.headFade.set(0.0);
      }
   }
}
