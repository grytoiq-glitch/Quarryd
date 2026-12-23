package radatiz.arwik.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix3x2fStack;
import radatiz.arwik.utils.animation.Easings;
import radatiz.arwik.utils.animation.satoshi.Animation;
import radatiz.arwik.utils.animation.satoshi.Direction;
import radatiz.arwik.utils.animation.satoshi.EaseInOutQuad;
import radatiz.arwik.utils.annotation.IMinecraft;
import radatiz.arwik.utils.render.ItemRender;
import radatiz.arwik.utils.render.font.Fonts;

@Environment(EnvType.CLIENT)
public class TripleWheelScreen extends Screen {
   public final AutoSwap module;
   public float OUTER_R = 100.0F;
   public float INNER_R = 60.0F;
   public float MID_R = (this.OUTER_R + this.INNER_R) / 2.0F;
   public double GAP = Math.toRadians(1.0);
   public double STEP = Math.toRadians(0.5);
   public static final double[] CENTERS = new double[]{-Math.PI / 2, Math.PI / 6, Math.PI * 5.0 / 6.0};
   public static Animation alpha = new EaseInOutQuad(250, 1.0);
   public float scaleFix = 1.0F;
   public boolean exit = false;
   public int hoveredSlot = -1;
   public long openTime;
   public boolean selectionAnimating;
   public boolean closingAfterSelection;
   public int selectionSlot = -1;
   public Runnable selectionAction;
   public Runnable closeAction;
   public final radatiz.arwik.utils.animation.Animation selectionAnimation = new radatiz.arwik.utils.animation.Animation();
   public final float[] hoverProgress = new float[3];
   public final float[] pressProgress = new float[3];

   public TripleWheelScreen(AutoSwap module) {
      super(Text.literal("Auto Swap"));
      this.module = module;
   }

   public void init() {
      this.exit = false;
      this.openTime = System.currentTimeMillis();
      this.selectionAnimating = false;
      this.closingAfterSelection = false;
      this.selectionSlot = -1;
      this.selectionAction = null;
      this.closeAction = null;
      this.selectionAnimation.set(0.0);

      for (int i = 0; i < 3; i++) {
         this.hoverProgress[i] = 0.0F;
         this.pressProgress[i] = 0.0F;
      }

      alpha.setDuration(300);
      alpha.reset();
      alpha.setDirection(Direction.FORWARDS);
   }

   public float kMqb0LA1Z() {
      return this.width / 2.0F;
   }

   public float pgLmDk() {
      return this.height / 2.0F;
   }

   public int getHoveredSlot() {
      return this.hoveredSlot;
   }

   public boolean isSelectionAnimating() {
      return this.selectionAnimating || this.closingAfterSelection || this.exit;
   }

   public void startSelectionAnimation(int slot, Runnable action) {
      if (!this.selectionAnimating && !this.closingAfterSelection && !this.exit) {
         this.selectionAnimating = true;
         this.selectionSlot = slot;
         this.selectionAction = action;
         this.closeAction = action;
         this.selectionAnimation.set(0.0);
         this.selectionAnimation.run(1.0, 0.55, Easings.SINE_OUT);
      }
   }

   public void startCloseAnimation(Runnable action) {
      if (!this.closingAfterSelection && !this.exit) {
         this.closeAction = action;
         this.closingAfterSelection = true;
         alpha.setDuration(700);
         alpha.setDirection(Direction.BACKWARDS);
      }
   }

   public int KOsjKUWHv(double angle) {
      double half = (Math.PI / 3) - this.GAP;

      for (int i = 0; i < 3; i++) {
         double diff = angle - CENTERS[i];

         while (diff > Math.PI) {
            diff -= Math.PI * 2;
         }

         while (diff < -Math.PI) {
            diff += Math.PI * 2;
         }

         if (Math.abs(diff) <= half) {
            return i;
         }
      }

      return -1;
   }

   public int sv7aBgaw(double mx, double my) {
      double dx = mx - this.kMqb0LA1Z();
      double dy = my - this.pgLmDk();
      return Math.hypot(dx, dy) < 12.0F * this.scaleFix ? -1 : this.KOsjKUWHv(Math.atan2(dy, dx));
   }

