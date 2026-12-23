package radatiz.arwik.manager;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import lombok.Generated;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.Window;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix3x2f;
import org.joml.Vector2f;
import radatiz.arwik.Client;
import radatiz.arwik.manager.event_impl.MousePressEvent;
import radatiz.arwik.manager.event_impl.MouseReleaseEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.manager.rotation.Component;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.settings.Setting;
import radatiz.arwik.module.api.settings.impl.DragSetting;
import radatiz.arwik.utils.animation.Animation;
import radatiz.arwik.utils.animation.Easings;
import radatiz.arwik.utils.annotation.IMinecraft;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.font.Fonts;
import radatiz.arwik.utils.taskript.Script;

@Environment(EnvType.CLIENT)
public class DragComponent extends Component implements IMinecraft {
   public DragSetting selected;
   public final Vector2f offset = new Vector2f();
   public final List<Module> modules = new CopyOnWriteArrayList<>();
   public static List<DragComponent.Line> lines = new CopyOnWriteArrayList<>();
   public final Script script = new Script();
   public static final float GRID = 8.0F;
   public static final float SNAP = 5.0F;
   public final List<Float> guidesV = new CopyOnWriteArrayList<>();
   public final List<Float> guidesH = new CopyOnWriteArrayList<>();
   public final Animation gridAnim = new Animation();
   public final Animation guideVAlpha = new Animation();
   public final Animation guideHAlpha = new Animation();
   public final Animation guideVPos = new Animation();
   public final Animation guideHPos = new Animation();

   public void post(Matrix3x2f matrices) {
      this.script.update();
      Window window = mc.getWindow();
      float targetScale = 2.0F;
      float currentScale = mc.getWindow().getScaleFactor();
      float scaleFix = targetScale / currentScale;
      int screenWidth = (int)(mc.getWindow().getScaledWidth() / scaleFix);
      int screenHeight = (int)(mc.getWindow().getScaledHeight() / scaleFix);
      boolean shouldRender = mc.currentScreen instanceof ChatScreen;
      if (!shouldRender) {
         this.selected = null;
      }

      this.T4JTrQTI();
      this.cLVfo0B();
      boolean dragging = shouldRender && this.selected != null && this.selected.active;
      this.gridAnim.update();
      this.gridAnim.run(dragging ? 1.0 : 0.0, 0.25, Easings.SINE_OUT, true);
      if (this.gridAnim.get() > 0.01F) {
         this.PuoWbkkVFTDL(screenWidth, screenHeight, this.gridAnim.get());
      }

      this.guidesV.clear();
      this.guidesH.clear();
      boolean freeMove = InputUtil.isKeyPressed(mc.getWindow(), 342) || InputUtil.isKeyPressed(mc.getWindow(), 346);
      if (this.selected != null && this.selected.active) {
         float mouseX = (float)(mc.mouse.getX() / 2.0);
         float mouseY = (float)(mc.mouse.getY() / 2.0);
         float posX = mouseX + this.offset.x;
         float posY = mouseY + this.offset.y;
         if (!this.selected.lockX) {
            this.selected.targetPosition.x = posX;
         }

         this.selected.targetPosition.y = posY;
         lines.clear();
         if (!freeMove) {
            this.qD3juu();
         }

         this.zSYX18OW8(screenWidth, screenHeight);
      }

      if (this.gridAnim.get() > 0.01F) {
         String hint = "ALT - свободное перемещение";
         Fonts.sf_bold
            .draw(
               hint,
               screenWidth / 2.0F - Fonts.sf_bold.getWidth(hint, 15.0F) / 2.0F,
               screenHeight / 2.0F + 120.0F,
               15.0F,
               ColorUtil.getColor(255, 0.3F * this.gridAnim.get())
            );
      }

      this.nbKOFQnj();
      this.WIQr8WyQ(screenWidth, screenHeight, this.gridAnim.get());
   }

   public void nbKOFQnj() {
      boolean hasV = !this.guidesV.isEmpty();
      boolean hasH = !this.guidesH.isEmpty();
      this.guideVAlpha.update();
      this.guideHAlpha.update();
      this.guideVPos.update();
      this.guideHPos.update();
      if (hasV) {
         float target = this.guidesV.get(0);
         if (this.guideVAlpha.get() <= 0.01F) {
            this.guideVPos.set(target);
         } else {
            this.guideVPos.run(target, 0.15, Easings.BACK_OUT, true);
         }
      }

      if (hasH) {
         float target = this.guidesH.get(0);
         if (this.guideHAlpha.get() <= 0.01F) {
            this.guideHPos.set(target);
         } else {
            this.guideHPos.run(target, 0.15, Easings.BACK_OUT, true);
         }
      }

      this.guideVAlpha.run(hasV ? 1.0 : 0.0, 0.2, Easings.SINE_OUT, true);
      this.guideHAlpha.run(hasH ? 1.0 : 0.0, 0.2, Easings.SINE_OUT, true);
   }

