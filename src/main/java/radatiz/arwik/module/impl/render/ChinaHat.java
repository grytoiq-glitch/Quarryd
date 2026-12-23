package radatiz.arwik.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.utils.other.Instance;

@ModuleInfo(
   name = "China Hat",
   desc = "Китайская шляпа",
   category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class ChinaHat extends Module {
   public static ChinaHat getInstance() {
      return Instance.get(ChinaHat.class);
   }
}
