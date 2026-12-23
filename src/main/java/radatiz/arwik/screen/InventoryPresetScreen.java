package radatiz.arwik.screen;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.joml.Matrix3x2fStack;
import radatiz.arwik.Client;
import radatiz.arwik.inventorypreset.InventoryPreset;
import radatiz.arwik.inventorypreset.InventoryPresetManager;
import radatiz.arwik.utils.animation.Easings;
import radatiz.arwik.utils.animation.satoshi.Animation;
import radatiz.arwik.utils.animation.satoshi.Direction;
import radatiz.arwik.utils.animation.satoshi.EaseInOutQuad;
import radatiz.arwik.utils.annotation.IMinecraft;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.math.MathUtil;
import radatiz.arwik.utils.render.Render2D;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.Scissor;
import radatiz.arwik.utils.render.font.Font;
import radatiz.arwik.utils.render.font.Fonts;

@Environment(EnvType.CLIENT)
public final class InventoryPresetScreen extends Screen implements IMinecraft {
   public static final float PANEL_W = 400.0F;
   public static final float PANEL_H = 250.0F;
   public static final float LEFT_W = 160.0F;
   public static final float ROW_H = 18.0F;
   public static final float ROW_GAP = 3.0F;
   public static final float CELL = 19.0F;
   public static final float TEXT = 6.5F;
   public static final float SMALL = 6.0F;
   public final Screen parent;
   public final List<InventoryPresetScreen.Row> rows = new ArrayList<>();
   public final Map<String, Animation> anims = new HashMap<>();
   public final radatiz.arwik.utils.animation.Animation openAnim = new radatiz.arwik.utils.animation.Animation();
   public String name = "";
   public boolean focused;
   public float scroll;
   public float scrollTarget;
   public float maxScroll;
   public float scaleFix = 1.0F;
   public float panelX;
   public float panelY;
   public float mouseX;
   public float mouseY;
   public InventoryPreset preview;

   public InventoryPresetScreen(Screen parent) {
      super(Text.literal("Менеджер пресетов"));
      this.parent = parent;
   }

   public InventoryPresetManager S6uuPm() {
      return Client.get().inventoryPresetManager();
   }

   public void init() {
      this.openAnim.set(0.0);
      this.openAnim.run(1.0, 0.25, Easings.SINE_OUT);
   }