   public void PuoWbkkVFTDL(int width, int height, float alpha) {
      int color = ColorUtil.getColor(255, 255, 255, (int)(16.0F * alpha));
      int colorMajor = ColorUtil.getColor(255, 255, 255, (int)(34.0F * alpha));
      int i = 0;

      for (float x = 0.0F; x <= width; i++) {
         RenderUtil.Render2D.rect(x, 0.0F, 0.5F, height, i % 5 == 0 ? colorMajor : color);
         x += 8.0F;
      }

      i = 0;

      for (float y = 0.0F; y <= height; i++) {
         RenderUtil.Render2D.rect(0.0F, y, width, 0.5F, i % 5 == 0 ? colorMajor : color);
         y += 8.0F;
      }

      int center = ColorUtil.getColor(255, 120, 170, (int)(70.0F * alpha));
      RenderUtil.Render2D.rect(width / 2.0F, 0.0F, 0.6F, height, center);
      RenderUtil.Render2D.rect(0.0F, height / 2.0F, width, 0.6F, center);
   }

   public void WIQr8WyQ(int width, int height, float alpha) {
      if (!(alpha <= 0.01F)) {
         float aV = this.guideVAlpha.get() * alpha;
         float aH = this.guideHAlpha.get() * alpha;
         if (aV > 0.01F) {
            int color = ColorUtil.getColor(255, 120, 200, (int)(200.0F * aV));
            RenderUtil.Render2D.rect(this.guideVPos.get() - 0.3F, 0.0F, 0.6F, height, color);
         }

         if (aH > 0.01F) {
            int color = ColorUtil.getColor(255, 120, 200, (int)(200.0F * aH));
            RenderUtil.Render2D.rect(0.0F, this.guideHPos.get() - 0.3F, width, 0.6F, color);
         }
      }
   }

   public void qD3juu() {
      float sx = this.selected.targetPosition.x;
      float sy = this.selected.targetPosition.y;
      float sw = this.selected.size.x;
      float sh = this.selected.size.y;
      float[] sXs = new float[]{sx, sx + sw / 2.0F, sx + sw};
      float[] sYs = new float[]{sy, sy + sh / 2.0F, sy + sh};
      Float bestX = null;
      float bestXDist = 5.0F;
      float guideX = 0.0F;
      Float bestY = null;
      float bestYDist = 5.0F;
      float guideY = 0.0F;

      for (Module module : this.modules) {
         for (Setting<?> setting : module.getSettings()) {
            if (setting instanceof DragSetting o && o != this.selected && o.active) {
               float[] oXs = new float[]{o.position.x, o.position.x + o.size.x / 2.0F, o.position.x + o.size.x};
               float[] oYs = new float[]{o.position.y, o.position.y + o.size.y / 2.0F, o.position.y + o.size.y};

               for (float oe : oXs) {
                  for (float se : sXs) {
                     float d = Math.abs(se - oe);
                     if (d < bestXDist) {
                        bestXDist = d;
                        bestX = sx + (oe - se);
                        guideX = oe;
                     }
                  }
               }

               for (float oe : oYs) {
                  for (float sex : sYs) {
                     float d = Math.abs(sex - oe);
                     if (d < bestYDist) {
                        bestYDist = d;
                        bestY = sy + (oe - sex);
                        guideY = oe;
                     }
                  }
               }
            }
         }
      }

      if (!this.selected.lockX) {
         if (bestX != null) {
            this.selected.targetPosition.x = bestX;
            this.guidesV.add(guideX);
         } else {
            this.selected.targetPosition.x = Math.round(sx / 8.0F) * 8.0F;
         }
      }

      if (bestY != null) {
         this.selected.targetPosition.y = bestY;
         this.guidesH.add(guideY);
      } else {
         this.selected.targetPosition.y = Math.round(sy / 8.0F) * 8.0F;
      }
   }

   public void zSYX18OW8(int width, int height) {
      for (Module module : this.modules) {
         for (Setting<?> setting : module.getSettings()) {
            if (setting instanceof DragSetting drag && drag.active) {
               drag.position.x = (float)drag.animationX.getValue();
               drag.position.y = (float)drag.animationY.getValue();
               drag.position.x = Math.max(0.0F, Math.min(width - drag.size.x, drag.position.x));
               drag.position.y = Math.max(0.0F, Math.min(height - drag.size.y, drag.position.y));
               drag.targetPosition.x = Math.max(0.0F, Math.min(width - drag.size.x, drag.targetPosition.x));
               drag.targetPosition.y = Math.max(0.0F, Math.min(height - drag.size.y, drag.targetPosition.y));
            }
         }
      }
   }

