package radatiz.arwik.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import radatiz.arwik.Client;
import radatiz.arwik.lang.Lang;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.module.impl.render.GlassHands;
import radatiz.arwik.module.impl.render.Hands;
import radatiz.arwik.module.impl.render.SwingAnimation;
import radatiz.arwik.screen.editor.EditorButton;
import radatiz.arwik.screen.editor.EditorWidgets;
import radatiz.arwik.screen.editor.OverlayEditor;
import radatiz.arwik.screen.editor.Rect;
import radatiz.arwik.screen.editor.SettingsPanel;
import radatiz.arwik.utils.animation.Animation;
import radatiz.arwik.utils.animation.Easings;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.math.MathUtil;
import radatiz.arwik.utils.render.GlassHandsRenderer;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.font.Fonts;

@Environment(EnvType.CLIENT)
public final class HandsEditor implements OverlayEditor {
   public static final HandsEditor INSTANCE = new HandsEditor();
   public static final long BOUNDS_TTL_MS = 250L;
   public static final long AUTO_SWING_INTERVAL_MS = 500L;
   public static final ItemStack RIGHT_PREVIEW_STACK = new ItemStack(Items.NETHERITE_SWORD);
   public static final ItemStack LEFT_PREVIEW_STACK = new ItemStack(Items.TOTEM_OF_UNDYING);
   public static final float[][] HAND_SAMPLE_POINTS = new float[][]{
      {-0.55F, -0.55F, -0.35F},
      {-0.55F, -0.55F, 0.35F},
      {-0.55F, 0.55F, -0.35F},
      {-0.55F, 0.55F, 0.35F},
      {0.55F, -0.55F, -0.35F},
      {0.55F, -0.55F, 0.35F},
      {0.55F, 0.55F, -0.35F},
      {0.55F, 0.55F, 0.35F}
   };
   public final HandsEditor.HandBounds leftBounds = new HandsEditor.HandBounds();
   public final HandsEditor.HandBounds rightBounds = new HandsEditor.HandBounds();
   public final Animation visibility = new Animation();
   public final Animation leftHover = new Animation();
   public final Animation rightHover = new Animation();
   public final EditorButton saveButton = new EditorButton("Выйти и сохранить", true);
   public final EditorButton resetAllButton = new EditorButton("Сбросить обе руки", false);
   public final EditorButton resetLeftButton = new EditorButton("Сбросить левую", false);
   public final EditorButton resetRightButton = new EditorButton("Сбросить правую", false);
   public boolean active;
   public Arm hoveredArm;
   public Arm draggingArm;
   public int draggingButton = -1;
   public boolean autoSwingPreview;
   public long nextAutoSwingAt;
   public float dragStartMouseX;
   public float dragStartMouseY;
   public float dragStartValueX;
   public float dragStartValueY;
   public float screenWidth;
   public float screenHeight;
   public Rect autoSwingBounds = Rect.EMPTY;
   public final EditorWidgets widgets = new EditorWidgets();
   public final SettingsPanel swingPanel = new SettingsPanel();
   public final SettingsPanel glassPanel = new SettingsPanel();

   public static HandsEditor getInstance() {
      return INSTANCE;
   }

   @Override
   public boolean isActive() {
      return this.active;
   }

   public ItemStack previewStackFor(Arm arm) {
      return arm == Arm.RIGHT ? RIGHT_PREVIEW_STACK : LEFT_PREVIEW_STACK;
   }

   public void open() {
      if (!this.active) {
         this.active = true;
         this.hoveredArm = null;
         this.draggingArm = null;
         this.draggingButton = -1;
         this.autoSwingPreview = false;
         this.nextAutoSwingAt = 0L;
         this.swingPanel.reset();
         this.glassPanel.reset();
         this.GHEEZvfzI0Bo();
         this.leftBounds.invalidate();
         this.rightBounds.invalidate();
         this.visibility.set(0.0);
         this.visibility.run(1.0, 0.24F, Easings.EXPO_OUT);
         Hands hands = Hands.get();
         if (hands != null) {
            hands.setEditorActive(true);
         }
      }
   }

   @Override
   public void saveAndExit() {
      if (this.active) {
         if (Client.get() != null && Client.get().configManager() != null) {
            Client.get().configManager().autoSave();
         }

         this.HPKgvxOEv4();
      }
   }

