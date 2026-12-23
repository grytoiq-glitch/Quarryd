package radatiz.arwik.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.manager.event_impl.EventRender3D;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.render.FogBlurPipeline;

@ModuleInfo(
   name = "Fog Blur",
   category = Category.RENDER,
   desc = "Размывает мир за порогом дистанции тумана"
)
@Environment(EnvType.CLIENT)
public final class FogBlur extends Module {
   public final SliderSetting distance = new SliderSetting(this, "Дистанция", 0.05F, 0.001F, 0.5F, 0.001F);
   public final SliderSetting saturation = new SliderSetting(this, "Насыщенность", 0.5F, 0.05F, 0.95F, 0.05F);
   public final BooleanSetting clientColor = new BooleanSetting(this, "Цвет клиента", false);

   @EventHandler(
      priority = 500
   )
   public void onRender(EventRender3D e) {
      if (this.isEnabled()) {
         if (mc.player != null && mc.world != null) {
            int color1 = ColorUtil.getClientColor1(1);
            int color2 = ColorUtil.getClientColor1(1);
            int color3 = ColorUtil.getClientColor1(270);
            int color4 = ColorUtil.getClientColor1(270);
            FogBlurPipeline.draw(
               this.distance.getValue(),
               Math.max(0.0F, Math.min(1.0F, 1.0F - this.saturation.getValue())),
               this.clientColor.getValue(),
               color1,
               color2,
               color3,
               color4
            );
         }
      }
   }
}