   public void V55T46cfwBai(MatrixStack matrices, int color) {
      for (DragComponent.Line snap : lines) {
         switch (snap.direction) {
            case VERTICAL:
               double closest = Double.MAX_VALUE;
               float y = -this.selected.size.y;

               for (; y <= 0.0F; y += this.selected.size.y / 2.0F) {
                  if ((y != -this.selected.size.y / 2.0F || snap.center) && (y != -this.selected.size.y || snap.left) && (y != 0.0F || snap.right)) {
                     double dist = Math.abs(this.selected.targetPosition.y - (snap.position + y));
                     if (dist < snap.distance && dist < closest) {
                        closest = dist;
                        this.selected.targetPosition.y = snap.position + y;
                     }
                  }
               }
               break;
            case HORIZONTAL:
               double closestX = Double.MAX_VALUE;

               for (float x = -this.selected.size.x; x <= 0.0F; x += this.selected.size.x / 2.0F) {
                  if ((x != -this.selected.size.x / 2.0F || snap.center) && (x != -this.selected.size.x || snap.left) && (x != 0.0F || snap.right)) {
                     float dist = Math.abs(this.selected.targetPosition.x - (snap.position + x));
                     if (dist < snap.distance && dist < closestX) {
                        closestX = dist;
                        this.selected.targetPosition.x = snap.position + x;
                     }
                  }
               }
         }
      }
   }

   public void cLVfo0B() {
      this.modules.forEach(m -> m.getSettings().forEach(s -> {
         if (s instanceof DragSetting drag) {
            drag.animationX.update();
            drag.animationY.update();
            if (this.script.isFinished()) {
               drag.animationX.run(drag.targetPosition.x, 0.06, true);
               drag.animationY.run(drag.targetPosition.y, 0.06, true);
            }
         }
      }));
   }

   public void T4JTrQTI() {
      this.modules.clear();
      Client.get()
         .moduleManager()
         .values()
         .stream()
         .filter(m -> m.isEnabled() && m.getSettings().stream().anyMatch(s -> s instanceof DragSetting))
         .forEach(this.modules::add);
   }

   @EventHandler
   public void onEvent(MousePressEvent event) {
      if (event.getKey() == 0) {
         if (event.getScreen() instanceof ChatScreen) {
            for (Module module : this.modules) {
               for (Setting<?> setting : module.getSettings()) {
                  if (setting instanceof DragSetting dragSetting && dragSetting.active) {
                     Vector2f position = dragSetting.position;
                     Vector2f scale = dragSetting.size;
                     Vector2f mouse = this.getMouse((float)event.getMouseX(), (float)event.getMouseY());
                     double mouseX = mouse.x;
                     double mouseY = mouse.y;
                     if (!dragSetting.active) {
                        return;
                     }

                     if (!dragSetting.structure && isHover(mouseX, mouseY, position.x, position.y, scale.x, scale.y)) {
                        this.selected = dragSetting;
                        this.offset.set(position.x - mouseX, position.y - mouseY);
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onEvent(MouseReleaseEvent event) {
      if (this.selected != null) {
         this.script.cleanup().addTickStep(0, () -> {
            this.selected.targetPosition.set(this.selected.position);
            this.selected = null;
         }, () -> this.selected != null && this.selected.animationX.isFinished() && this.selected.animationY.isFinished());
      }
   }

   public static boolean isHover(double mouseX, double mouseY, double x, double y, double width, double height) {
      return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
   }

   public Vector2f getMouse(double mouseX, double mouseY) {
      return new Vector2f((float)(mouseX * mc.getWindow().getScaleFactor() / 2.0), (float)(mouseY * mc.getWindow().getScaleFactor() / 2.0));
   }

   @Generated
   public DragSetting getSelected() {
      return this.selected;
   }

   @Generated
   public Vector2f getOffset() {
      return this.offset;
   }

   @Generated
   public List<Module> getModules() {
      return this.modules;
   }

   @Generated
   public Script getScript() {
      return this.script;
   }

   @Generated
   public List<Float> getGuidesV() {
      return this.guidesV;
   }

   @Generated
   public List<Float> getGuidesH() {
      return this.guidesH;
   }

   @Generated
   public Animation getGridAnim() {
      return this.gridAnim;
   }

   @Generated
   public Animation getGuideVAlpha() {
      return this.guideVAlpha;
   }

   @Generated
   public Animation getGuideHAlpha() {
      return this.guideHAlpha;
   }

   @Generated
   public Animation getGuideVPos() {
      return this.guideVPos;
   }

   @Generated
   public Animation getGuideHPos() {
      return this.guideHPos;
   }

   @Environment(EnvType.CLIENT)
   public static enum Direction {
      VERTICAL,
      HORIZONTAL;
   }

   @Environment(EnvType.CLIENT)
   public static class Line {
      public float position;
      public float distance;
      public DragComponent.Direction direction;
      public boolean center;
      public boolean right;
      public boolean left;

      @Generated
      public Line(float position, float distance, DragComponent.Direction direction, boolean center, boolean right, boolean left) {
         this.position = position;
         this.distance = distance;
         this.direction = direction;
         this.center = center;
         this.right = right;
         this.left = left;
      }
   }
}