   @Override
   public void closeFromMenuRemoval() {
      if (this.active) {
         if (Client.get() != null && Client.get().configManager() != null) {
            Client.get().configManager().autoSave();
         }

         this.HPKgvxOEv4();
      }
   }

   public void HPKgvxOEv4() {
      this.active = false;
      this.hoveredArm = null;
      this.draggingArm = null;
      this.draggingButton = -1;
      this.swingPanel.releaseDrag();
      this.glassPanel.releaseDrag();
      this.autoSwingPreview = false;
      this.nextAutoSwingAt = 0L;
      this.GHEEZvfzI0Bo();
      Hands hands = Hands.get();
      if (hands != null) {
         hands.setEditorActive(false);
      }

      this.rQZaptUB3ev();
   }

   public void GHEEZvfzI0Bo() {
      GlassHands glass = GlassHands.getInstance();
      if (glass != null) {
         glass.tintColor.pickerOpen = false;
      }

      this.swingPanel.closePickers();
      this.glassPanel.closePickers();
   }

   @Override
   public void render(float width, float height, float mouseX, float mouseY, float parentAlpha) {
      if (this.active) {
         this.screenWidth = width;
         this.screenHeight = height;
         this.widgets.setMouse(mouseX, mouseY);
         this.TLccOy(width, height);
         this.swingPanel.layout(SwingAnimation.get(), "Swing Animation", width - 168.0F - 16.0F, 14.0F, width, height, this.widgets);
         this.glassPanel.layout(GlassHands.getInstance(), "GlassHands", 16.0F, 14.0F, width, height, this.widgets);
         this.wdT1eiH2JYS();
         this.visibility.update();
         float alpha = this.visibility.get() * parentAlpha;
         this.hoveredArm = this.draggingArm != null ? this.draggingArm : this.knXgZagJD(mouseX, mouseY);
         this.D8J31iGAHicN(this.leftHover, this.hoveredArm == Arm.LEFT);
         this.D8J31iGAHicN(this.rightHover, this.hoveredArm == Arm.RIGHT);
         this.saveButton.update(mouseX, mouseY);
         this.resetAllButton.update(mouseX, mouseY);
         this.resetLeftButton.update(mouseX, mouseY);
         this.resetRightButton.update(mouseX, mouseY);
         RenderUtil.Render2D.rect(0.0F, 0.0F, width, height, ColorUtil.getColor(0, 0.3F * alpha));
         Client.get().render2D().flushAll();
         GlassHandsRenderer.getInstance().restoreHandsAfterOverlay();
         this.pzJlpnl(width, alpha);
         this.widgets.drawButton(this.resetLeftButton, alpha);
         this.widgets.drawButton(this.resetRightButton, alpha);
         this.widgets.drawButton(this.resetAllButton, alpha);
         this.widgets.drawButton(this.saveButton, alpha);
         this.widgets.drawToggleRow(this.autoSwingBounds, Lang.tr("Авто-взмах правой руки"), this.autoSwingPreview, "editor:autoswing", alpha);
         this.swingPanel.draw(this.widgets, alpha);
         this.glassPanel.draw(this.widgets, alpha);
      }
   }

   public void pzJlpnl(float width, float alpha) {
      Client.get().render2D().flushAll();
      Fonts.sf_regular.drawCentered(Lang.tr("Редактор рук"), width / 2.0F, 16.0F, 8.0F, ColorUtil.getColor(240, alpha));
      Fonts.sf_regular.drawCentered(Lang.tr("Наведите курсор на руку"), width / 2.0F, 29.0F, 6.0F, ColorUtil.getColor(255, alpha * 0.45F));
      Fonts.sf_regular
         .drawCentered(
            Lang.tr("ЛКМ / ПКМ + движение — переместить") + "   •   " + Lang.tr("Колесо — изменить размер"),
            width / 2.0F,
            39.0F,
            5.5F,
            ColorUtil.getColor(255, alpha * 0.3F)
         );
   }