   public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
   }

   public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
      float targetScale = 2.0F;
      float currentScale = mc.getWindow().getScaleFactor();
      this.scaleFix = targetScale / currentScale;
      float screenW = mc.getWindow().getScaledWidth() / this.scaleFix;
      float screenH = mc.getWindow().getScaledHeight() / this.scaleFix;
      this.mouseX = mouseX / this.scaleFix;
      this.mouseY = mouseY / this.scaleFix;
      this.openAnim.update();
      float alpha = this.openAnim.get();
      this.scroll = this.scroll + (this.scrollTarget - this.scroll) * 0.2F;
      this.panelX = screenW / 2.0F - 200.0F;
      this.panelY = screenH / 2.0F - 125.0F + (1.0F - alpha) * 30.0F;
      Render2D.beginOverlay();
      RenderUtil.Render2D.rect(0.0F, 0.0F, screenW, screenH, ColorUtil.getColor(0, 0.6F * alpha));
      RenderUtil.Render2D.glow(this.panelX, this.panelY, 400.0F, 249.5F, ColorUtil.getColor(0, 0.15F * alpha), 8.0F, 15.0F, 1.0F);
      RenderUtil.Blur.blur(this.panelX, this.panelY, 400.0F, 250.0F, alpha, 8.0F, ColorUtil.multAlpha(ColorUtil.multDark(ColorUtil.background(), 0.6F), alpha));
      RenderUtil.Render2D.outline(this.panelX, this.panelY, 400.0F, 250.0F, 0.5F, ColorUtil.replAlpha(ColorUtil.client(), alpha * 0.35F), 8.0F);
      Font font = Fonts.sf_regular;
      RenderUtil.Render2D.rect(this.panelX + 160.0F, this.panelY + 8.0F, 0.5F, 234.0F, ColorUtil.getColor(255, 0.05F * alpha), 1.0F);
      Fonts.icon.draw("P", this.panelX + 10.0F, this.panelY + 12.5F, 7.0F, ColorUtil.multAlpha(ColorUtil.client(), alpha));
      font.draw("Пресеты инвентаря", this.panelX + 22.0F, this.panelY + 11.5F, 7.0F, ColorUtil.getColor(200, alpha));
      font.draw("Предпросмотр", this.panelX + 160.0F + 12.0F, this.panelY + 11.5F, 7.0F, ColorUtil.getColor(200, alpha));
      float inputX = this.panelX + 10.0F;
      float inputW = 140.0F;
      float inputY = this.panelY + 28.0F;
      this.lvkkAfElYjK(font, inputX, inputY, inputW, alpha);
      float saveY = inputY + 16.0F + 3.0F;
      boolean saveHover = this.kICUtiDmvDB(font, "Сохранить текущий", inputX, saveY, inputW, alpha, true);
      this.rows.clear();
      List<InventoryPreset> presets = this.S6uuPm().presets();
      float listY = saveY + 16.0F + 6.0F;
      float listH = this.panelY + 250.0F - 32.0F - listY;
      this.maxScroll = Math.max(0.0F, presets.size() * 21.0F - listH);
      this.scrollTarget = MathUtil.clamp(this.scrollTarget, 0.0F, this.maxScroll);
      Scissor.enable(inputX, listY, inputW, listH, 2.0F);
      InventoryPreset hoveredPreset = null;
      float rowY = listY - this.scroll;

      for (InventoryPreset preset : presets) {
         boolean active = preset.name().equalsIgnoreCase(this.S6uuPm().activeName());
         boolean hovered = Tr35K2(this.mouseX, this.mouseY, inputX, rowY, inputW, 18.0F);
         if (hovered) {
            hoveredPreset = preset;
         }

         float hover = this.kgYEwTg1Cl1Z("row:" + preset.name(), hovered);
         Animation activeAnim = this.ZsTYCX("active:" + preset.name());
         activeAnim.setDirection(active ? Direction.FORWARDS : Direction.BACKWARDS);
         float sel = activeAnim.getOutput();
         RenderUtil.Render2D.rect(
            inputX,
            rowY,
            inputW,
            18.0F,
            ColorUtil.overCol(ColorUtil.getColor(40, 0.15F * alpha), ColorUtil.replAlpha(ColorUtil.client(), 0.25F * alpha), sel),
            5.0F
         );
         RenderUtil.Render2D.outline(inputX, rowY, inputW, 18.0F, 0.5F, ColorUtil.replAlpha(ColorUtil.client(), alpha * Math.max(hover, sel)), 5.0F);
         font.drawFadingText(
            preset.name(), inputX + 6.0F, rowY + 5.5F, inputW - 26.0F, ColorUtil.getColor(255, alpha * (0.5F + 0.5F * Math.max(hover, sel))), 6.5F
         );
         boolean deleteHover = Tr35K2(this.mouseX, this.mouseY, inputX + inputW - 18.0F, rowY, 18.0F, 18.0F);
         Fonts.icon
            .drawCentered(
               "Q", inputX + inputW - 9.0F, rowY + 7.0F, 4.0F, deleteHover ? ColorUtil.getColor(235, 70, 70, alpha) : ColorUtil.getColor(255, alpha * 0.35F)
            );
         this.rows.add(new InventoryPresetScreen.Row(preset, inputX, rowY, inputW, 18.0F));
         rowY += 21.0F;
      }

      Scissor.disable();
      boolean hasActive = this.S6uuPm().activePreset().isPresent();
      this.kICUtiDmvDB(font, hasActive ? "Отключить пресет" : "Пресет не выбран", inputX, this.panelY + 250.0F - 26.0F, inputW, alpha, false);
      InventoryPreset selected = hoveredPreset != null ? hoveredPreset : this.preview;
      if (selected == null) {
         selected = this.S6uuPm().activePreset().orElse(presets.isEmpty() ? null : presets.get(0));
      }

      this.YSClDtlfQ2(context, font, selected, alpha, mouseX, mouseY);
      Render2D.endOverlay();
   }

   public void lvkkAfElYjK(Font font, float x, float y, float w, float alpha) {
      float hover = this.kgYEwTg1Cl1Z("input", Tr35K2(this.mouseX, this.mouseY, x, y, w, 16.0F) || this.focused);
      Animation focusAnim = this.ZsTYCX("input:focus");
      focusAnim.setDirection(this.focused ? Direction.FORWARDS : Direction.BACKWARDS);
      float focus = focusAnim.getOutput();
      RenderUtil.Render2D.rect(
         x, y, w, 16.0F, ColorUtil.overCol(ColorUtil.getColor(40, 0.15F * alpha), ColorUtil.getColor(25, 0.3F * alpha), Math.max(hover, focus)), 5.0F
      );
      RenderUtil.Render2D.outline(x, y, w, 16.0F, 0.5F, ColorUtil.replAlpha(ColorUtil.client(), alpha * focus), 5.0F);
      boolean placeholder = this.name.isEmpty() && focus < 0.99F;
      if (placeholder) {
         font.draw("Название пресета", x + 6.0F, y + 4.5F + 4.0F * focus, 6.5F, ColorUtil.getColor(255, alpha * (1.0F - focus) * 0.35F));
      }

      if (!this.name.isEmpty()) {
         font.drawFadingTextReverse(this.name, x + 6.0F, y + 4.5F, w - 14.0F, ColorUtil.getColor(255, alpha * 0.85F), 6.5F);
      }

      if (focus > 0.01F && System.currentTimeMillis() / 450L % 2L == 0L) {
         RenderUtil.Render2D.rect(x + 6.5F + font.getWidth(this.name, 6.5F), y + 4.5F, 0.6F, 8.0F, ColorUtil.replAlpha(ColorUtil.client(), alpha * focus), 0.3F);
      }
   }

   public boolean kICUtiDmvDB(Font font, String label, float x, float y, float w, float alpha, boolean accent) {
      boolean hovered = Tr35K2(this.mouseX, this.mouseY, x, y, w, 16.0F);
      float hover = this.kgYEwTg1Cl1Z("btn:" + label, hovered);
      RenderUtil.Render2D.glow(x, y, w, 16.0F, ColorUtil.getColor(0, 0.06F * alpha), 5.0F, 7.0F, 1.0F);
      RenderUtil.Render2D.rect(
         x,
         y,
         w,
         16.0F,
         ColorUtil.overCol(ColorUtil.getColor(40, 0.15F * alpha), ColorUtil.replAlpha(ColorUtil.client(), (accent ? 0.3F : 0.2F) * alpha), hover),
         5.0F
      );
      RenderUtil.Render2D.outline(x, y, w, 16.0F, 0.5F, ColorUtil.replAlpha(ColorUtil.client(), alpha * (accent ? 0.4F + 0.6F * hover : hover)), 5.0F);
      font.drawCentered(label, x + w / 2.0F, y + 4.5F, 6.5F, ColorUtil.getColor(255, alpha * (0.55F + 0.45F * hover)));
      return hovered;
   }

   public void YSClDtlfQ2(DrawContext context, Font font, InventoryPreset preset, float alpha, int rawMouseX, int rawMouseY) {
      float baseX = this.panelX + 160.0F + 12.0F;
      float baseY = this.panelY + 34.0F;
      if (preset == null) {
         font.draw("Сохранённых пресетов пока нет", baseX, baseY, 6.5F, ColorUtil.getColor(255, alpha * 0.35F));
      } else {
         font.draw(preset.name(), baseX, baseY, 6.5F, ColorUtil.replAlpha(ColorUtil.client(), alpha));
         float gridX = baseX + 26.0F;
         float gridY = baseY + 24.0F;
         ItemStack hovered = ItemStack.EMPTY;
         font.draw("Броня", baseX, baseY + 14.0F, 6.0F, ColorUtil.getColor(255, alpha * 0.35F));

         for (int i = 0; i < 4; i++) {
            ItemStack stack = preset.slot(36 + i).toStack();
            if (this.Kt9zjhFpiTAR(context, stack, baseX, gridY + i * 19.0F, alpha)) {
               hovered = stack;
            }
         }

         font.draw("Оффхенд", baseX, gridY + 76.0F + 4.0F, 6.0F, ColorUtil.getColor(255, alpha * 0.35F));
         ItemStack offhand = preset.slot(40).toStack();
         if (this.Kt9zjhFpiTAR(context, offhand, baseX, gridY + 76.0F + 15.0F, alpha)) {
            hovered = offhand;
         }

         font.draw("Инвентарь", gridX, baseY + 14.0F, 6.0F, ColorUtil.getColor(255, alpha * 0.35F));

         for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
               ItemStack stack = preset.slot(9 + row * 9 + col).toStack();
               if (this.Kt9zjhFpiTAR(context, stack, gridX + col * 19.0F, gridY + row * 19.0F, alpha)) {
                  hovered = stack;
               }
            }
         }

         font.draw("Хотбар", gridX, gridY + 57.0F + 4.0F, 6.0F, ColorUtil.getColor(255, alpha * 0.35F));

         for (int colx = 0; colx < 9; colx++) {
            ItemStack stack = preset.slot(colx).toStack();
            if (this.Kt9zjhFpiTAR(context, stack, gridX + colx * 19.0F, gridY + 57.0F + 15.0F, alpha)) {
               hovered = stack;
            }
         }

         if (!hovered.isEmpty()) {
            Render2D.endOverlay();
            context.drawItemTooltip(this.textRenderer, hovered, rawMouseX, rawMouseY);
            Render2D.beginOverlay();
         }
      }
   }

   public boolean Kt9zjhFpiTAR(DrawContext context, ItemStack stack, float x, float y, float alpha) {
      boolean hovered = Tr35K2(this.mouseX, this.mouseY, x, y, 17.0F, 17.0F);
      RenderUtil.Render2D.rect(x, y, 17.0F, 17.0F, ColorUtil.getColor(40, 0.15F * alpha), 4.0F);
      if (hovered) {
         RenderUtil.Render2D.outline(x, y, 17.0F, 17.0F, 0.5F, ColorUtil.replAlpha(ColorUtil.client(), alpha), 4.0F);
      }

      if (!stack.isEmpty()) {
         Matrix3x2fStack matrices = context.getMatrices();
         matrices.pushMatrix();
         matrices.translate((x + 8.5F) * this.scaleFix, (y + 8.5F) * this.scaleFix);
         matrices.scale(this.scaleFix, this.scaleFix);
         context.drawItem(stack, -8, -8);
         context.drawStackOverlay(this.textRenderer, stack, -8, -8);
         matrices.popMatrix();
      }

      return hovered && !stack.isEmpty();
   }

   public Animation ZsTYCX(String key) {
      return this.anims.computeIfAbsent(key, k -> new EaseInOutQuad(300, 1.0));
   }

   public float kgYEwTg1Cl1Z(String key, boolean hovered) {
      Animation animation = this.ZsTYCX(key + ":hover");
      animation.setDirection(hovered ? Direction.FORWARDS : Direction.BACKWARDS);
      return animation.getOutput();
   }

   public boolean mouseClicked(Click click, boolean doubled) {
      if (click.button() != 0) {
         return super.mouseClicked(click, doubled);
      } else {
         float mx = (float)(click.x() / this.scaleFix);
         float my = (float)(click.y() / this.scaleFix);
         float inputX = this.panelX + 10.0F;
         float inputW = 140.0F;
         float inputY = this.panelY + 28.0F;
         this.focused = Tr35K2(mx, my, inputX, inputY, inputW, 16.0F);
         if (Tr35K2(mx, my, inputX, inputY + 16.0F + 3.0F, inputW, 16.0F)) {
            this.axmjPUlQnz5();
            return true;
         } else {
            for (InventoryPresetScreen.Row row : this.rows) {
               if (Tr35K2(mx, my, row.x + row.w - 18.0F, row.y, 18.0F, row.h)) {
                  this.S6uuPm().delete(row.preset);
                  if (this.preview == row.preset) {
                     this.preview = null;
                  }

                  return true;
               }

               if (Tr35K2(mx, my, row.x, row.y, row.w - 18.0F, row.h)) {
                  this.S6uuPm().activate(row.preset);
                  this.client.setScreen(this.parent);
                  return true;
               }
            }

            if (Tr35K2(mx, my, inputX, this.panelY + 250.0F - 26.0F, inputW, 16.0F) && this.S6uuPm().activePreset().isPresent()) {
               this.S6uuPm().deactivate();
               return true;
            } else {
               return true;
            }
         }
      }
   }

   public void axmjPUlQnz5() {
      InventoryPreset saved = this.S6uuPm().saveCurrent(this.name);
      if (saved != null) {
         this.preview = saved;
         this.name = "";
         this.focused = false;
      }
   }

   public boolean keyPressed(KeyInput input) {
      if (!this.focused) {
         if (input.key() == 256) {
            this.client.setScreen(this.parent);
            return true;
         } else {
            return super.keyPressed(input);
         }
      } else {
         if (input.key() == 257) {
            this.axmjPUlQnz5();
         } else if (input.key() == 259 && !this.name.isEmpty()) {
            this.name = this.name.substring(0, this.name.length() - 1);
         } else if (input.key() == 256) {
            this.focused = false;
         }

         return true;
      }
   }

   public boolean charTyped(CharInput input) {
      if (this.focused && input.isValidChar() && this.name.length() < 32) {
         this.name = this.name + input.asString();
         return true;
      } else {
         return super.charTyped(input);
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      this.scrollTarget = MathUtil.clamp((float)(this.scrollTarget - verticalAmount * 24.0), 0.0F, this.maxScroll);
      return true;
   }

   public void close() {
      this.client.setScreen(this.parent);
   }

   public boolean shouldPause() {
      return false;
   }

   public static boolean Tr35K2(float mouseX, float mouseY, float x, float y, float w, float h) {
      return MathUtil.isHovered(mouseX, mouseY, x, y, w, h);
   }

   @Environment(EnvType.CLIENT)
   public record Row(InventoryPreset preset, float x, float y, float w, float h) {
   }
}
