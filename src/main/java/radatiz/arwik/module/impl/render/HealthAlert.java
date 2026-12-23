package radatiz.arwik.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix3x2fStack;
import radatiz.arwik.manager.event_impl.EventDisplay;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.animation.Animation;
import radatiz.arwik.utils.animation.Easings;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.render.RenderUtil;

@ModuleInfo(
   name = "Health Alert",
   category = Category.RENDER,
   desc = "Визуальный эффект когда мало здоровья"
)
@Environment(EnvType.CLIENT)
public class HealthAlert extends Module {
   public SliderSetting heath = new SliderSetting(this, "Кол в хп", 5.0F, 1.0F, 15.0F, 1.0F);
   public Animation animation_1 = new Animation();
   public Animation animation_2 = new Animation();
   public Animation animation_3 = new Animation();

   @EventHandler
   public void onDisplay(EventDisplay e) {
      Matrix3x2fStack matrixStack = e.getDrawContext().getMatrices();
      matrixStack.pushMatrix();
      if (mc.player != null && mc.world != null) {
         float playerallHP = mc.player.getHealth() + mc.player.getAbsorptionAmount();
         boolean effect = false;
         if (playerallHP < this.heath.getValue()) {
            effect = true;
         }

         this.animation_1.update();
         this.animation_1.run(effect ? 1.0 : 0.0, 0.15F, Easings.SINE_OUT);
         if (this.animation_1.get() > 0.0F) {
            float alpha = (float)(0.6F + 0.15F * Math.sin(System.currentTimeMillis() / 150.0));
            float alpha2 = (float)(0.0 + 0.2F * Math.sin(System.currentTimeMillis() / 300.0));
            RenderUtil.Render2D.gradientRect(
               0.0F,
               0.0F,
               mc.getWindow().getScaledWidth(),
               mc.getWindow().getScaledHeight(),
               new int[]{ColorUtil.getColor(0, alpha * this.animation_1.get()), 0, 0, 0},
               0.0F
            );
            RenderUtil.Render2D.gradientRect(
               0.0F,
               0.0F,
               mc.getWindow().getScaledWidth(),
               mc.getWindow().getScaledHeight(),
               new int[]{0, ColorUtil.getColor(0, alpha * this.animation_1.get()), 0, 0},
               0.0F
            );
            RenderUtil.Render2D.gradientRect(
               0.0F,
               0.0F,
               mc.getWindow().getScaledWidth(),
               mc.getWindow().getScaledHeight(),
               new int[]{0, 0, ColorUtil.getColor(0, alpha * this.animation_1.get()), 0},
               0.0F
            );
            RenderUtil.Render2D.gradientRect(
               0.0F,
               0.0F,
               mc.getWindow().getScaledWidth(),
               mc.getWindow().getScaledHeight(),
               new int[]{0, 0, 0, ColorUtil.getColor(0, alpha * this.animation_1.get())},
               0.0F
            );
            RenderUtil.Render2D.gradientRect(
               0.0F,
               0.0F,
               mc.getWindow().getScaledWidth(),
               mc.getWindow().getScaledHeight(),
               new int[]{ColorUtil.getColor(255, 0, 0, alpha2 * this.animation_1.get()), 0, 0, 0},
               0.0F
            );
            RenderUtil.Render2D.gradientRect(
               0.0F,
               0.0F,
               mc.getWindow().getScaledWidth(),
               mc.getWindow().getScaledHeight(),
               new int[]{0, ColorUtil.getColor(255, 0, 0, alpha2 * this.animation_1.get()), 0, 0},
               0.0F
            );
            RenderUtil.Render2D.gradientRect(
               0.0F,
               0.0F,
               mc.getWindow().getScaledWidth(),
               mc.getWindow().getScaledHeight(),
               new int[]{0, 0, ColorUtil.getColor(255, 0, 0, alpha2 * this.animation_1.get()), 0},
               0.0F
            );
            RenderUtil.Render2D.gradientRect(
               0.0F,
               0.0F,
               mc.getWindow().getScaledWidth(),
               mc.getWindow().getScaledHeight(),
               new int[]{0, 0, 0, ColorUtil.getColor(255, 0, 0, alpha2 * this.animation_1.get())},
               0.0F
            );
         }
      }

      matrixStack.popMatrix();
   }
}