   public void TLccOy(float width, float height) {
      float buttonH = 18.0F;
      float sideW = 100.0F;
      float saveW = 120.0F;
      float resetAllW = 112.0F;
      float bottomY = height - 30.0F;
      this.saveButton.set(width / 2.0F - saveW / 2.0F, bottomY, saveW, buttonH);
      this.resetAllButton.set(width / 2.0F - resetAllW / 2.0F, bottomY - 25.0F, resetAllW, buttonH);
      this.resetLeftButton.set(20.0F, bottomY, sideW, buttonH);
      this.resetRightButton.set(width - 20.0F - sideW, bottomY, sideW, buttonH);
      this.autoSwingBounds = new Rect(width / 2.0F - 80.0F, bottomY - 52.0F, 160.0F, 13.0F);
   }

   @Override
   public boolean mouseClicked(float mouseX, float mouseY, int button) {
      if (!this.active) {
         return false;
      } else if (button != 0 && button != 1 || !this.glassPanel.handleClick(mouseX, mouseY, button) && !this.swingPanel.handleClick(mouseX, mouseY, button)) {
         if (button == 0) {
            if (this.autoSwingBounds.contains(mouseX, mouseY)) {
               this.autoSwingPreview = !this.autoSwingPreview;
               this.nextAutoSwingAt = 0L;
               return true;
            } else {
               Hands hands = Hands.get();
               if (this.saveButton.contains(mouseX, mouseY)) {
                  this.saveButton.press();
                  this.saveAndExit();
               } else if (hands != null && this.resetAllButton.contains(mouseX, mouseY)) {
                  this.resetAllButton.press();
                  hands.resetAll();
               } else if (hands != null && this.resetLeftButton.contains(mouseX, mouseY)) {
                  this.resetLeftButton.press();
                  hands.resetLeft();
               } else if (hands != null && this.resetRightButton.contains(mouseX, mouseY)) {
                  this.resetRightButton.press();
                  hands.resetRight();
               } else {
                  Arm arm = this.oHkLxGs(mouseX, mouseY);
                  if (arm != null) {
                     this.Bg8mHFefBU(arm, mouseX, mouseY, button);
                  }
               }

               return true;
            }
         } else if (button != 1) {
            return true;
         } else if (this.bwYCML9fk(mouseX, mouseY)) {
            return true;
         } else {
            Arm arm = this.oHkLxGs(mouseX, mouseY);
            if (arm != null) {
               this.Bg8mHFefBU(arm, mouseX, mouseY, button);
            }

            return true;
         }
      } else {
         return true;
      }
   }

   @Override
   public boolean mouseDragged(float deltaX, float deltaY) {
      return this.active;
   }

   @Override
   public boolean mouseReleased(int button) {
      if (!this.active) {
         return false;
      } else {
         if (button == 0) {
            this.swingPanel.releaseDrag();
            this.glassPanel.releaseDrag();
         }

         if (button == this.draggingButton) {
            this.draggingArm = null;
            this.draggingButton = -1;
         }

         return true;
      }
   }

   @Override
   public boolean mouseScrolled(float mouseX, float mouseY, double verticalAmount) {
      if (!this.active) {
         return false;
      } else if (this.glassPanel.handleScroll(mouseX, mouseY, verticalAmount) || this.swingPanel.handleScroll(mouseX, mouseY, verticalAmount)) {
         return true;
      } else if (this.autoSwingBounds.contains(mouseX, mouseY)) {
         return true;
      } else {
         Arm arm = this.knXgZagJD(mouseX, mouseY);
         Hands hands = Hands.get();
         if (arm != null && hands != null && verticalAmount != 0.0) {
            SliderSetting scale = arm == Arm.RIGHT ? hands.rScale : hands.lScale;
            float direction = verticalAmount > 0.0 ? 1.0F : -1.0F;
            float oldScale = scale.getValue();
            float newScale = this.kbRnAlyw(oldScale + direction * scale.increment, scale);
            if (Math.abs(newScale - oldScale) < 1.0E-4F) {
               return true;
            } else {
               Rect rendered = this.VKBnML(arm).freshRect();
               Rect anchor = rendered != null ? rendered : this.wxoiUpKccdP6(arm);
               float ratio = newScale / oldScale;
               float shiftX = (1.0F - ratio) * (mouseX - anchor.centerX());
               float shiftY = (1.0F - ratio) * (mouseY - anchor.centerY());
               SliderSetting xSetting = arm == Arm.RIGHT ? hands.rx : hands.lx;
               SliderSetting ySetting = arm == Arm.RIGHT ? hands.ry : hands.ly;
               float pixelsPerUnit = this.xrGokiHNDU();
               xSetting.set(MathHelper.clamp(xSetting.getValue() + shiftX / pixelsPerUnit, xSetting.min, xSetting.max));
               ySetting.set(MathHelper.clamp(ySetting.getValue() - shiftY / pixelsPerUnit, ySetting.min, ySetting.max));
               scale.set(newScale);
               return true;
            }
         } else {
            return true;
         }
      }
   }

