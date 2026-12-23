package radatiz.arwik.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.Client;
import radatiz.arwik.lang.Lang;
import radatiz.arwik.module.api.settings.impl.PixelGridSetting;
import radatiz.arwik.module.impl.render.CrossHair;
import radatiz.arwik.screen.editor.EditorButton;
import radatiz.arwik.screen.editor.EditorWidgets;
import radatiz.arwik.screen.editor.OverlayEditor;
import radatiz.arwik.screen.editor.Rect;
import radatiz.arwik.screen.editor.SettingsPanel;
import radatiz.arwik.utils.animation.Animation;
import radatiz.arwik.utils.animation.Easings;
import radatiz.arwik.utils.annotation.IMinecraft;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.math.MathUtil;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.font.Fonts;

@Environment(EnvType.CLIENT)
public final class CrosshairEditor implements OverlayEditor, IMinecraft {
   public static final CrosshairEditor INSTANCE = new CrosshairEditor();
   public final EditorWidgets widgets = new EditorWidgets();
   public final SettingsPanel panel = new SettingsPanel();
   public final EditorButton saveButton = new EditorButton("Выйти и сохранить", true);
   public final EditorButton clearButton = new EditorButton("Очистить", false);
   public final EditorButton resetButton = new EditorButton("Сбросить", false);
   public final Animation visibility = new Animation();
   public boolean active;
   public boolean mirrorX = true;
   public boolean mirrorY = true;
   public int paintMode = -1;
   public float canvasX;
   public float canvasY;
   public float canvasSize;
   public float cell;
   public Rect mirrorXBounds = Rect.EMPTY;
   public Rect mirrorYBounds = Rect.EMPTY;

   public static CrosshairEditor getInstance() {
      return INSTANCE;
   }

   @Override
   public boolean isActive() {
      return this.active;
   }

   public void open() {
      if (!this.active) {
         this.active = true;
         this.paintMode = -1;
         this.panel.reset();
         this.panel.unplace();
         this.visibility.set(0.0);
         this.visibility.run(1.0, 0.24F, Easings.EXPO_OUT);
      }
   }

   @Override
   public void saveAndExit() {
      if (this.active) {
         if (Client.get() != null && Client.get().configManager() != null) {
            Client.get().configManager().autoSave();
         }

         this.jxnwJMGj2();
      }
   }

   @Override
   public void closeFromMenuRemoval() {
      this.saveAndExit();
   }

   public void jxnwJMGj2() {
      this.active = false;
      this.paintMode = -1;
      this.panel.releaseDrag();
      this.panel.closePickers();
   }

   @Override
   public void render(float width, float height, float mouseX, float mouseY, float parentAlpha) {
      if (this.active) {
         CrossHair module = CrossHair.getInstance();
         if (module != null && module.isDrawing()) {
            this.widgets.setMouse(mouseX, mouseY);
            this.WIiiiOp8NqiM(width, height);
            this.saveButton.update(mouseX, mouseY);
            this.clearButton.update(mouseX, mouseY);
            this.resetButton.update(mouseX, mouseY);
            this.panel.layout(module, "Cross Hair", width - 168.0F - 16.0F, 14.0F, width, height, this.widgets);
            this.visibility.update();
            float alpha = this.visibility.get() * parentAlpha;
            RenderUtil.Render2D.rect(0.0F, 0.0F, width, height, ColorUtil.getColor(0, 0.55F * alpha));
            Client.get().render2D().flushAll();
            Fonts.sf_regular.drawCentered(Lang.tr("Редактор прицела"), width / 2.0F, 16.0F, 8.0F, ColorUtil.getColor(240, alpha));
            Fonts.sf_regular
               .drawCentered(
                  Lang.tr("ЛКМ — рисовать") + "   •   " + Lang.tr("ПКМ — стирать") + "   •   " + Lang.tr("Esc — выйти"),
                  width / 2.0F,
                  29.0F,
                  6.0F,
                  ColorUtil.getColor(255, alpha * 0.45F)
               );
            this.hOx4TRmE(module.grid, alpha);
            this.widgets.drawToggleRow(this.mirrorXBounds, Lang.tr("Зеркало по X"), this.mirrorX, "crosshair:mirrorx", alpha);
            this.widgets.drawToggleRow(this.mirrorYBounds, Lang.tr("Зеркало по Y"), this.mirrorY, "crosshair:mirrory", alpha);
            this.widgets.drawButton(this.clearButton, alpha);
            this.widgets.drawButton(this.resetButton, alpha);
            this.widgets.drawButton(this.saveButton, alpha);
            this.panel.draw(this.widgets, alpha);
         } else {
            this.saveAndExit();
         }
      }
   }