   public boolean g0RHipQdm(int i) {
      if (IMinecraft.mc.player == null) {
         return false;
      } else {
         ItemStack cfg = this.module.tripleSlotItems[i];
         if (cfg != null && !cfg.isEmpty()) {
            ItemStack offhand = IMinecraft.mc.player.getOffHandStack();
            return !offhand.isEmpty() && offhand.getItem() == cfg.getItem();
         } else {
            return false;
         }
      }
   }

   public static int SFEQvnte2cPD(int r, int g, int b, float a) {
      return Math.round(KDqmviEzBhV(a, 0.0F, 1.0F) * 255.0F) << 24 | r << 16 | g << 8 | b;
   }

   public static float KDqmviEzBhV(float value, float min, float max) {
      return Math.max(min, Math.min(max, value));
   }

   public static float ZHoIVjYz(float value) {
      value = KDqmviEzBhV(value, 0.0F, 1.0F);
      return 1.0F - (float)Math.pow(1.0F - value, 3.0);
   }

   public float dOWrtm8FZ7hZ(int slot) {
      if (!this.module.isTripleAnimationsEnabled()) {
         return 1.0F;
      } else {
         float part = (float)(System.currentTimeMillis() - this.openTime - slot * 85L) / 520.0F;
         return ZHoIVjYz(part);
      }
   }

   public static float gtDSWLC7K(float value, float target, float speed) {
      return Math.abs(value - target) < 0.001F ? target : value + (target - value) * speed;
   }

   public void qcYVmsGh(DrawContext ctx, float cx, float cy, float innerR, float outerR, double startAngle, double endAngle, int color) {
      Matrix3x2fStack ms = ctx.getMatrices();
      double range = endAngle - startAngle;
      int steps = Math.max(1, (int)Math.ceil(range / this.STEP));
      double actualStep = range / steps;
      int hw = Math.max(1, (int)(outerR * Math.sin(actualStep / 2.0) + 1.5));

      for (int i = 0; i < steps; i++) {
         double mid = startAngle + (i + 0.5) * actualStep;
         ms.pushMatrix();
         ms.translate(cx, cy);
         ms.rotate((float)mid);
         ctx.fill((int)innerR, -hw, (int)outerR + 1, hw + 1, color);
         ms.popMatrix();
      }
   }