   @Override
   public void rawMouseButton(float mouseX, float mouseY, int button, boolean pressed) {
      if (this.active) {
         if (button == 0 || button == 1) {
            if (!pressed) {
               if (button == 0) {
                  this.swingPanel.releaseDrag();
                  this.glassPanel.releaseDrag();
               }

               if (button == this.draggingButton) {
                  this.draggingArm = null;
                  this.draggingButton = -1;
               }
            } else if (!this.bwYCML9fk(mouseX, mouseY)) {
               Arm arm = this.oHkLxGs(mouseX, mouseY);
               if (arm != null) {
                  this.Bg8mHFefBU(arm, mouseX, mouseY, button);
               }
            }
         }
      }
   }

   @Override
   public void rawMouseMoved(float mouseX, float mouseY) {
      if (!this.glassPanel.rawMouseMoved(mouseX, mouseY)) {
         if (!this.swingPanel.rawMouseMoved(mouseX, mouseY)) {
            this.MwgQ5tfs0o(mouseX, mouseY);
         }
      }
   }

   public void Bg8mHFefBU(Arm arm, float mouseX, float mouseY, int button) {
      Hands hands = Hands.get();
      if (hands != null) {
         this.draggingArm = arm;
         this.draggingButton = button;
         this.dragStartMouseX = mouseX;
         this.dragStartMouseY = mouseY;
         this.dragStartValueX = arm == Arm.RIGHT ? hands.rx.getValue() : hands.lx.getValue();
         this.dragStartValueY = arm == Arm.RIGHT ? hands.ry.getValue() : hands.ly.getValue();
      }
   }

   public void MwgQ5tfs0o(float mouseX, float mouseY) {
      if (this.active && this.draggingArm != null) {
         Hands hands = Hands.get();
         if (hands != null) {
            float sensitivity = 1.0F / this.xrGokiHNDU();
            float valueX = this.dragStartValueX + (mouseX - this.dragStartMouseX) * sensitivity;
            float valueY = this.dragStartValueY - (mouseY - this.dragStartMouseY) * sensitivity;
            SliderSetting xSetting = this.draggingArm == Arm.RIGHT ? hands.rx : hands.lx;
            SliderSetting ySetting = this.draggingArm == Arm.RIGHT ? hands.ry : hands.ly;
            xSetting.set(MathHelper.clamp(valueX, xSetting.min, xSetting.max));
            ySetting.set(MathHelper.clamp(valueY, ySetting.min, ySetting.max));
         }
      }
   }

   public Arm oHkLxGs(float mouseX, float mouseY) {
      Arm arm = this.knXgZagJD(mouseX, mouseY);
      if (arm == null && mouseY >= this.screenHeight * 0.32F) {
         arm = mouseX < this.screenWidth / 2.0F ? Arm.LEFT : Arm.RIGHT;
      }

      return arm;
   }

   public float kbRnAlyw(float value, SliderSetting setting) {
      return MathHelper.clamp(MathUtil.round(value, setting.increment), setting.min, setting.max);
   }

   public boolean isAutoSwingPreview() {
      return this.active && this.autoSwingPreview;
   }

   public void wdT1eiH2JYS() {
      if (this.autoSwingPreview) {
         MinecraftClient client = MinecraftClient.getInstance();
         if (client != null && client.player != null && !client.player.handSwinging) {
            long now = System.currentTimeMillis();
            if (now >= this.nextAutoSwingAt) {
               Hand rightHand = client.player.getMainArm() == Arm.RIGHT ? Hand.MAIN_HAND : Hand.OFF_HAND;
               client.player.swingHand(rightHand, false);
               this.nextAutoSwingAt = now + 500L;
            }
         }
      }
   }