   public void WIiiiOp8NqiM(float width, float height) {
      float areaW = Math.max(200.0F, width - 168.0F - 40.0F);
      this.canvasSize = MathUtil.clamp(Math.min(areaW * 0.75F, height - 150.0F), 110.0F, 340.0F);
      this.canvasX = areaW / 2.0F - this.canvasSize / 2.0F;
      this.canvasY = 50.0F;
      this.cell = this.canvasSize / 21.0F;
      float toggleY = this.canvasY + this.canvasSize + 8.0F;
      float half = this.canvasSize / 2.0F - 3.0F;
      this.mirrorXBounds = new Rect(this.canvasX, toggleY, half, 13.0F);
      this.mirrorYBounds = new Rect(this.canvasX + this.canvasSize / 2.0F + 3.0F, toggleY, half, 13.0F);
      float buttonH = 18.0F;
      float saveW = 120.0F;
      float sideW = 88.0F;
      float bottomY = height - 30.0F;
      this.saveButton.set(this.canvasX + this.canvasSize / 2.0F - saveW / 2.0F, bottomY, saveW, buttonH);
      this.clearButton.set(this.canvasX + this.canvasSize / 2.0F - sideW - 4.0F, bottomY - 24.0F, sideW, buttonH);
      this.resetButton.set(this.canvasX + this.canvasSize / 2.0F + 4.0F, bottomY - 24.0F, sideW, buttonH);
   }

   public void hOx4TRmE(PixelGridSetting grid, float alpha) {
      RenderUtil.Render2D.glow(this.canvasX, this.canvasY, this.canvasSize, this.canvasSize, ColorUtil.getColor(0, 0.2F * alpha), 4.0F, 12.0F, 1.0F);
      RenderUtil.Render2D.rect(this.canvasX, this.canvasY, this.canvasSize, this.canvasSize, ColorUtil.getColor(18, 0.85F * alpha), 4.0F);
      int c = grid.center();
      int fill = ColorUtil.replAlpha(ColorUtil.client(), alpha);
      int gridLine = ColorUtil.getColor(255, 0.07F * alpha);
      int axisLine = ColorUtil.getColor(255, 0.18F * alpha);

      for (int i = 1; i < 21; i++) {
         float offset = i * this.cell;
         boolean axis = i == c || i == c + 1;
         int line = axis ? axisLine : gridLine;
         RenderUtil.Render2D.rect(this.canvasX + offset, this.canvasY, 0.5F, this.canvasSize, line);
         RenderUtil.Render2D.rect(this.canvasX, this.canvasY + offset, this.canvasSize, 0.5F, line);
      }

      for (int gy = 0; gy < 21; gy++) {
         for (int gx = 0; gx < 21; gx++) {
            if (grid.get(gx, gy)) {
               int pixelFill = CrossHair.getInstance() != null
                  ? CrossHair.getInstance().resolvePixelColor(gx, gy, alpha)
                  : ColorUtil.replAlpha(ColorUtil.client(), alpha);
               RenderUtil.Render2D.rect(
                  this.canvasX + gx * this.cell + 0.5F, this.canvasY + gy * this.cell + 0.5F, this.cell - 1.0F, this.cell - 1.0F, pixelFill, 1.0F
               );
            }
         }
      }

      int hx = this.NcSB9qey(this.widgets.mouseX(), this.canvasX);
      int hy = this.NcSB9qey(this.widgets.mouseY(), this.canvasY);
      if (grid.inBounds(hx, hy)) {
         int hover = CrossHair.getInstance() != null
            ? CrossHair.getInstance().resolvePixelColor(hx, hy, alpha * 0.4F)
            : ColorUtil.replAlpha(ColorUtil.client(), alpha * 0.35F);

         for (int[] point : this.VuSdRqlQtz(hx, hy)) {
            RenderUtil.Render2D.rect(
               this.canvasX + point[0] * this.cell + 0.5F, this.canvasY + point[1] * this.cell + 0.5F, this.cell - 1.0F, this.cell - 1.0F, hover, 1.0F
            );
         }
      }

      RenderUtil.Render2D.outline(
         this.canvasX, this.canvasY, this.canvasSize, this.canvasSize, 0.5F, ColorUtil.replAlpha(ColorUtil.client(), alpha * 0.35F), 4.0F
      );
   }

