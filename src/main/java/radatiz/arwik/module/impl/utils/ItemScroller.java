package radatiz.arwik.module.impl.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.other.Instance;

@ModuleInfo(
   name = "Item Scroller",
   desc = "Помогает скролить предметы",
   category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class ItemScroller extends Module {
   public SliderSetting delay = new SliderSetting(this, "Задержка", 50.0F, 0.0F, 100.0F, 1.0F);

   public static ItemScroller getInstance() {
      return Instance.get(ItemScroller.class);
   }
}