   public Arm knXgZagJD(float mouseX, float mouseY) {
      if (!this.bwYCML9fk(mouseX, mouseY) && !(this.screenWidth <= 0.0F) && !(this.screenHeight <= 0.0F)) {
         Rect left = this.wxoiUpKccdP6(Arm.LEFT);
         Rect right = this.wxoiUpKccdP6(Arm.RIGHT);
         boolean overLeft = left.contains(mouseX, mouseY);
         boolean overRight = right.contains(mouseX, mouseY);
         if (overLeft && overRight) {
            float leftDistance = left.distanceSquaredToCenter(mouseX, mouseY);
            float rightDistance = right.distanceSquaredToCenter(mouseX, mouseY);
            return leftDistance <= rightDistance ? Arm.LEFT : Arm.RIGHT;
         } else if (overLeft) {
            return Arm.LEFT;
         } else if (overRight) {
            return Arm.RIGHT;
         } else if (mouseY >= this.screenHeight * 0.32F) {
            return mouseX < this.screenWidth / 2.0F ? Arm.LEFT : Arm.RIGHT;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public Rect wxoiUpKccdP6(Arm arm) {
      Hands hands = Hands.get();
      float valueX = 0.0F;
      float valueY = 0.0F;
      float scale = 1.0F;
      if (hands != null) {
         valueX = arm == Arm.RIGHT ? hands.rx.getValue() : hands.lx.getValue();
         valueY = arm == Arm.RIGHT ? hands.ry.getValue() : hands.ly.getValue();
         scale = arm == Arm.RIGHT ? hands.rScale.getValue() : hands.lScale.getValue();
      }

      float pixelsPerUnit = this.xrGokiHNDU();
      float baseX = this.screenWidth * (arm == Arm.LEFT ? 0.16F : 0.84F);
      float baseY = this.screenHeight * 0.78F;
      float baseSize = MathHelper.clamp(Math.min(this.screenWidth, this.screenHeight) * 0.38F, 150.0F, 240.0F);
      float size = MathHelper.clamp(baseSize * (0.88F + scale * 0.12F), 145.0F, 275.0F);
      float centerX = baseX + valueX * pixelsPerUnit;
      float centerY = baseY - valueY * pixelsPerUnit;
      centerX = MathHelper.clamp(centerX, size / 2.0F + 8.0F, this.screenWidth - size / 2.0F - 8.0F);
      centerY = MathHelper.clamp(centerY, size / 2.0F + 52.0F, this.screenHeight - size / 2.0F - 54.0F);
      return new Rect(centerX - size / 2.0F, centerY - size / 2.0F, size, size);
   }

   public float xrGokiHNDU() {
      return Math.max(1.0F, this.screenHeight / 1.05F);
   }

   public boolean bwYCML9fk(float mouseX, float mouseY) {
      return this.saveButton.contains(mouseX, mouseY)
         || this.resetAllButton.contains(mouseX, mouseY)
         || this.resetLeftButton.contains(mouseX, mouseY)
         || this.resetRightButton.contains(mouseX, mouseY)
         || this.autoSwingBounds.contains(mouseX, mouseY)
         || this.swingPanel.bounds().contains(mouseX, mouseY)
         || this.glassPanel.bounds().contains(mouseX, mouseY);
   }

   public void D8J31iGAHicN(Animation animation, boolean hovered) {
      animation.update();
      animation.run(hovered ? 1.0 : 0.0, 0.18F, Easings.QUAD_OUT, true);
   }

   public void updateHandBounds(Arm arm, MatrixStack matrices) {
      if (this.active && matrices != null) {
         MinecraftClient client = MinecraftClient.getInstance();
         if (client != null && client.gameRenderer != null && client.getWindow() != null) {
            Matrix4f position = new Matrix4f(matrices.peek().getPositionMatrix());
            Matrix4f modelView = new Matrix4f(RenderSystem.getModelViewMatrix());
            Matrix4f projection = client.gameRenderer.getBasicProjectionMatrix(70.0F);
            float width = client.getWindow().getFramebufferWidth() / 2.0F;
            float height = client.getWindow().getFramebufferHeight() / 2.0F;
            float minX = Float.POSITIVE_INFINITY;
            float minY = Float.POSITIVE_INFINITY;
            float maxX = Float.NEGATIVE_INFINITY;
            float maxY = Float.NEGATIVE_INFINITY;
            int projected = 0;
            Vector4f point = new Vector4f();

            for (float[] sample : HAND_SAMPLE_POINTS) {
               point.set(sample[0], sample[1], sample[2], 1.0F);
               point.mul(position);
               point.mul(modelView);
               point.mul(projection);
               if (!(point.w() <= 0.001F) && Float.isFinite(point.w())) {
                  float ndcX = point.x() / point.w();
                  float ndcY = point.y() / point.w();
                  if (Float.isFinite(ndcX) && Float.isFinite(ndcY)) {
                     float sx = (ndcX * 0.5F + 0.5F) * width;
                     float sy = (0.5F - ndcY * 0.5F) * height;
                     minX = Math.min(minX, sx);
                     minY = Math.min(minY, sy);
                     maxX = Math.max(maxX, sx);
                     maxY = Math.max(maxY, sy);
                     projected++;
                  }
               }
            }

            if (projected >= 2) {
               float centerX = (minX + maxX) / 2.0F;
               float centerY = (minY + maxY) / 2.0F;
               float boundsWidth = MathHelper.clamp(maxX - minX + 34.0F, 76.0F, 260.0F);
               float boundsHeight = MathHelper.clamp(maxY - minY + 42.0F, 90.0F, 280.0F);
               if (Float.isFinite(centerX) && Float.isFinite(centerY)) {
                  this.VKBnML(arm).set(centerX, centerY, boundsWidth, boundsHeight);
               }
            }
         }
      }
   }

   public void captureBeforeHands() {
      if (this.active) {
         GlassHandsRenderer renderer = GlassHandsRenderer.getInstance();
         renderer.setKeepHandsResult(true);
         GlassHands glassHands = GlassHands.getInstance();
         if (glassHands != null && glassHands.isEnabled()) {
            renderer.setEnabled(true);
            glassHands.applyRendererSettings();
         } else {
            this.Y5IAc3m(renderer);
         }

         renderer.captureSceneBeforeHands();
      }
   }

   public void captureAfterHands() {
      if (this.active) {
         GlassHandsRenderer renderer = GlassHandsRenderer.getInstance();
         renderer.captureSceneAfterHands();
         renderer.renderGlassEffect();
      }
   }

   public void Y5IAc3m(GlassHandsRenderer renderer) {
      renderer.setEnabled(true);
      renderer.setBlurEnabled(false);
      renderer.setSaturation(1.0F);
      renderer.setReflect(false);
      renderer.setTintColor(0);
      renderer.setTintIntensity(0.0F);
      renderer.setIceIntensity(0.0F);
      renderer.setSmokeAmount(0.0F);
      renderer.setOutlineEnabled(true);
      renderer.setOutlineGlowStrength(this.hoveredArm == null ? 12.0F : 20.0F);
      renderer.setOutlineWidth(1);
      renderer.setOutlineGlowMode(2);
      renderer.setOutlineFillColor(0);
      renderer.setOutlineColor(ColorUtil.getClientColor1(1));
      renderer.setShimmerEnabled(true);
      renderer.setShimmerWidth(0.045F);
      renderer.setShimmerPeriodSec(2.8F);
   }

   public void rQZaptUB3ev() {
      GlassHandsRenderer renderer = GlassHandsRenderer.getInstance();
      renderer.setKeepHandsResult(false);
      GlassHands glassHands = GlassHands.getInstance();
      if (glassHands != null && glassHands.isEnabled()) {
         renderer.setEnabled(true);
         glassHands.applyRendererSettings();
      } else {
         renderer.setEnabled(false);
      }
   }

   public HandsEditor.HandBounds VKBnML(Arm arm) {
      return arm == Arm.RIGHT ? this.rightBounds : this.leftBounds;
   }

   @Environment(EnvType.CLIENT)
   public static final class HandBounds {
      public float centerX;
      public float centerY;
      public float width;
      public float height;
      public long updatedAt;

      public void set(float centerX, float centerY, float width, float height) {
         this.centerX = centerX;
         this.centerY = centerY;
         this.width = width;
         this.height = height;
         this.updatedAt = System.currentTimeMillis();
      }

      public void invalidate() {
         this.updatedAt = 0L;
      }

      public Rect freshRect() {
         boolean fresh = this.updatedAt > 0L && System.currentTimeMillis() - this.updatedAt <= 250L;
         return fresh ? new Rect(this.centerX - this.width / 2.0F, this.centerY - this.height / 2.0F, this.width, this.height) : null;
      }
   }
}