   public int NcSB9qey(float mouse, float origin) {
      return this.cell <= 0.0F ? -1 : (int)Math.floor((mouse - origin) / this.cell);
   }

   public boolean YHh8nwpcA(float mouseX, float mouseY) {
      return mouseX >= this.canvasX && mouseY >= this.canvasY && mouseX < this.canvasX + this.canvasSize && mouseY < this.canvasY + this.canvasSize;
   }

   public int[][] VuSdRqlQtz(int gx, int gy) {
      int last = 20;
      if (this.mirrorX && this.mirrorY) {
         return new int[][]{{gx, gy}, {last - gx, gy}, {gx, last - gy}, {last - gx, last - gy}};
      } else if (this.mirrorX) {
         return new int[][]{{gx, gy}, {last - gx, gy}};
      } else {
         return this.mirrorY ? new int[][]{{gx, gy}, {gx, last - gy}} : new int[][]{{gx, gy}};
      }
   }

   public void Ext15zw(float mouseX, float mouseY) {
      if (this.paintMode >= 0 && this.YHh8nwpcA(mouseX, mouseY)) {
         CrossHair module = CrossHair.getInstance();
         if (module != null) {
            int gx = this.NcSB9qey(mouseX, this.canvasX);
            int gy = this.NcSB9qey(mouseY, this.canvasY);
            if (module.grid.inBounds(gx, gy)) {
               for (int[] point : this.VuSdRqlQtz(gx, gy)) {
                  module.grid.put(point[0], point[1], this.paintMode == 1);
               }
            }
         }
      }
   }

   @Override
   public boolean mouseClicked(float mouseX, float mouseY, int button) {
      if (!this.active) {
         return false;
      } else if ((button == 0 || button == 1) && this.panel.handleClick(mouseX, mouseY, button)) {
         return true;
      } else if (this.YHh8nwpcA(mouseX, mouseY)) {
         this.paintMode = button == 1 ? 0 : 1;
         this.Ext15zw(mouseX, mouseY);
         return true;
      } else if (button != 0) {
         return true;
      } else {
         CrossHair module = CrossHair.getInstance();
         if (this.mirrorXBounds.contains(mouseX, mouseY)) {
            this.mirrorX = !this.mirrorX;
         } else if (this.mirrorYBounds.contains(mouseX, mouseY)) {
            this.mirrorY = !this.mirrorY;
         } else if (this.saveButton.contains(mouseX, mouseY)) {
            this.saveButton.press();
            this.saveAndExit();
         } else if (module != null && this.clearButton.contains(mouseX, mouseY)) {
            this.clearButton.press();
            module.grid.clear();
         } else if (module != null && this.resetButton.contains(mouseX, mouseY)) {
            this.resetButton.press();
            module.grid.reset();
         }

         return true;
      }
   }

   @Override
   public boolean mouseReleased(int button) {
      if (!this.active) {
         return false;
      } else {
         this.paintMode = -1;
         if (button == 0) {
            this.panel.releaseDrag();
         }

         return true;
      }
   }

   @Override
   public boolean mouseScrolled(float mouseX, float mouseY, double verticalAmount) {
      if (!this.active) {
         return false;
      } else {
         this.panel.handleScroll(mouseX, mouseY, verticalAmount);
         return true;
      }
   }

   @Override
   public void rawMouseButton(float mouseX, float mouseY, int button, boolean pressed) {
      if (this.active) {
         if (!pressed) {
            this.paintMode = -1;
            if (button == 0) {
               this.panel.releaseDrag();
            }
         } else {
            if (this.YHh8nwpcA(mouseX, mouseY)) {
               this.paintMode = button == 1 ? 0 : 1;
               this.Ext15zw(mouseX, mouseY);
            }
         }
      }
   }

   @Override
   public void rawMouseMoved(float mouseX, float mouseY) {
      if (this.active) {
         if (!this.panel.rawMouseMoved(mouseX, mouseY)) {
            this.Ext15zw(mouseX, mouseY);
         }
      }
   }
}