   public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
      this.scaleFix = 2.0F / IMinecraft.mc.getWindow().getScaleFactor();
      this.hoveredSlot = this.sv7aBgaw(mouseX, mouseY);
      if ((this.exit || this.closingAfterSelection) && alpha.isDone()) {
         Runnable action = this.closeAction;
         this.closeAction = null;
         this.exit = false;
         this.closingAfterSelection = false;
         IMinecraft.mc.setScreen(null);
         if (action != null) {
            action.run();
         }
      } else {
         float a = alpha.getOutput();
         float cx = this.kMqb0LA1Z();
         float cy = this.pgLmDk();
         boolean animations = this.module.isTripleAnimationsEnabled();
         if (this.selectionAnimating) {
            this.selectionAnimation.update();
            if (this.selectionAnimation.isFinished()) {
               this.selectionAnimating = false;
               this.selectionAction = null;
               this.closingAfterSelection = true;
               alpha.setDuration(700);
               alpha.setDirection(Direction.BACKWARDS);
            }
         }

         float selectionProgress = !this.selectionAnimating && !this.closingAfterSelection ? 0.0F : MathHelper.clamp(this.selectionAnimation.get(), 0.0F, 1.0F);

         for (int i = 0; i < 3; i++) {
            boolean hov = this.hoveredSlot == i && !this.closingAfterSelection && !this.exit;
            boolean pressed = (this.selectionAnimating || this.closingAfterSelection) && this.selectionSlot == i;
            this.hoverProgress[i] = gtDSWLC7K(this.hoverProgress[i], hov ? 1.0F : 0.0F, 0.08F);
            this.pressProgress[i] = gtDSWLC7K(this.pressProgress[i], pressed ? 1.0F : 0.0F, 0.08F);
         }

         for (int order = 0; order < 3; order++) {
            int i = order;
            if (this.hoveredSlot >= 0) {
               if (order == 2) {
                  i = this.hoveredSlot;
               } else {
                  int n = 0;

                  for (int candidate = 0; candidate < 3; candidate++) {
                     if (candidate != this.hoveredSlot) {
                        if (n == order) {
                           i = candidate;
                           break;
                        }

                        n++;
                     }
                  }
               }
            }

            double half = (Math.PI / 3) - this.GAP;
            double start = CENTERS[i] - half;
            double end = CENTERS[i] + half;
            boolean inHand = this.g0RHipQdm(i);
            boolean dimmedBySelection = (this.selectionAnimating || this.closingAfterSelection) && this.selectionSlot != i;
            float open = this.dOWrtm8FZ7hZ(i);
            float hp = animations ? this.hoverProgress[i] : (this.hoveredSlot == i ? 1.0F : 0.0F);
            float pp = animations ? this.pressProgress[i] : 0.0F;
            float selectFade = dimmedBySelection ? 1.0F - 0.82F * selectionProgress : 1.0F;
            float visible = a * open * selectFade;
            float openScale = animations ? 0.42F + open * 0.58F : 1.0F;
            float innerR = (this.INNER_R * openScale - hp * 3.0F - pp * 5.0F) * this.scaleFix;
            float outerR = (this.OUTER_R * openScale + hp * 5.0F + pp * 8.0F) * this.scaleFix;
            float midR = (innerR + outerR) / 2.0F;
            float shift = ((animations ? (1.0F - open) * -16.0F : 0.0F) + hp * 3.0F + pp * 5.0F) * this.scaleFix;
            float sectorCx = cx + (float)(Math.cos(CENTERS[i]) * shift);
            float sectorCy = cy + (float)(Math.sin(CENTERS[i]) * shift);
            float baseR = inHand ? 210.0F : 150.0F;
            float baseG = inHand ? 50.0F : 150.0F;
            float baseB = inHand ? 40.0F : 150.0F;
            float baseA = inHand ? 0.55F : 0.2F;
            float hoverR = 210.0F;
            float hoverG = 195.0F;
            float hoverB = 125.0F;
            float hoverA = 0.38F;
            float pressR = 238.0F;
            float pressG = 210.0F;
            float pressB = 85.0F;
            float pressA = 0.48F;
            float colorR = baseR + (hoverR - baseR) * hp;
            float colorG = baseG + (hoverG - baseG) * hp;
            float colorB = baseB + (hoverB - baseB) * hp;
            float colorA = baseA + (hoverA - baseA) * hp;
            colorR += (pressR - colorR) * pp;
            colorG += (pressG - colorG) * pp;
            colorB += (pressB - colorB) * pp;
            colorA += (pressA - colorA) * pp;
            int color = SFEQvnte2cPD(Math.round(colorR), Math.round(colorG), Math.round(colorB), colorA * visible);
            this.qcYVmsGh(context, sectorCx, sectorCy, innerR, outerR, start, end, color);
            ItemStack item = this.module.tripleSlotItems[i];
            if (item != null && !item.isEmpty()) {
               float iconX = sectorCx + (float)(midR * Math.cos(CENTERS[i]));
               float iconY = sectorCy + (float)(midR * Math.sin(CENTERS[i]));
               float iconScale = (0.82F + hp * 0.08F + pp * 0.12F) * open;
               ItemRender.drawItemCenteredWithContext(context, item, iconX, iconY, iconScale, visible);
            }
         }

         String hint;
         if (this.hoveredSlot >= 0) {
            ItemStack item = this.module.tripleSlotItems[this.hoveredSlot];
            if (item != null && !item.isEmpty()) {
               hint = item.getName().getString() + "  —  отпусти для свапа  |  ПКМ — изменить";
            } else {
               hint = "Пусто  —  ПКМ чтобы назначить предмет";
            }
         } else {
            hint = "Двигай мышку в нужную сторону  |  ПКМ — назначить";
         }

         Fonts.sf_regular.drawCentered(hint, cx / this.scaleFix, cy / this.scaleFix + this.OUTER_R + 16.0F, 8.5F, SFEQvnte2cPD(255, 255, 255, 0.55F * a));
         super.render(context, mouseX, mouseY, deltaTicks);
      }
   }

   public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
   }

   public boolean mouseClicked(Click click, boolean doubled) {
      if (click.button() == 1) {
         int slot = this.sv7aBgaw(click.x(), click.y());
         if (slot >= 0) {
            IMinecraft.mc.setScreen(new TriplePickerScreen(this.module, slot, this));
            return true;
         }
      }

      return super.mouseClicked(click, doubled);
   }

   public boolean shouldCloseOnEsc() {
      if (!this.exit) {
         alpha.setDuration(700);
         alpha.setDirection(Direction.BACKWARDS);
         this.exit = true;
      }

      return false;
   }

   public boolean shouldPause() {
      return false;
   }
}
