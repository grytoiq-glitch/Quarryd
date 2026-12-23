package radatiz.arwik.module.impl.render;

import java.awt.Color;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.manager.event_impl.EventRender3D;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.ColorSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.render.RenderUtil;

@ModuleInfo(
   name = "Color Grade",
   desc = "Цветовая гамма мира (руки не затрагивает)",
   category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class ColorGrade extends Module {
   public ColorSetting tintColor = new ColorSetting(this, "Цвет", new Color(80, 130, 255).getRGB());
   public SliderSetting intensity = new SliderSetting(this, "Сила тинта", 0.25F, 0.02F, 0.7F, 0.01F);
   public SliderSetting brightness = new SliderSetting(this, "Яркость", 0.0F, -0.4F, 0.4F, 0.01F);
   public BooleanSetting vignetteOn = new BooleanSetting(this, "Виньетка", false);
   public SliderSetting vignetteStr = new SliderSetting(this, "Сила виньетки", 0.45F, 0.1F, 0.85F, 0.05F).setVisible(() -> this.vignetteOn.getValue());
   public static final int[][] PRESETS = new int[][]{{255, 110, 40}, {25, 60, 190}, {45, 165, 65}, {135, 25, 215}, {215, 150, 75}};

   @EventHandler(
      priority = 500
   )
   public void onRender3D(EventRender3D e) {
      if (mc.player != null && mc.world != null) {
         float w = mc.getWindow().getFramebufferWidth() / 2.0F;
         float h = mc.getWindow().getFramebufferHeight() / 2.0F;
         int c = this.tintColor.getValue();
         int cr = c >> 16 & 0xFF;
         int cg = c >> 8 & 0xFF;
         int cb = c & 0xFF;
         int tintAlpha = UYVCESbZ(this.intensity.getValue() * 255.0F);
         RenderUtil.Render2D.rect(0.0F, 0.0F, w, h, ColorUtil.getColor(cr, cg, cb, tintAlpha));
         float bright = this.brightness.getValue();
         if (bright < -0.005F) {
            RenderUtil.Render2D.rect(0.0F, 0.0F, w, h, ColorUtil.getColor(0, 0, 0, UYVCESbZ(-bright * 255.0F)));
         } else if (bright > 0.005F) {
            RenderUtil.Render2D.rect(0.0F, 0.0F, w, h, ColorUtil.getColor(255, 255, 255, UYVCESbZ(bright * 255.0F)));
         }

         if (this.vignetteOn.getValue()) {
            this.ktiodc(w, h, this.vignetteStr.getValue());
         }
      }
   }

   public void ktiodc(float w, float h, float strength) {
      int vs = UYVCESbZ(strength * 255.0F);
      int dark = ColorUtil.getColor(0, 0, 0, vs);
      int clear = ColorUtil.getColor(0, 0, 0, 0);
      float ew = w * 0.52F;
      float eh = h * 0.52F;
      RenderUtil.Render2D.gradientRect(0.0F, 0.0F, w, eh, new int[]{dark, dark, clear, clear}, 0.0F);
      RenderUtil.Render2D.gradientRect(0.0F, h - eh, w, eh, new int[]{clear, clear, dark, dark}, 0.0F);
      RenderUtil.Render2D.gradientRect(0.0F, 0.0F, ew, h, new int[]{dark, clear, clear, dark}, 0.0F);
      RenderUtil.Render2D.gradientRect(w - ew, 0.0F, ew, h, new int[]{clear, dark, dark, clear}, 0.0F);
   }

   public static int[] hc140fp(String name) {
      return switch (name) {
         case "Закат" -> PRESETS[0];
         case "Ночь" -> PRESETS[1];
         case "Лес" -> PRESETS[2];
         case "Пурпур" -> PRESETS[3];
         case "Ретро" -> PRESETS[4];
         default -> new int[]{128, 128, 128};
      };
   }

   public static int UYVCESbZ(float v) {
      return (int)Math.max(0.0F, Math.min(255.0F, v));
   }
}
