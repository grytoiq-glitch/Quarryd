package radatiz.arwik.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.other.Instance;

@ModuleInfo(
   name = "See Invisible",
   category = Category.RENDER,
   desc = "Показывает невидимых игроков с настраиваемой прозрачностью"
)
@Environment(EnvType.CLIENT)
public class SeeInvisible extends Module {
   public SliderSetting opacity = new SliderSetting(this, "Непрозрачность", 55.0F, 10.0F, 100.0F, 5.0F);

   public static SeeInvisible get() {
      return Instance.get(SeeInvisible.class);
   }

   public int getAlpha() {
      return Math.round(this.opacity.getValue() * 2.55F);
   }
}
